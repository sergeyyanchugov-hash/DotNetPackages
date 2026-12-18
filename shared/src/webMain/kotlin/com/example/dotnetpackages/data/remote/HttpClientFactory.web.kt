package com.example.dotnetpackages.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.engine.js.Js
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.HttpTimeout

actual fun createHttpClient(): HttpClient = HttpClient(Js) {
    install(HttpTimeout)
    HttpResponseValidator {
        handleResponseExceptionWithRequest { cause, _ ->
            // The browser engine reports a rejected fetch as kotlin.Error on Wasm.
            if (cause is Error && cause.message == "Fail to fetch") {
                throw IllegalStateException("NuGet fetch failed", cause)
            }
        }
    }
}
