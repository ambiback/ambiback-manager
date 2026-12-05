package com.ambiback.manager.data.network

import com.ambiback.manager.data.local.AppSettingsDataStore
import kotlinx.coroutines.flow.first
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Creates a per-device [DeviceApiService] Retrofit instance.
 * Base URL is constructed from the device's IP address at call time,
 * since each controller has its own HTTP server.
 *
 * Timeouts are read from [AppSettingsDataStore]; clients and services
 * are cached per timeout / IP to avoid rebuilding on every call.
 */
@Singleton
class RetrofitFactory @Inject constructor(
    private val settingsDataStore: AppSettingsDataStore
) {
    private val clientsByTimeout = ConcurrentHashMap<Int, OkHttpClient>()
    private val services = ConcurrentHashMap<Pair<String, Int>, DeviceApiService>()

    /** Device keys of phones running AmbiBack Cam, by address: such a phone wants its key with every call. */
    private val keys = ConcurrentHashMap<String, String>()

    /** @param key null: no key is sent to [deviceIp] any more */
    fun setKey(deviceIp: String, key: String?) {
        if (key.isNullOrEmpty()) keys.remove(deviceIp) else keys[deviceIp] = key
    }

    private fun withKey(chain: okhttp3.Interceptor.Chain): okhttp3.Response {
        val request = chain.request()
        val url = request.url
        val address = if (url.port == 80) url.host else "${url.host}:${url.port}"
        val key = keys[address]
        // Settings and status are open: read without the key, so it travels less often and a
        // device that took over the address of the phone is recognised before it gets the key
        val open = url.encodedPath.trimStart('/') in OPEN_PATHS
        if (key == null || open || url.queryParameter("claimkey") != null) return chain.proceed(request)
        val withKey = url.newBuilder().addQueryParameter("claimkey", key).build()
        return chain.proceed(request.newBuilder().url(withKey).build())
    }

    private fun clientFor(timeoutSec: Int): OkHttpClient =
        clientsByTimeout.getOrPut(timeoutSec) {
            OkHttpClient.Builder()
                .addInterceptor(::withKey)
                .connectTimeout(timeoutSec.toLong(), TimeUnit.SECONDS)
                .readTimeout(timeoutSec.toLong(), TimeUnit.SECONDS)
                .writeTimeout(timeoutSec.toLong(), TimeUnit.SECONDS)
                .build()
        }

    suspend fun createService(deviceIp: String): DeviceApiService {
        val timeoutSec = settingsDataStore.httpTimeoutSec.first().coerceIn(1, 30)
        // Drop stale timeout variants for this IP so setting changes do not leak clients.
        services.keys
            .filter { it.first == deviceIp && it.second != timeoutSec }
            .forEach { services.remove(it) }
        if (services.size >= MAX_CACHED_SERVICES) {
            // Bound growth from discovery churn; prefer eviction of other IPs.
            services.keys
                .filter { it.first != deviceIp }
                .take(services.size - MAX_CACHED_SERVICES + 1)
                .forEach { services.remove(it) }
        }
        return services.getOrPut(deviceIp to timeoutSec) {
            Retrofit.Builder()
                .baseUrl("http://$deviceIp/")
                .client(clientFor(timeoutSec))
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(DeviceApiService::class.java)
        }
    }

    /** Drop cached HTTP clients for a forgotten device. */
    fun evict(deviceIp: String) {
        services.keys.filter { it.first == deviceIp }.forEach { services.remove(it) }
        keys.remove(deviceIp)
    }

    fun evictAll() {
        services.clear()
        keys.clear()
    }

    companion object {
        private val OPEN_PATHS = setOf("getparamatersasjson", "getstatusasjson")
        private const val MAX_CACHED_SERVICES = 32
    }
}
