package com.setusfera.app.extraction

import java.net.URI

/** URL rules shared by the opt-in dynamic renderer and JVM tests. */
object DynamicPageUrlPolicy {
    fun isSameOriginNavigation(candidate: String, initialUrl: String): Boolean {
        val candidateUrl = UrlPolicy.normalizeAndValidate(candidate).getOrNull() ?: return false
        val initial = UrlPolicy.normalizeAndValidate(initialUrl).getOrNull() ?: return false
        val candidateUri = runCatching { URI(candidateUrl) }.getOrNull() ?: return false
        val initialUri = runCatching { URI(initial) }.getOrNull() ?: return false
        return candidateUri.scheme.equals(initialUri.scheme, ignoreCase = true) &&
            candidateUri.host.equals(initialUri.host, ignoreCase = true) &&
            effectivePort(candidateUri) == effectivePort(initialUri)
    }

    private fun effectivePort(uri: URI): Int = when {
        uri.port != -1 -> uri.port
        uri.scheme.equals("https", ignoreCase = true) -> 443
        else -> 80
    }
}
