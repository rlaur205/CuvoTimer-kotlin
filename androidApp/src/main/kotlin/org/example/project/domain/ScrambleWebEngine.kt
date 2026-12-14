package org.example.project.domain

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.util.Log
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.example.project.platform.AndroidPlatformContext
import org.json.JSONObject
import java.io.ByteArrayInputStream

/** WebView local que reutiliza las tablas de búsqueda mientras permanezca activo. */
internal object ScrambleWebEngine {
    private const val HOST_LOCAL = "appassets.androidplatform.net"
    private const val PREFIJO_ASSET = "/scramble-engine/"
    private const val URL = "https://$HOST_LOCAL${PREFIJO_ASSET}index.html"
    private const val TIMEOUT_MS = 180_000L
    private val mutex = Mutex()
    private var webView: WebView? = null
    private var bridge: Bridge? = null
    private var listo = false
    private var pendiente: Peticion? = null
    private var siguienteId = 0L

    private class Peticion(val id: Long, val evento: String) {
        val resultado = CompletableDeferred<String>()
    }

    suspend fun generar(evento: String): String = withContext(Dispatchers.Main.immediate) {
        mutex.withLock {
            val peticion = Peticion(++siguienteId, evento)
            pendiente = peticion
            var agotoTiempo = false
            try {
                if (webView == null) iniciar() else if (listo) ejecutar(peticion)
                withTimeoutOrNull(TIMEOUT_MS) { peticion.resultado.await() }
                    ?: run {
                        agotoTiempo = true
                        throw IllegalStateException("La generación de la mezcla agotó el tiempo de espera")
                    }
            } finally {
                if (pendiente === peticion) {
                    pendiente = null
                    if (agotoTiempo) destruir()
                }
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun iniciar() {
        val context = checkNotNull(AndroidPlatformContext.contextOrNull()) { "Motor de mezclas no inicializado" }
        val view = WebView(context)
        val nuevoBridge = Bridge()
        webView = view
        bridge = nuevoBridge
        view.settings.javaScriptEnabled = true
        view.settings.allowContentAccess = false
        view.settings.allowFileAccess = false
        @Suppress("DEPRECATION")
        view.settings.allowFileAccessFromFileURLs = false
        @Suppress("DEPRECATION")
        view.settings.allowUniversalAccessFromFileURLs = false
        view.addJavascriptInterface(nuevoBridge, "CuvoEngine")
        view.webChromeClient = object : WebChromeClient() {
            override fun onConsoleMessage(consoleMessage: ConsoleMessage): Boolean {
                if (consoleMessage.messageLevel() == ConsoleMessage.MessageLevel.ERROR) {
                    Log.e("ScrambleWebEngine", "${consoleMessage.message()} (${consoleMessage.lineNumber()})")
                }
                return true
            }
        }
        view.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean = true

            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse {
                val uri = request.url
                val path = uri.path.orEmpty()
                if (uri.scheme == "https" && uri.host == HOST_LOCAL && path.startsWith(PREFIJO_ASSET)) {
                    val relativo = path.removePrefix(PREFIJO_ASSET)
                    val seguro = relativo.isNotEmpty() && !relativo.contains("..") && !relativo.contains('\\')
                    val mime = when {
                        !seguro -> null
                        relativo.endsWith(".html") -> "text/html"
                        relativo.endsWith(".js") || relativo.endsWith(".mjs") -> "text/javascript"
                        relativo.endsWith(".wasm") -> "application/wasm"
                        else -> null
                    }
                    if (mime != null) {
                        val encoding = if (mime == "application/wasm") null else "UTF-8"
                        runCatching { context.assets.open("scramble-engine/$relativo") }
                            .getOrNull()
                            ?.let { stream -> return WebResourceResponse(mime, encoding, stream) }
                    }
                }
                return WebResourceResponse("text/plain", "UTF-8", 404, "Not Found", emptyMap(), ByteArrayInputStream(byteArrayOf()))
            }

            override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                if (webView === view && url != URL) fallar(IllegalStateException("Página inesperada del motor de mezclas"))
            }

            override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                if (webView === view && request.isForMainFrame) {
                    fallar(IllegalStateException("No se pudo cargar el motor de mezclas"))
                }
            }

            override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                if (webView === view) fallar(IllegalStateException("Se cerró el motor de mezclas"))
                return true
            }
        }
        view.loadUrl(URL)
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            if (bridge === nuevoBridge && !listo) {
                fallar(IllegalStateException("No se pudo iniciar el motor de mezclas"))
            }
        }, 20_000L)
    }

    private fun ejecutar(peticion: Peticion) {
        webView?.evaluateJavascript("generarScramble(${peticion.id}, ${JSONObject.quote(peticion.evento)})", null)
    }

    private fun fallar(error: Throwable) {
        pendiente?.resultado?.completeExceptionally(error)
        pendiente = null
        destruir()
    }

    private fun destruir() {
        listo = false
        bridge = null
        webView?.destroy()
        webView = null
    }

    private class Bridge {
        @JavascriptInterface
        fun listo() {
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                if (bridge === this) {
                    listo = true
                    pendiente?.let(::ejecutar)
                }
            }
        }

        @JavascriptInterface
        fun resultado(id: Long, texto: String, error: String) {
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                if (bridge !== this) return@post
                val peticion = pendiente
                if (peticion?.id != id) return@post
                pendiente = null
                if (error.isEmpty() && texto.isNotBlank()) {
                    peticion.resultado.complete(texto)
                } else {
                    peticion.resultado.completeExceptionally(IllegalStateException(error.ifBlank { "Scramble vacío" }))
                }
            }
        }
    }
}
