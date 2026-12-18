package com.example.dotnetpackages.data.storage

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.util.Base64

internal actual class PlatformStorage(
    private val directory: Path = Path.of(System.getProperty("user.home"), ".dotnetpackages")
) : StringStore {
    private fun file(key: String): Path =
        directory.resolve(Base64.getUrlEncoder().encodeToString(key.encodeToByteArray()) + ".json")

    override fun get(key: String): String? =
        file(key).takeIf { Files.isRegularFile(it) }?.let { Files.readString(it) }

    override fun put(key: String, value: String) {
        Files.createDirectories(directory)
        val temp = Files.createTempFile(directory, "nuget", ".tmp")
        try {
            Files.writeString(temp, value)
            Files.move(temp, file(key), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
        } finally {
            Files.deleteIfExists(temp)
        }
    }
}
