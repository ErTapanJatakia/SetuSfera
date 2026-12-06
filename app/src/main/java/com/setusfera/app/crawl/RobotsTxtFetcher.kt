package com.setusfera.app.crawl

import com.setusfera.app.extraction.UrlPolicy
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URI
import java.net.URL
import java.nio.charset.Charset

/**
 * Fetches a single origin's robots.txt without following redirects.
 * Any network, DNS, status, decoding or size failure is surfaced to the caller,
 * which must apply the configured fail-closed policy.
 */
class RobotsTxtFetcher(
    private val connectTimeoutMs: Int = 8_000,
    private val readTimeoutMs: Int = 8_000,
    private val maxBytes: Int = 512 * 1024
) {
    fun fetch(startUrl: String): String {
        val normalized = UrlPolicy.normalizeAndValidate(startUrl).getOrThrow()
        val origin = URI(normalized)
        val robotsUrl = URI(
            origin.scheme, origin.rawAuthority, "/robots.txt", null, null
        ).toASCIIString()
        val robotsUri = URI(robotsUrl)
        val addresses = InetAddress.getAllByName(UrlPolicy.dnsLookupHost(robotsUri))
        require(addresses.isNotEmpty() && addresses.all(UrlPolicy::isPublicAddress)) {
            "The robots.txt host resolves to a local or non-public address."
        }

        val connection = (URL(robotsUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = connectTimeoutMs
            readTimeout = readTimeoutMs
            instanceFollowRedirects = false
            useCaches = false
            setRequestProperty("Accept", "text/plain,*/*;q=0.1")
            setRequestProperty("User-Agent", "SetuSfera-Android/0.1")
        }
        try {
            val status = connection.responseCode
            require(status in 200..299) { "robots.txt could not be retrieved (HTTP $status); crawl blocked by default." }
            val stream = connection.inputStream
            val bytes = stream.use { input ->
                val output = ByteArrayOutputStream()
                val buffer = ByteArray(4096)
                var total = 0
                while (true) {
                    if (Thread.currentThread().isInterrupted) throw InterruptedException("Robots request cancelled.")
                    val count = input.read(buffer)
                    if (count < 0) break
                    total += count
                    require(total <= maxBytes) { "robots.txt exceeds the 512 KiB safety limit." }
                    output.write(buffer, 0, count)
                }
                output.toByteArray()
            }
            val charset = connection.contentType
                ?.substringAfter("charset=", "")
                ?.substringBefore(';')
                ?.trim()
                ?.takeIf { it.isNotBlank() }
                ?.let { runCatching { Charset.forName(it) }.getOrNull() }
                ?: Charsets.UTF_8
            return String(bytes, charset)
        } finally {
            connection.disconnect()
        }
    }
}
