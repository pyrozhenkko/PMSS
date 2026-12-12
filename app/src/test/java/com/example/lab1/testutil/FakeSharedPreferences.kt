package com.example.lab1.testutil

import android.content.SharedPreferences

/** An in-memory SharedPreferences; a value of another type under a key throws ClassCastException like the real one. */
class FakeSharedPreferences : SharedPreferences {
    val values = mutableMapOf<String, Any?>()

    override fun getAll(): MutableMap<String, *> = values
    override fun getString(key: String, defValue: String?): String? = get(key, defValue)
    override fun getStringSet(key: String, defValues: MutableSet<String>?): MutableSet<String>? = defValues
    override fun getInt(key: String, defValue: Int): Int = if (contains(key)) values[key] as Int else defValue
    override fun getLong(key: String, defValue: Long): Long = if (contains(key)) values[key] as Long else defValue
    override fun getFloat(key: String, defValue: Float): Float = if (contains(key)) values[key] as Float else defValue
    override fun getBoolean(key: String, defValue: Boolean): Boolean = if (contains(key)) values[key] as Boolean else defValue
    override fun contains(key: String): Boolean = values.containsKey(key)
    override fun edit(): SharedPreferences.Editor = Editor()
    override fun registerOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
    override fun unregisterOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit

    @Suppress("UNCHECKED_CAST")
    private fun <T> get(key: String, default: T): T = if (values.containsKey(key)) values[key] as T else default

    private inner class Editor : SharedPreferences.Editor {
        private val pending = mutableMapOf<String, Any?>()
        override fun putString(key: String, value: String?) = apply { pending[key] = value }
        override fun putStringSet(key: String, values: MutableSet<String>?) = apply { pending[key] = values }
        override fun putInt(key: String, value: Int) = apply { pending[key] = value }
        override fun putLong(key: String, value: Long) = apply { pending[key] = value }
        override fun putFloat(key: String, value: Float) = apply { pending[key] = value }
        override fun putBoolean(key: String, value: Boolean) = apply { pending[key] = value }
        override fun remove(key: String) = apply { pending.remove(key); values.remove(key) }
        override fun clear() = apply { values.clear() }
        override fun commit(): Boolean {
            values.putAll(pending)
            return true
        }

        override fun apply() {
            commit()
        }
    }
}
