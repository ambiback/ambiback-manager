package com.ambiback.manager.data.model

import com.ambiback.manager.utils.DeviceKeys
import com.google.gson.annotations.SerializedName

/**
 * Device as announced via UDP discovery broadcast (port 1337).
 * Fields map directly to the JSON the ESP32 controller broadcasts.
 *
 * [deviceIp] is the address of the device's web server: the IP, followed by ":port" when the
 * device does not use port 80 (a phone running AmbiBack Cam announces its port as `HttpPort`).
 */
data class Device(
    @SerializedName("DeviceID") val deviceId: String,
    @SerializedName("DeviceMAC") val deviceMac: String,
    @SerializedName("DeviceName") val deviceName: String,
    @SerializedName("DeviceIP") val deviceIp: String,
    @SerializedName("DeviceType") val deviceType: String,
    @SerializedName("DeviceVersion") val deviceVersion: String,
    @SerializedName("LedStatus") val ledStatus: Int = 0,
    /** Only in the announcement; afterwards the port is part of [deviceIp]. */
    @SerializedName("HttpPort") val httpPort: String? = null
) {
    /** Unique app-side identity. DeviceID alone can collide between controllers. */
    val deviceKey: String get() = DeviceKeys.of(deviceMac, deviceId)
}

/**
 * Full device configuration returned by GET /getparamatersasjson.
 * Only the fields used by the app are mapped; additional controller
 * parameters are silently ignored by Gson.
 */
data class DeviceConfig(
    @SerializedName("deviceid") val deviceId: String = "",
    @SerializedName("devicename") val deviceName: String = "",
    @SerializedName("deviceip") val deviceIp: String = "",
    @SerializedName("devicetype") val deviceType: String = "",
    @SerializedName("deviceversion") val deviceVersion: String = "",
    @SerializedName("devicemac") val deviceMac: String = "",
    // LED layout
    @SerializedName("vertical") val vertical: Int = 22,
    @SerializedName("horizontal") val horizontal: Int = 40,
    // Color calibration (0-255)
    @SerializedName("colorred") val colorRed: Int = 255,
    @SerializedName("colorgreen") val colorGreen: Int = 255,
    @SerializedName("colorblue") val colorBlue: Int = 255,
    @SerializedName("brightness") val brightness: Int = 255,
    @SerializedName("minimumluminosity") val minimumLuminosity: Int = 0,
    @SerializedName("colorboost") val colorBoost: Int = 50,
    // Animation
    @SerializedName("ambientpreset") val ambientPreset: Int = 0,
    @SerializedName("ambientspeed") val ambientSpeed: Int = 5,
    @SerializedName("ambientintensity") val ambientIntensity: Int = 50,
    @SerializedName("ambienthealthintensity") val ambientHealthIntensity: Int = 80,
    // Frame timing
    @SerializedName("framelength") val frameLength: Int = 60,
    @SerializedName("framesmoothing") val frameSmoothing: Int = 4,
    /** Current LED mode, see [LedMode]. */
    @SerializedName("ledmode") val ledMode: Int = LedMode.AMBIENT,
    /** Only camera controllers report this; used like the web UI to detect a camera. */
    @SerializedName("cammode") val camMode: String? = null,
    /** "1" for a phone running AmbiBack Cam: no LEDs or firmware of its own, lamps and a battery instead. */
    @SerializedName("phone") val phone: String? = null,
    /** "1" when the device has a device key. A phone then needs it for every call but the status. */
    @SerializedName("claimed") val claimed: String? = null
) {
    val hasCamera: Boolean get() = camMode != null
    val isPhone: Boolean get() = phone == "1"
    val needsKey: Boolean get() = isPhone && claimed == "1"
}

/**
 * Live runtime status returned by GET /getstatusasjson.
 * Field names follow the firmware (`handleGetStatusAsJson`).
 */
