package com.ambiback.manager.ui.device

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.webkit.WebViewAssetLoader
import com.ambiback.manager.utils.ClaimKeys
import java.io.ByteArrayInputStream
import java.io.IOException
import java.nio.charset.StandardCharsets

private const val FULL_CONTROL_ENTRY_ASSET = "fullcontrol/index.html"
private const val FULL_CONTROL_ENTRY_PATH = "/assets/fullcontrol/index.html"
private const val FULL_CONTROL_BASE_URL = "https://appassets.androidplatform.net$FULL_CONTROL_ENTRY_PATH"

/**
 * @param active whether this tab is on screen; only then does Back navigate inside the page.
 * @param reloadSignal reloads the page each time the value increases.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun FullControlWebView(
    deviceIp: String,
    claimKey: String? = null,
    active: Boolean = true,
    reloadSignal: Int = 0
) {
    var webView: WebView? by remember { mutableStateOf(null) }
    val currentClaimKey by rememberUpdatedState(claimKey)
    var progress by remember { mutableIntStateOf(0) }
    var loadFailed by remember { mutableStateOf(false) }

    LaunchedEffect(webView, claimKey) {
        webView?.let { injectClaimKey(it, deviceIp, claimKey) }
    }
    var canGoBack by remember { mutableStateOf(false) }

    BackHandler(enabled = active && canGoBack) {
        webView?.goBack()
    }

    LaunchedEffect(reloadSignal) {
        if (reloadSignal > 0) {
            loadFailed = false
            webView?.reload()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webView?.apply {
                loadUrl("about:blank")
                stopLoading()
                destroy()
            }
            webView = null
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { context ->
                val assetLoader = WebViewAssetLoader.Builder()
                    .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
                    .build()

                WebView(context).apply {
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        loadWithOverviewMode = true
                        useWideViewPort = true
                        builtInZoomControls = true
                        displayZoomControls = false
                        mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                        allowContentAccess = true
                    }

                    webViewClient = object : WebViewClient() {
                        override fun shouldInterceptRequest(
                            view: WebView,
                            request: WebResourceRequest
                        ): WebResourceResponse? {
                            val requestUrl = request.url
                            return if (requestUrl.path == FULL_CONTROL_ENTRY_PATH) {
                                try {
                                    createBootstrappedIndexResponse(context, deviceIp)
                                } catch (_: IOException) {
                                    assetLoader.shouldInterceptRequest(requestUrl)
                                }
                            } else {
                                assetLoader.shouldInterceptRequest(requestUrl)
                            }
                        }

                        override fun shouldOverrideUrlLoading(
                            view: WebView,
                            request: WebResourceRequest
                        ): Boolean {
                            val original = request.url.toString()
                            val corrected = rewriteDeviceParam(original, deviceIp)
                            return if (corrected != original) {
                                view.loadUrl(corrected)
                                true
                            } else {
                                false
                            }
                        }

                        override fun onPageFinished(view: WebView, url: String?) {
                            injectClaimKey(view, deviceIp, currentClaimKey)
                            canGoBack = view.canGoBack()
                        }

                        override fun doUpdateVisitedHistory(view: WebView, url: String?, isReload: Boolean) {
                            canGoBack = view.canGoBack()
                        }

                        override fun onReceivedError(
                            view: WebView,
                            request: WebResourceRequest,
                            error: WebResourceError
                        ) {
                            if (request.isForMainFrame) loadFailed = true
                        }
                    }

                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView, newProgress: Int) {
                            progress = newProgress
                        }
                    }
                    loadUrl(fullControlUrl(deviceIp))
                    webView = this
                }
            },
            update = { view ->
                val expectedUrl = fullControlUrl(deviceIp)
                if (!hasDeviceParam(view.url.orEmpty(), deviceIp)) {
                    view.loadUrl(expectedUrl)
                }
            },
            modifier = Modifier.fillMaxSize()
        )
        WebLoadOverlay(
            progress = progress,
            failed = loadFailed,
            address = deviceIp,
            onRetry = {
                loadFailed = false
                webView?.loadUrl(fullControlUrl(deviceIp))
            }
        )
    }
}

/** Hands the device key to the embedded UI. Only keys of letters and digits reach the script. */
private fun injectClaimKey(view: WebView, deviceIp: String, claimKey: String?) {
    if (!ClaimKeys.isTyped(claimKey) || !view.url.orEmpty().startsWith(FULL_CONTROL_BASE_URL)) return
    view.evaluateJavascript(
        "try{var k=JSON.parse(localStorage.getItem('ambiback.claimKeys')||'{}');" +
            "k['http://$deviceIp']='$claimKey';" +
            "localStorage.setItem('ambiback.claimKeys',JSON.stringify(k));}catch(e){}",
        null
    )
}

// embed=1: the web UI leaves out its own header, this screen already shows the device name.
private fun fullControlUrl(deviceIp: String): String =
    "$FULL_CONTROL_BASE_URL?device=$deviceIp&embed=1"

@Throws(IOException::class)
private fun createBootstrappedIndexResponse(context: Context, deviceIp: String): WebResourceResponse {
    val html = context.assets
        .open(FULL_CONTROL_ENTRY_ASSET)
        .bufferedReader(StandardCharsets.UTF_8)
        .use { it.readText() }

    val injectedBootstrap = """
        <script>
        (function() {
          var baseUrl = 'http://$deviceIp';
          try {
            localStorage.setItem('ambiback.deviceBaseUrl', baseUrl);
          } catch (error) {
            console.warn('Failed to persist AmbiBack base URL', error);
          }
        })();
        </script>
    """.trimIndent()

    val bootstrappedHtml = if (html.contains("<script type=\"module\"")) {
        html.replace("<script type=\"module\"", "$injectedBootstrap\n<script type=\"module\"")
    } else {
        html.replace("</head>", "$injectedBootstrap\n</head>")
    }

    return WebResourceResponse(
        "text/html",
        StandardCharsets.UTF_8.name(),
        ByteArrayInputStream(bootstrappedHtml.toByteArray(StandardCharsets.UTF_8))
    )
}

internal fun rewriteDeviceParam(url: String, correctIp: String): String {
    val regex = Regex("([?&]device=)([^&#]*)")
    return regex.replace(url) { match ->
        // The web app writes "ip%3Aport" for an address with a port: the same device, leave it
        if (decodeColon(match.groupValues[2]) == correctIp) match.value else "${match.groupValues[1]}$correctIp"
    }
}

/** True when [url] names [deviceIp] in its device parameter, with the colon of a port encoded or not. */
internal fun hasDeviceParam(url: String, deviceIp: String): Boolean =
    Regex("[?&]device=([^&#]*)").findAll(url).any { decodeColon(it.groupValues[1]) == deviceIp }

private fun decodeColon(value: String): String = value.replace("%3A", ":", ignoreCase = true)
