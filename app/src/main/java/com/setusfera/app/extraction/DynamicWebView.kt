package com.setusfera.app.extraction

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.net.http.SslError
import android.os.Build
import android.webkit.CookieManager
import android.webkit.SslErrorHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebStorage
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import java.io.ByteArrayInputStream
import java.net.InetAddress
import java.net.URI
import java.util.concurrent.ConcurrentHashMap

/** Explicit opt-in renderer with constrained navigation and no JavaScript bridge. */
@Composable
fun DynamicPageWebView(
    url: String,
    modifier: Modifier = Modifier,
    onWebViewReady: (WebView?) -> Unit,
    onPageFinished: () -> Unit,
    onPageError: (String) -> Unit
) {
    val context = LocalContext.current
    val pageFinished = rememberUpdatedState(onPageFinished)
    val pageError = rememberUpdatedState(onPageError)
    val webViewReady = rememberUpdatedState(onWebViewReady)
    val webView = remember(url) {
        createSecureDynamicWebView(
            context, url,
            onRendered = { pageFinished.value.invoke() },
            onPageError = { pageError.value.invoke(it) }
        )
    }
    DisposableEffect(webView) {
        webViewReady.value.invoke(webView)
        onDispose {
            webView.stopLoading()
            (webView.parent as? android.view.ViewGroup)?.removeView(webView)
            webView.removeAllViews()
            WebStorage.getInstance().deleteAllData()
            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
            webView.destroy()
            webViewReady.value.invoke(null)
        }
    }
    AndroidView(factory = { webView.apply { loadUrl(url) } }, modifier = modifier, update = {})
}

@SuppressLint("SetJavaScriptEnabled")
private fun createSecureDynamicWebView(
    context: Context,
    initialUrl: String,
    onRendered: () -> Unit,
    onPageError: (String) -> Unit
): WebView {
    val webView = WebView(context)
    webView.settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        databaseEnabled = false
        setGeolocationEnabled(false)
        allowFileAccess = false
        allowContentAccess = false
        allowFileAccessFromFileURLs = false
        allowUniversalAccessFromFileURLs = false
        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        javaScriptCanOpenWindowsAutomatically = false
        setSupportMultipleWindows(false)
        loadsImagesAutomatically = true
        mediaPlaybackRequiresUserGesture = true
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) safeBrowsingEnabled = true
    }
    CookieManager.getInstance().setAcceptCookie(false)
    CookieManager.getInstance().setAcceptThirdPartyCookies(webView, false)
    WebView.setWebContentsDebuggingEnabled(false)
    webView.setDownloadListener { _, _, _, _, _ -> }
    val publicHostCache = ConcurrentHashMap<String, Boolean>()
    webView.webViewClient = object : WebViewClient() {
        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
            request.isForMainFrame &&
                !DynamicPageUrlPolicy.isSameOriginNavigation(request.url.toString(), initialUrl)

        override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
            if ((request.isForMainFrame && !DynamicPageUrlPolicy.isSameOriginNavigation(request.url.toString(), initialUrl)) ||
                !isPublicWebResource(request.url.toString(), publicHostCache)) {
                return WebResourceResponse(
                    "text/plain", "UTF-8", 403, "Blocked by SetuSfera network policy",
                    mapOf("Cache-Control" to "no-store"), ByteArrayInputStream(ByteArray(0))
                )
            }
            return null
        }

        override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
            if (!DynamicPageUrlPolicy.isSameOriginNavigation(url, initialUrl)) {
                view.stopLoading()
                onPageError("Navigation outside the starting origin was blocked.")
            }
        }

        override fun onPageFinished(view: WebView, url: String) {
            if (DynamicPageUrlPolicy.isSameOriginNavigation(url, initialUrl)) onRendered()
        }

        override fun onReceivedSslError(view: WebView, handler: SslErrorHandler, error: SslError) {
            handler.cancel()
            onPageError("TLS certificate validation failed.")
        }

        override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
            if (request.isForMainFrame) onPageError(error.description?.toString() ?: "Page load failed.")
        }
    }
    return webView
}

private fun isPublicWebResource(rawUrl: String, hostCache: ConcurrentHashMap<String, Boolean>): Boolean {
    val normalized = UrlPolicy.normalizeAndValidate(rawUrl).getOrNull() ?: return false
    val uri = runCatching { URI(normalized) }.getOrNull() ?: return false
    val host = UrlPolicy.dnsLookupHost(uri)
    return hostCache.computeIfAbsent(host.lowercase()) {
        runCatching {
            val addresses = InetAddress.getAllByName(host)
            addresses.isNotEmpty() && addresses.all(UrlPolicy::isPublicAddress)
        }.getOrDefault(false)
    }
}
