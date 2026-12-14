package org.example.project.domain

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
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
import java.security.SecureRandom

/** WebView local que reutiliza las tablas de búsqueda mientras permanezca activo. */
internal object ScrambleWebEngine {
    private const val URL = "file:///android_asset/scramble-engine/index.html"
    private const val TIMEOUT_MS = 180_000L
    private val mutex = Mutex()
    private val random = SecureRandom()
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
        view.settings.blockNetworkLoads = true
        view.addJavascriptInterface(nuevoBridge, "CuvoEngine")
        view.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean = true
            override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                if (webView === view && url != URL) fallar(IllegalStateException("Página inesperada del motor de mezclas"))
            }
            override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                if (webView === view) fallar(IllegalStateException("No se pudo cargar el motor de mezclas"))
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
        fun enteroAleatorio(): Long = random.nextInt().toLong() and 0xffffffffL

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