data class DeviceStatus(
    @SerializedName("devicename") val deviceName: String = "",
    @SerializedName("deviceip") val deviceIp: String = "",
    /** Mode name such as "Off", "Video", "Ambient", "Cam" or "Relay". */
    @SerializedName("modestatus") val modeName: String = "",
    @SerializedName("wifinetwork") val wifiName: String = "",
    @SerializedName("wifirssi") val wifiSignal: Int = 0,
    @SerializedName("ledfps") val fpsLedOut: Int = 0,
    @SerializedName("netfps") val fpsNetIn: Int = 0,
    @SerializedName("freeheap") val freeHeap: Int = 0,
    // Only a phone running AmbiBack Cam reports the following
    /** Battery charge in percent. */
    @SerializedName("battery") val battery: Int? = null,
    @SerializedName("charging") val charging: Int? = null,
    /** "purchased", "trial" or "limited" (free mode: the light stops after a while). */
    @SerializedName("license") val license: String? = null,
    /** Seconds until the free mode stops the light. */
    @SerializedName("sessionleft") val sessionLeft: Int? = null,
    @SerializedName("trialdays") val trialDays: Int? = null,
    /** Lamps the phone knows, and how many of them are switched on. */
    @SerializedName("receivers") val receivers: Int? = null,
    @SerializedName("receiverson") val receiversOn: Int? = null,
    /** 1 while the camera pauses because the phone is too warm. */
    @SerializedName("cooling") val cooling: Int? = null
) {
    /** The LED mode as a number, or null when the firmware reports a mode this app does not know. */
    val ledMode: Int? get() = LedMode.fromName(modeName)
}

/** LED mode values used by /setcolormode?mode=<value> (firmware `LED_MODE_*`). */
object LedMode {
    const val OFF = 0
    const val VIDEO = 1
    const val AMBIENT = 2
    const val CAM = 3
    const val RELAY = 4
    const val DEMO = 5

    fun fromName(name: String): Int? = when (name.trim().lowercase()) {
        "off" -> OFF
        "video" -> VIDEO
        "ambient" -> AMBIENT
        "cam" -> CAM
        "relay" -> RELAY
        else -> null
    }
}

// ---------------------------------------------------------------------------
// Provisioning models  (controller SoftAP provisioning endpoints)
// ---------------------------------------------------------------------------

/**
 * Response from GET /getprovisioningasjson  AND  GET /provisioning/start.
 * All numeric/boolean fields are strings in the firmware JSON ("0"/"1").
 * [success] is only present on the /provisioning/start response.
 */
data class ProvisioningStatus(
    @SerializedName("active")     val active:     String = "0",
    @SerializedName("pending")    val pending:    String = "0",
    @SerializedName("state")      val state:      String = "idle",
    @SerializedName("started")    val started:    String = "0",
    @SerializedName("expiresin")  val expiresIn:  String = "0",
    @SerializedName("token")      val token:      String = "",
    @SerializedName("apenabled")  val apEnabled:  String = "0",
    @SerializedName("apsecurity") val apSecurity: String = "open",
    @SerializedName("apssid")     val apSsid:     String = "",
    @SerializedName("apip")       val apIp:       String = "192.168.4.1",
    @SerializedName("reason")     val reason:     String = "",
    /** Present on firmware with device claiming. */
    @SerializedName("claimed")    val claimed:    String = "",
    @SerializedName("claimable")  val claimable:  String = "",
    /** Only present in /provisioning/start response */
    @SerializedName("success")    val success:    String = ""
)

/** Response from POST /provisioning/submit (form-encoded). */
data class ProvisioningSubmitResponse(
    @SerializedName("success")   val success:   String = "0",
    @SerializedName("message")   val message:   String = "",
    @SerializedName("state")     val state:     String = "idle",
    @SerializedName("started")   val started:   String = "0",
    @SerializedName("expiresin") val expiresIn: String = "0",
    @SerializedName("token")     val token:     String = ""
)

/** Response from POST /provisioning/finish (form-encoded). */
data class ProvisioningFinishResponse(
    @SerializedName("success")   val success:   String = "0",
    @SerializedName("message")   val message:   String = "",
    @SerializedName("state")     val state:     String = "idle",
    @SerializedName("expiresin") val expiresIn: String = "0",
    @SerializedName("connected") val connected: String = "0",
    @SerializedName("rebootin")  val rebootIn:  String = "0"
)

/** Response from POST /provisioning/claim (form-encoded). */
data class ProvisioningClaimResponse(
    @SerializedName("success") val success: String = "0",
    @SerializedName("claimed") val claimed: String = "0",
    @SerializedName("message") val message: String = ""
)

/** Response from GET /startwps?forreal=1. */
data class ProvisioningWpsResponse(
    @SerializedName("status") val status: Int = 0,
    @SerializedName("result") val result: String = ""
)
