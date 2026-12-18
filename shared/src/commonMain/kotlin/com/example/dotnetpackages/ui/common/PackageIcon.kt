package com.example.dotnetpackages.ui.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.unit.dp
import dotnetpackages.shared.generated.resources.Res
import io.ktor.client.HttpClient
import io.ktor.client.plugins.timeout
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.URLProtocol
import io.ktor.http.Url
import io.ktor.http.isSuccess
import io.ktor.utils.io.readRemaining
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.io.readByteArray
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.jetbrains.compose.resources.painterResource

internal val LocalPackageIconLoader = staticCompositionLocalOf<PackageIconLoader?> { null }

internal class PackageIconLoader(private val client: HttpClient) {
    private val cache = LinkedHashMap<String, ImageBitmap>()
    private val cacheLock = Mutex()

    suspend fun load(iconUrl: String): ImageBitmap? {
        cacheLock.withLock {
            cache.remove(iconUrl)?.let {
                cache[iconUrl] = it
                return it
            }
        }
        val bitmap = withContext(Dispatchers.Default) { fetchIcon(iconUrl) } ?: return null
        cacheLock.withLock {
            cache[iconUrl] = bitmap
            if (cache.size > CACHE_SIZE) cache.remove(cache.keys.first())
        }
        return bitmap
    }

    private suspend fun fetchIcon(iconUrl: String): ImageBitmap? {
        return try {
            val url = Url(iconUrl)
            val host = Res.readBytes("files/nuget-icon-host.txt").decodeToString().trim()
            if (url.protocol != URLProtocol.HTTPS || url.host != host || url.port != 443) return null

            client.prepareGet(url) {
                timeout { requestTimeoutMillis = 5_000 }
            }.execute { response ->
                if (!response.status.isSuccess()) return@execute null
                val bytes = response.bodyAsChannel().readRemaining(MAX_ICON_BYTES + 1).readByteArray()
                if (bytes.isEmpty() || bytes.size > MAX_ICON_BYTES) null else bytes.decodeToImageBitmap()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    private companion object {
        const val CACHE_SIZE = 32
        const val MAX_ICON_BYTES = 1_048_576L
    }
}

@Composable
internal fun PackageIcon(packageId: String, iconUrl: String?, modifier: Modifier) {
    val loader = LocalPackageIconLoader.current
    val bitmap = key(iconUrl, loader) {
        val image by produceState<ImageBitmap?>(null) {
            if (!iconUrl.isNullOrBlank()) value = loader?.load(iconUrl)
        }
        image
    }

    val localIcon = getPackageDrawableResource(packageId)
    val painter = when {
        bitmap != null -> remember(bitmap) { BitmapPainter(bitmap) }
        localIcon != null -> painterResource(localIcon)
        else -> null
    }
    if (painter != null) {
        Image(
            painter = painter,
            contentDescription = null,
            modifier = modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFF4F4F4))
                .padding(4.dp)
        )
    } else {
        Icon(
            imageVector = Icons.Default.Extension,
            contentDescription = null,
            modifier = modifier,
            tint = MaterialTheme.colorScheme.primary
        )
    }
}
