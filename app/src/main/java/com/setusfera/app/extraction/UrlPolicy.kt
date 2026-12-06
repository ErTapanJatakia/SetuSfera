package com.setusfera.app.extraction

import java.net.IDN
import java.net.URI
import java.util.Locale

/**
 * Validates user-supplied page URLs before a network request.
 *
 * This is a conservative client-side guard, not a substitute for network-layer
 * isolation. DNS results are checked again by HttpPageFetcher before connecting.
 */
object UrlPolicy {
    fun normalizeAndValidate(raw: String): Result<String> {
        val candidate = raw.trim()
        if (candidate.isEmpty()) return Result.failure(IllegalArgumentException("Enter a URL."))

        return runCatching {
            val uri = URI(candidate).normalize()
            require(uri.scheme.equals("https", ignoreCase = true) ||
                uri.scheme.equals("http", ignoreCase = true)) {
                "Only HTTP and HTTPS URLs are supported."
            }
            require(uri.rawUserInfo == null) { "URLs containing embedded credentials are not allowed." }
            val host = uri.host ?: throw IllegalArgumentException("The URL must contain a valid host.")
            val asciiHost = if (host.startsWith("[") && host.endsWith("]")) host.lowercase(Locale.ROOT) else IDN.toASCII(host).lowercase(Locale.ROOT)
            require(asciiHost.isNotBlank()) { "The URL must contain a valid host." }
            require(!isLocalHostname(asciiHost)) { "Local and private network hosts are blocked." }
            val port = uri.port
            require(port == -1 || port in 1..65535) { "The URL contains an invalid port." }
            buildString {
                append(uri.scheme.lowercase(Locale.ROOT))
                append("://")
                append(asciiHost)
                if (port != -1) append(":").append(port)
                append(uri.rawPath.ifBlank { "/" })
                uri.rawQuery?.let { append("?").append(it) }
                uri.rawFragment?.let { append("#").append(it) }
            }
        }
    }

    fun isPublicAddress(address: java.net.InetAddress): Boolean =
        !address.isAnyLocalAddress &&
            !address.isLoopbackAddress &&
            !address.isLinkLocalAddress &&
            !address.isSiteLocalAddress &&
            !address.isMulticastAddress

    private fun isLocalHostname(host: String): Boolean {
        if (host == "localhost" || host.endsWith(".localhost") ||
            host.endsWith(".local") || host.endsWith(".internal")) return true

        // Block common non-public IPv4 literal ranges without performing DNS here.
        val octets = host.split(".").mapNotNull { it.toIntOrNull() }
        if (octets.size == 4 && octets.all { it in 0..255 }) {
            val (a, b) = octets
            if (a == 0 || a == 10 || a == 127 || a >= 224 ||
                (a == 169 && b == 254) ||
                (a == 172 && b in 16..31) ||
                (a == 192 && b == 168) ||
                (a == 100 && b in 64..127)) return true
        }
        return host.startsWith("[") && (
            host.contains("::1") || host.startsWith("[fc", true) ||
                host.startsWith("[fd", true) || host.startsWith("[fe80", true)
            )
    }
}
