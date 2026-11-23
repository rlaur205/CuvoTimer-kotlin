package org.example.project.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSBundle
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.NSUUID
import platform.Foundation.NSUserDefaults
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.stringWithContentsOfURL
import platform.Foundation.timeIntervalSince1970
import platform.UIKit.UIApplication
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UniformTypeIdentifiers.UTTypeCommaSeparatedText
import platform.UniformTypeIdentifiers.UTTypeJSON
import platform.UniformTypeIdentifiers.UTTypePlainText
import platform.darwin.NSObject

private class IosKeyValueStorage(
    private val defaults: NSUserDefaults = NSUserDefaults.standardUserDefaults,
) : KeyValueStorage {
    override fun getString(key: String): String? = defaults.stringForKey(key)
    override fun putString(key: String, value: String) { defaults.setObject(value, forKey = key) }
    override fun getBoolean(key: String, default: Boolean): Boolean =
        if (defaults.objectForKey(key) == null) default else defaults.boolForKey(key)
    override fun putBoolean(key: String, value: Boolean) { defaults.setBool(value, forKey = key) }
    override fun getDouble(key: String, default: Double): Double =
        if (defaults.objectForKey(key) == null) default else defaults.doubleForKey(key)
    override fun putDouble(key: String, value: Double) { defaults.setDouble(value, forKey = key) }
    override fun getInt(key: String, default: Int): Int =
        if (defaults.objectForKey(key) == null) default else defaults.integerForKey(key).toInt()
    override fun putInt(key: String, value: Int) { defaults.setInteger(value.toLong(), forKey = key) }
}

private val iosStorage by lazy { IosKeyValueStorage() }

actual fun platformStorage(): KeyValueStorage = iosStorage

actual fun currentEpochMillis(): Long = (NSDate().timeIntervalSince1970 * 1000.0).toLong()

private val iosDateFormatter: NSDateFormatter by lazy {
    NSDateFormatter().apply {
        dateFormat = "dd/MM/yy HH:mm"
        locale = NSLocale(localeIdentifier = "es_ES")
    }
}

actual fun formatDateDdMmYyHhMm(epochMillis: Long): String {
    val date = NSDate.dateWithTimeIntervalSince1970(epochMillis / 1000.0)
    return iosDateFormatter.stringFromDate(date)
}

actual fun generateUuid(): String = NSUUID().UUIDString

actual fun appVersionString(): String {
    val info = NSBundle.mainBundle.infoDictionary
    val short = info?.get("CFBundleShortVersionString") as? String
    val build = info?.get("CFBundleVersion") as? String
    return when {
        short != null && build != null -> "$short ($build)"
        short != null -> short
        else -> "1.0 (1)"
    }
}

@Composable
actual fun KeepScreenOnEffect(enabled: Boolean) {
    DisposableEffect(enabled) {
        UIApplication.sharedApplication.idleTimerDisabled = enabled
        onDispose {
            UIApplication.sharedApplication.idleTimerDisabled = false
        }
    }
}

@Composable
actual fun SystemBarsEffect(isDarkTheme: Boolean) {
    // Managed by ComposeUIViewController / SwiftUI host on iOS.
}

@OptIn(ExperimentalForeignApi::class)
private class IosDocumentPickerDelegate(
    private val onUrl: (NSURL) -> Unit,
    private val onError: (String) -> Unit,
) : NSObject(), UIDocumentPickerDelegateProtocol {
    override fun documentPicker(controller: UIDocumentPickerViewController, didPickDocumentsAtURLs: List<*>) {
        val url = didPickDocumentsAtURLs.firstOrNull() as? NSURL
        if (url != null) {
            onUrl(url)
        } else {
            onError("No se seleccionó ningún archivo.")
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun rememberTextFilePicker(
    onFileLoaded: (ArchivoTextoSeleccionado) -> Unit,
    onError: (String) -> Unit,
): () -> Unit {
    val currentOnLoaded by rememberUpdatedState(onFileLoaded)
    val currentOnError by rememberUpdatedState(onError)

    val delegate = remember {
        IosDocumentPickerDelegate(
            onUrl = { url ->
                val accessed = url.startAccessingSecurityScopedResource()
                try {
                    val content = NSString.stringWithContentsOfURL(url, encoding = NSUTF8StringEncoding, error = null)
                    if (content != null) {
                        val name = url.lastPathComponent ?: "archivo.txt"
                        currentOnLoaded(ArchivoTextoSeleccionado(nombreArchivo = name, contenido = content))
                    } else {
                        currentOnError("No se pudo leer el archivo como texto UTF-8.")
                    }
                } finally {
                    if (accessed) url.stopAccessingSecurityScopedResource()
                }
            },
            onError = { msg -> currentOnError(msg) },
        )
    }

    return {
        val rootVc = UIApplication.sharedApplication.keyWindow?.rootViewController
        if (rootVc != null) {
            val picker = UIDocumentPickerViewController(
                forOpeningContentTypes = listOf(UTTypePlainText, UTTypeJSON, UTTypeCommaSeparatedText),
                asCopy = true,
            )
            picker.delegate = delegate
            picker.allowsMultipleSelection = false
            rootVc.presentViewController(picker, animated = true, completion = null)
        } else {
            currentOnError("No se pudo abrir el selector de archivos.")
        }
    }
}
