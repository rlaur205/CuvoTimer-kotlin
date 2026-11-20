package org.example.project.platform

import androidx.compose.runtime.Composable

interface KeyValueStorage {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
    fun getBoolean(key: String, default: Boolean): Boolean
    fun putBoolean(key: String, value: Boolean)
    fun getDouble(key: String, default: Double): Double
    fun putDouble(key: String, value: Double)
    fun getInt(key: String, default: Int): Int
    fun putInt(key: String, value: Int)
}

class InMemoryStorage : KeyValueStorage {
    private val map = mutableMapOf<String, Any>()
    override fun getString(key: String): String? = map[key] as? String
    override fun putString(key: String, value: String) { map[key] = value }
    override fun getBoolean(key: String, default: Boolean): Boolean = (map[key] as? Boolean) ?: default
    override fun putBoolean(key: String, value: Boolean) { map[key] = value }
    override fun getDouble(key: String, default: Double): Double = (map[key] as? Double) ?: default
    override fun putDouble(key: String, value: Double) { map[key] = value }
    override fun getInt(key: String, default: Int): Int = (map[key] as? Int) ?: default
    override fun putInt(key: String, value: Int) { map[key] = value }
}

expect fun platformStorage(): KeyValueStorage

expect fun currentEpochMillis(): Long

expect fun formatDateDdMmYyHhMm(epochMillis: Long): String

expect fun generateUuid(): String

expect fun appVersionString(): String

@Composable
expect fun KeepScreenOnEffect(enabled: Boolean)

@Composable
expect fun SystemBarsEffect(isDarkTheme: Boolean)
