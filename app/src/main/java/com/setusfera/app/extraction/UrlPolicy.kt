package com.setusfera.app.extraction

import java.net.IDN
import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress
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
            val asciiHost = if (host.startsWith("[") && host.endsWith("]")) {
                host.lowercase(Locale.ROOT)
            } else {
                IDN.toASCII(host).lowercase(Locale.ROOT)
            }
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

    /**
     * Accept only globally routable unicast addresses. This intentionally rejects
     * special-purpose, documentation, benchmarking, transition and local ranges.
     */
    fun isPublicAddress(address: InetAddress): Boolean = when (address) {
        is Inet4Address -> isPublicIpv4(address.address)
        is Inet6Address -> isPublicIpv6(address.address)
        else -> false
    }

    private fun isPublicIpv4(bytes: ByteArray): Boolean {
        if (bytes.size != 4) return false
        val a = bytes[0].toInt() and 0xff
        val b = bytes[1].toInt() and 0xff
        val c = bytes[2].toInt() and 0xff

        if (a == 0 || a == 10 || a == 127 || a >= 224) return false
        if (a == 100 && b in 64..127) return false // Shared address space (100.64/10).
        if (a == 169 && b == 254) return false
        if (a == 172 && b in 16..31) return false
        if (a == 192 && (b == 0 || b == 168)) return false
        if (a == 192 && b == 88 && c == 99) return false // Deprecated 6to4 relay anycast.
        if (a == 198 && (b == 18 || b == 19)) return false // Benchmarking.
        if (a == 198 && b == 51 && c == 100) return false // Documentation.
        if (a == 203 && b == 0 && c == 113) return false // Documentation.
        return true
    }

    private fun isPublicIpv6(bytes: ByteArray): Boolean {
        if (bytes.size != 16) return false
        // Global unicast allocation is within 2000::/3. This rejects unspecified,
        // loopback, link-local, unique-local, multicast and IPv4-mapped addresses.
        val first = bytes[0].toInt() and 0xff
        if ((first and 0xe0) != 0x20) return false

        val second = bytes[1].toInt() and 0xff
        val third = bytes[2].toInt() and 0xff
        val fourth = bytes[3].toInt() and 0xff

        // Exclude special transition/documentation allocations with embedded or
        // non-routable semantics, even though they fall within broad global space.
        if (first == 0x20 && second == 0x01 && third == 0x00 && fourth == 0x00) return false // Teredo.
        if (first == 0x20 && second == 0x01 && third == 0x00 && (fourth and 0xf0) == 0x20) return false // ORCHIDv2.
        if (first == 0x20 && second == 0x01 && third == 0x0d && fourth == 0xb8) return false // Documentation.
        if (first == 0x20 && second == 0x02) return false // 6to4 transition.
        return true
    }

    private fun isLocalHostname(host: String): Boolean {
        if (host == "localhost" || host.endsWith(".localhost") ||
            host.endsWith(".local") || host.endsWith(".internal")) return true

        val octets = host.split(".").mapNotNull { it.toIntOrNull() }
        if (octets.size == 4 && octets.all { it in 0..255 }) {
            val (a, b) = octets
            if (a == 0 || a == 10 || a == 127 || a >= 224 ||
                (a == 169 && b == 254) ||
                (a == 172 && b in 16..31) ||
                (a == 192 && (b == 0 || b == 168)) ||
                (a == 100 && b in 64..127) ||
                (a == 198 && b in 18..19) ||
                (a == 203 && b == 0)) return true
        }
        return host.startsWith("[") && (
            host.contains("::1") || host.startsWith("[fc", true) ||
                host.startsWith("[fd", true) || host.startsWith("[fe80", true) ||
                host.startsWith("[2001:db8", true) || host.startsWith("[2002:", true)
            )
    }
}
