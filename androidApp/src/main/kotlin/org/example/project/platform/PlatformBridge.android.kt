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
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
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
    private val lockArchivo = Any()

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

    override fun readLargeText(key: String): String? = synchronized(lockArchivo) {
        val file = File(context.filesDir, "$key.json")
        if (file.exists()) {
            return@synchronized try {
                file.readText(Charsets.UTF_8)
            } catch (_: Exception) {
                prefs.getString(key, null)
            }
        }
        return@synchronized prefs.getString(key, null)
    }

    override fun writeLargeText(key: String, value: String) = synchronized(lockArchivo) {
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

    override fun backupCorruptLargeText(key: String) = synchronized(lockArchivo) {
        val dir = context.filesDir
        val timestamp = System.currentTimeMillis()
        val file = File(dir, "$key.json")
        if (file.exists()) {
            try {
                val backup = File(dir, "$key.corrupt.$timestamp.json")
                if (!file.renameTo(backup)) {
                    file.copyTo(backup, overwrite = true)
                    file.delete()
                }
            } catch (_: Exception) {
            }
        }
        if (prefs.contains(key)) {
            try {
                val legado = prefs.getString(key, null)
                if (legado != null) {
                    File(dir, "$key.corrupt.$timestamp.legacy.json").writeText(legado, Charsets.UTF_8)
                }
                prefs.edit().remove(key).apply()
            } catch (_: Exception) {
            }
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
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            window.isNavigationBarContrastEnforced = false
        }
    }
}

@Composable
internal fun OcultarBarraEstado(oculta: Boolean) {
    if (LocalInspectionMode.current || !oculta) return
    val view = LocalView.current
    DisposableEffect(view) {
        val window = view.context.findActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val tipo = WindowInsetsCompat.Type.statusBars()
        controller?.hide(tipo)
        onDispose { controller?.show(tipo) }
    }
}

internal const val MAX_IMPORT_FILE_BYTES = 16 * 1024 * 1024

internal fun leerTextoConLimite(stream: InputStream, maxBytes: Int = MAX_IMPORT_FILE_BYTES): String {
    val buffer = ByteArray(8192)
    val out = ByteArrayOutputStream()
    var total = 0L
    while (true) {
        val leidos = stream.read(buffer)
        if (leidos <= 0) break
        total += leidos
        if (total > maxBytes) {
            throw IllegalArgumentException("El archivo es demasiado grande para importarlo (máximo ${maxBytes / (1024 * 1024)} MB).")
        }
        out.write(buffer, 0, leidos)
    }
    return out.toString(Charsets.UTF_8.name())
}

private fun resolverTamanoArchivo(context: Context, uri: Uri): Long? {
    try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (idx >= 0 && !cursor.isNull(idx)) {
                    return cursor.getLong(idx)
                }
            }
        }
    } catch (_: Exception) {
    }
    return null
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
                    val tamano = resolverTamanoArchivo(context, uri)
                    if (tamano != null && tamano > MAX_IMPORT_FILE_BYTES) {
                        throw IllegalArgumentException("El archivo es demasiado grande para importarlo (máximo ${MAX_IMPORT_FILE_BYTES / (1024 * 1024)} MB).")
                    }
                    val nombre = resolverNombreArchivo(context, uri)
                    val texto = context.contentResolver.openInputStream(uri)?.use { stream ->
                        leerTextoConLimite(stream)
                    } ?: throw IllegalStateException("No se pudo abrir el archivo seleccionado.")
                    ArchivoTextoSeleccionado(nombreArchivo = nombre, contenido = texto)
                }
                currentOnLoaded(archivo)
            } catch (_: OutOfMemoryError) {
                currentOnError("El archivo es demasiado grande para importarlo.")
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
