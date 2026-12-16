package com.example.dotnetpackages.data.storage

import kotlinx.browser.localStorage

internal actual class PlatformStorage : StringStore {
    override fun get(key: String): String? = localStorage.getItem("nuget.$key")

    override fun put(key: String, value: String) {
        localStorage.setItem("nuget.$key", value)
    }
}
