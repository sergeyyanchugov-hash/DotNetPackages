package com.example.dotnetpackages.ui.navigation

import kotlinx.browser.window
import org.w3c.dom.events.Event

internal object BrowserAddress : PackageAddress {
    private val packageHash = Regex("#/package/([A-Za-z0-9_.-]{1,100})")

    override fun show(packageId: String?) {
        window.location.hash = if (packageId == null) "#/" else "#/package/$packageId"
    }

    override fun observe(onChange: (String?) -> Unit): () -> Unit {
        fun read() = onChange(packageHash.matchEntire(window.location.hash)?.groupValues?.get(1))
        val listener: (Event) -> Unit = { read() }
        read()
        window.addEventListener("hashchange", listener)
        return { window.removeEventListener("hashchange", listener) }
    }
}
