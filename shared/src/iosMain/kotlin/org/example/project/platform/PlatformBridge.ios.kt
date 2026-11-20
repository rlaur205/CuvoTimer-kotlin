package org.example.project.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import platform.Foundation.NSBundle
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.NSUUID
import platform.Foundation.NSUserDefaults
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.timeIntervalSince1970
import platform.UIKit.UIApplication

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
