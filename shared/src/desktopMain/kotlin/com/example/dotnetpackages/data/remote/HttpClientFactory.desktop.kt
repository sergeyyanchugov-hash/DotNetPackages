package com.example.dotnetpackages.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.engine.java.Java

actual fun createHttpClient(): HttpClient = HttpClient(Java) {
    install(HttpTimeout)
}
