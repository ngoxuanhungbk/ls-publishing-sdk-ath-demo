package com.leansoft.leansoftpublishingsdk.utils

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import androidx.core.content.edit
import javax.inject.Singleton

@Singleton
class SharedPreferenceUtils @Inject constructor(@ApplicationContext val context: Context) {
    private val sharedPreferences get() = context.getSharedPreferences("my_prefs", Context.MODE_PRIVATE)

    fun setString(key: String, value: String) {
        sharedPreferences.edit { putString(key, value) }
    }

    fun getString(key: String, defaultValue: String? = null): String? {
        return sharedPreferences.getString(key, defaultValue)
    }

    fun setBoolean(key: String, value: Boolean) {
        sharedPreferences.edit { putBoolean(key, value) }
    }

    fun getBoolean(key: String, defaultValue: Boolean = false): Boolean {
        return sharedPreferences.getBoolean(key, defaultValue)
    }

    fun setInt(key: String, value: Int) {
        sharedPreferences.edit { putInt(key, value) }
    }

    fun getInt(key: String, defaultValue: Int = 0): Int {
        return sharedPreferences.getInt(key, defaultValue)
    }

    fun setLong(key: String, value: Long) {
        sharedPreferences.edit { putLong(key, value) }
    }

    fun getLong(key: String, defaultValue: Long = 0L): Long {
        return sharedPreferences.getLong(key, defaultValue)
    }

    fun setLanguageCode(languageCode: String) {
        setString("language_code", languageCode)
    }

    fun getLanguageCode(): String {
        return getString("language_code") ?: "en"
    }

    fun setRated(isRated: Boolean) {
        setBoolean("is_rated", isRated)
    }

    fun isRated(): Boolean {
        return getBoolean("is_rated", false)
    }
}