package com.ambiback.manager.utils

/**
 * Validates that [value] is a numeric IPv4 address (not a hostname or IPv6).
 * Controllers are addressed over LAN HTTP/WebView URLs that do not bracket IPv6 hosts,
 * so only IPv4 is accepted before add-by-IP / WebView injection.
 */
object IpValidation {

    private val IPV4_REGEX = Regex(
        """^(?:(?:25[0-5]|2[0-4]\d|[01]?\d\d?)\.){3}(?:25[0-5]|2[0-4]\d|[01]?\d\d?)$"""
    )

    fun isValidIp(value: String): Boolean {
        val trimmed = value.trim()
        return trimmed.isNotEmpty() && IPV4_REGEX.matches(trimmed)
    }

    /** An IPv4 address, optionally followed by ":port" (e.g. a phone running AmbiBack Cam: 192.168.0.20:8080). */
    fun isValidAddress(value: String): Boolean {
        val trimmed = value.trim()
        val colon = trimmed.indexOf(':')
        if (colon < 0) return isValidIp(trimmed)
        val port = trimmed.substring(colon + 1)
        return isValidIp(trimmed.substring(0, colon)) && port.length in 1..5 &&
            port.all { it in '0'..'9' } && port.toInt() in 1..65535
    }

    /** [ip] with [port] appended, unless it is the default HTTP port. */
    fun withPort(ip: String, port: Int): String =
        if (port in 1..65535 && port != DEFAULT_PORT) "$ip:$port" else ip

    /**
     * [ip] with the port a device announced in its search answer. The answer is not authenticated,
     * so only ports a phone app can open are taken (1024 and above); anything else means port 80.
     */
    fun withAnnouncedPort(ip: String, announced: String?): String {
        val port = announced?.trim()?.toIntOrNull() ?: return ip
        return if (port >= 1024) withPort(ip, port) else ip
    }

    /** The port in [address], or the default HTTP port when it has none. */
    fun portOf(address: String): Int =
        address.substringAfter(':', "").toIntOrNull() ?: DEFAULT_PORT

    const val DEFAULT_PORT = 80
}
