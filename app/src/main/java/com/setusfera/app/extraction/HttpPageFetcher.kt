package com.setusfera.app.extraction

import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URI
import java.net.URL
import java.nio.charset.Charset

data class FetchedPage(
    val finalUrl: String,
    val statusCode: Int,
    val contentType: String?,
    val html: String
)

class HttpPageFetcher(
    private val connectTimeoutMs: Int = 12_000,
    private val readTimeoutMs: Int = 18_000,
    private val maxResponseBytes: Int = 2 * 1024 * 1024,
    private val maxRedirects: Int = 5,
    private val minRedirectDelayMs: Long = 0L
) {
    fun fetch(rawUrl: String, allowedHost: String? = null, allowXml: Boolean = false): FetchedPage {
        var current = UrlPolicy.normalizeAndValidate(rawUrl).getOrThrow()
        repeat(maxRedirects + 1) { redirectCount ->
            if (Thread.currentThread().isInterrupted) throw InterruptedException("Fetch cancelled.")
            if (redirectCount > 0 && minRedirectDelayMs > 0) {
                Thread.sleep(minRedirectDelayMs.coerceIn(500L, 30_000L))
                if (Thread.currentThread().isInterrupted) throw InterruptedException("Fetch cancelled.")
            }
            val uri = URI(current)
            if (allowedHost != null) {
                require(uri.host.equals(allowedHost, ignoreCase = true)) {
                    "The request left the crawl's allowed host."
                }
            }
            val addresses = InetAddress.getAllByName(UrlPolicy.dnsLookupHost(uri))
            require(addresses.isNotEmpty() && addresses.all(UrlPolicy::isPublicAddress)) {
                "The host resolves to a local or non-public network address."
            }

            val connection = (URL(current).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = connectTimeoutMs
                readTimeout = readTimeoutMs
                instanceFollowRedirects = false
                useCaches = false
                setRequestProperty(
                    "Accept",
                    if (allowXml) "application/xml,text/xml,application/xhtml+xml,text/html;q=0.8,*/*;q=0.1"
                    else "text/html,application/xhtml+xml;q=0.9,*/*;q=0.1"
                )
                setRequestProperty("User-Agent", "SetuSfera-Android/0.1")
            }
            try {
                val status = connection.responseCode
                if (status in 300..399) {
                    val location = connection.getHeaderField("Location")
                        ?: error("The server returned a redirect without a destination.")
                    require(redirectCount < maxRedirects) { "The page exceeded the redirect limit." }
                    current = UrlPolicy.normalizeAndValidate(uri.resolve(location).toString()).getOrThrow()
                    if (allowedHost != null) {
                        val redirectHost = URI(current).host
                        require(redirectHost.equals(allowedHost, ignoreCase = true)) {
                            "The redirect left the crawl's allowed host."
                        }
                    }
                    return@repeat
                }
                require(status in 200..299) { "The server returned HTTP $status." }
                val contentType = connection.contentType
                val isHtml = contentType == null ||
                    contentType.contains("text/html", true) ||
                    contentType.contains("application/xhtml+xml", true)
                val isXml = allowXml && contentType != null &&
                    (contentType.contains("application/xml", true) || contentType.contains("text/xml", true) ||
                        contentType.contains("application/rss+xml", true) ||
                        contentType.contains("application/atom+xml", true) ||
                        contentType.contains("+xml", true))
                require(isHtml || isXml) {
                    if (allowXml) "The response is not an HTML or XML document."
                    else "The response is not an HTML page."
                }
                val stream = connection.inputStream
                val bytes = stream.use { input ->
                    val output = ByteArrayOutputStream()
                    val buffer = ByteArray(8192)
                    var total = 0
                    while (true) {
                        if (Thread.currentThread().isInterrupted) throw InterruptedException("Fetch cancelled.")
                        val count = input.read(buffer)
                        if (count < 0) break
                        total += count
                        require(total <= maxResponseBytes) { "The page is larger than the configured response limit." }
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
                return FetchedPage(current, status, contentType, String(bytes, charset))
            } finally {
                connection.disconnect()
            }
        }
        error("The page could not be fetched.")
    }
}
