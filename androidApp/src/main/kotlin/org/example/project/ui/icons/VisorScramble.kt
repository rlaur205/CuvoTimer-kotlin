package org.example.project.ui.icons

import android.annotation.SuppressLint
import android.graphics.Color
import android.net.Uri
import android.view.MotionEvent
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.viewinterop.AndroidView
import java.io.ByteArrayInputStream

private const val HostLocal = "appassets.androidplatform.net"

@SuppressLint("SetJavaScriptEnabled")
@Composable
internal fun VisorScramble(
    puzzle: String,
    mezcla: String,
    modifier: Modifier,
    diagramaLocal: @Composable (Modifier) -> Unit,
) = key(puzzle, mezcla) {
    var listo by remember { mutableStateOf(false) }
    var fallo by remember { mutableStateOf(false) }
    Box(modifier) {
        if (!listo) diagramaLocal(Modifier.matchParentSize())
        if (!fallo) AndroidView(
            modifier = Modifier.matchParentSize().clearAndSetSemantics { },
            factory = { context ->
                object : WebView(context) {
                    override fun onTouchEvent(event: MotionEvent): Boolean = false
                }.apply {
                    setBackgroundColor(Color.TRANSPARENT)
                    isVerticalScrollBarEnabled = false
                    isHorizontalScrollBarEnabled = false
                    importantForAccessibility = WebView.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
                    settings.javaScriptEnabled = true
                    settings.allowContentAccess = false
                    settings.allowFileAccess = false
                    addJavascriptInterface(object {
                        @JavascriptInterface
                        fun listo() {
                            post { listo = true }
                        }
                    }, "CuvoViewer")
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) = true

                        override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse {
                            val url = request.url
                            if (url.scheme == "https" && url.host == HostLocal) {
                                val tipo = when (url.path) {
                                    "/index.html" -> "text/html"
                                    "/viewer.js" -> "text/javascript"
                                    else -> null
                                }
                                if (tipo != null) {
                                    return WebResourceResponse(tipo, "UTF-8", context.assets.open("scramble-viewer/${url.lastPathSegment}"))
                                }
                            }
                            return WebResourceResponse("text/plain", "UTF-8", 404, "Not Found", emptyMap(), ByteArrayInputStream(byteArrayOf()))
                        }

                        override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                            listo = false
                            fallo = true
                            return true
                        }
                    }
                    loadUrl(Uri.Builder().scheme("https").authority(HostLocal).path("/index.html")
                        .appendQueryParameter("puzzle", puzzle).appendQueryParameter("mezcla", mezcla).build().toString())
                }
            },
            onRelease = { it.destroy() },
        )
    }
}
