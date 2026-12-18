package com.example.dotnetpackages.data.storage

import android.content.Context

internal actual class PlatformStorage(context: Context) : StringStore {
    private val preferences = context.getSharedPreferences("nuget", Context.MODE_PRIVATE)

    override fun get(key: String): String? = preferences.getString(key, null)

    override fun put(key: String, value: String) {
        preferences.edit().putString(key, value).apply()
    }
}
