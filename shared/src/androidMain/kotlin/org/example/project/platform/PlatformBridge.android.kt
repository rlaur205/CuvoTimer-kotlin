package org.example.project.platform

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import java.text.SimpleDateFormat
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

private class AndroidKeyValueStorage(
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
}

private val fallbackStorage by lazy { InMemoryStorage() }

actual fun platformStorage(): KeyValueStorage {
    val ctx = AndroidPlatformContext.contextOrNull() ?: return fallbackStorage
    val prefs = ctx.getSharedPreferences("timecuber_prefs", Context.MODE_PRIVATE)
    return AndroidKeyValueStorage(prefs)
}

actual fun currentEpochMillis(): Long = System.currentTimeMillis()

private val dateFormatLock = Any()
private val cachedDateFormatter = SimpleDateFormat("dd/MM/yy HH:mm", Locale("es", "ES"))

actual fun formatDateDdMmYyHhMm(epochMillis: Long): String = synchronized(dateFormatLock) {
    cachedDateFormatter.format(Date(epochMillis))
}

actual fun generateUuid(): String = UUID.randomUUID().toString()

actual fun appVersionString(): String {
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
actual fun KeepScreenOnEffect(enabled: Boolean) {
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
actual fun SystemBarsEffect(isDarkTheme: Boolean) {
    if (LocalInspectionMode.current) return
    val view = LocalView.current
    SideEffect {
        val window = view.context.findActivity()?.window ?: return@SideEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !isDarkTheme
        controller.isAppearanceLightNavigationBars = !isDarkTheme
    }
}
