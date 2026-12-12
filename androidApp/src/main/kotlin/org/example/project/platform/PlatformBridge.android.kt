package org.example.project.platform

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import android.icu.text.DateFormat
import android.net.Uri
import android.provider.OpenableColumns
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Date
import java.util.Locale
import java.util.UUID

object AndroidPlatformContext {
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    internal fun contextOrNull(): Context? = appContext
}

internal const val NOMBRE_PREFERENCIAS = "timecuber_prefs"

private class AndroidKeyValueStorage(
    private val context: Context,
    private val prefs: SharedPreferences,
) : KeyValueStorage {
    override fun getString(key: String): String? = prefs.getString(key, null)

    override fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    override fun getBoolean(key: String, default: Boolean): Boolean = prefs.getBoolean(key, default)

    override fun putBoolean(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    override fun getDouble(key: String, default: Double): Double {
        if (!prefs.contains(key)) return default
        return Double.fromBits(prefs.getLong(key, default.toRawBits()))
    }

    override fun putDouble(key: String, value: Double) {
        prefs.edit().putLong(key, value.toRawBits()).apply()
    }

    override fun getInt(key: String, default: Int): Int = prefs.getInt(key, default)

    override fun putInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }

    override fun readLargeText(key: String): String? {
        val file = File(context.filesDir, "$key.json")
        if (file.exists()) {
            return try {
                file.readText(Charsets.UTF_8)
            } catch (_: Exception) {
                prefs.getString(key, null)
            }
        }
        return prefs.getString(key, null)
    }

    override fun writeLargeText(key: String, value: String) {
        val dir = context.filesDir
        val tmp = File(dir, "$key.json.tmp")
        val target = File(dir, "$key.json")
        tmp.writeText(value, Charsets.UTF_8)
        if (!tmp.renameTo(target)) {
            target.writeText(value, Charsets.UTF_8)
            tmp.delete()
        }
        if (prefs.contains(key)) {
            prefs.edit().remove(key).apply()
        }
    }
}

private val fallbackStorage by lazy { InMemoryStorage() }

fun platformStorage(): KeyValueStorage {
    val ctx = AndroidPlatformContext.contextOrNull() ?: return fallbackStorage
    val prefs = ctx.getSharedPreferences(NOMBRE_PREFERENCIAS, Context.MODE_PRIVATE)
    return AndroidKeyValueStorage(ctx, prefs)
}

fun currentEpochMillis(): Long = System.currentTimeMillis()

/** Fecha del historial en el idioma y la región de la interfaz. */
@Composable
internal fun fechaHistorial(epochMillis: Long, soloDia: Boolean = false): String {
    val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val formato = remember(locale, soloDia) {
        DateFormat.getInstanceForSkeleton(if (soloDia) "MMdd" else "yyMMddjm", locale)
    }
    return remember(formato, epochMillis) { formato.format(Date(epochMillis)) }
}

fun generateUuid(): String = UUID.randomUUID().toString()

fun appVersionString(): String {
    val ctx = AndroidPlatformContext.contextOrNull() ?: return "1.0 (1)"
    return try {
        val info = ctx.packageManager.getPackageInfo(ctx.packageName, 0)
        val name = info.versionName ?: "1.0"
        val code = if (android.os.Build.VERSION.SDK_INT >= 28) info.longVersionCode else @Suppress("DEPRECATION") info.versionCode.toLong()
        "$name ($code)"
    } catch (_: Exception) {
        "1.0 (1)"
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun KeepScreenOnEffect(enabled: Boolean) {
    if (LocalInspectionMode.current) return
    val view = LocalView.current
    DisposableEffect(view, enabled) {
        val window = view.context.findActivity()?.window
        if (enabled) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
}

@Composable
fun SystemBarsEffect(isDarkTheme: Boolean) {
    if (LocalInspectionMode.current) return
    val view = LocalView.current
    SideEffect {
        val window = view.context.findActivity()?.window ?: return@SideEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !isDarkTheme
        controller.isAppearanceLightNavigationBars = !isDarkTheme
    }
}

private fun resolverNombreArchivo(context: Context, uri: Uri): String {
    try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) {
                    val name = cursor.getString(idx)
                    if (!name.isNullOrBlank()) return name
                }
            }
        }
    } catch (_: Exception) {
        // Fallback below
    }
    return uri.lastPathSegment?.substringAfterLast('/')?.substringAfterLast(':') ?: "archivo.txt"
}

@Composable
fun rememberTextFilePicker(
    onFileLoaded: (ArchivoTextoSeleccionado) -> Unit,
    onError: (String) -> Unit,
): () -> Unit {
    if (LocalInspectionMode.current) return {}
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentOnLoaded by rememberUpdatedState(onFileLoaded)
    val currentOnError by rememberUpdatedState(onError)

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            try {
                val archivo = withContext(Dispatchers.IO) {
                    val nombre = resolverNombreArchivo(context, uri)
                    val texto = context.contentResolver.openInputStream(uri)?.use { stream ->
                        stream.readBytes().toString(Charsets.UTF_8)
                    } ?: throw IllegalStateException("No se pudo abrir el archivo seleccionado.")
                    ArchivoTextoSeleccionado(nombreArchivo = nombre, contenido = texto)
                }
                currentOnLoaded(archivo)
            } catch (e: Exception) {
                currentOnError(e.message ?: "No se pudo leer el archivo seleccionado.")
            }
        }
    }

    return {
        try {
            launcher.launch(
                arrayOf(
                    "text/plain",
                    "text/csv",
                    "text/comma-separated-values",
                    "application/json",
                    "application/octet-stream",
                    "*/*",
                ),
            )
        } catch (e: Exception) {
            currentOnError(e.message ?: "No se pudo abrir el selector de archivos.")
        }
    }
}
