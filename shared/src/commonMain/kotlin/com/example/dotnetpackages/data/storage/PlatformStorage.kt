package com.example.dotnetpackages.data.storage

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

internal interface StringStore {
    fun get(key: String): String?
    fun put(key: String, value: String)
}

internal expect class PlatformStorage : StringStore

internal inline fun <reified T> StringStore.read(key: String): T? =
    runCatching { get(key)?.let { Json.decodeFromString<T>(it) } }.getOrNull()

internal inline fun <reified T> StringStore.write(key: String, value: T) {
    // A denied browser storage permission or full disk must not break the UI.
    runCatching { put(key, Json.encodeToString(value)) }
}
