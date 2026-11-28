package com.boostx.app.data.source

import android.content.Context
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface AppIconLoader {
    fun getCachedIcon(packageName: String): ImageBitmap?
    suspend fun loadIcon(packageName: String): ImageBitmap?
}

@Singleton
class AppIconSource @Inject constructor(
    @ApplicationContext private val context: Context,
) : AppIconLoader {
    private val cache = object : LruCache<String, ImageBitmap>(MAX_CACHED_ICONS) {}

    override fun getCachedIcon(packageName: String): ImageBitmap? = cache.get(packageName)

    fun clearCache() {
        cache.evictAll()
    }

    fun trimToHalf() {
        cache.trimToSize((cache.size() / 2).coerceAtLeast(0))
    }

    fun cachedCount(): Int = cache.size()

    override suspend fun loadIcon(packageName: String): ImageBitmap? {
        cache.get(packageName)?.let { return it }

        return withContext(Dispatchers.IO) {
            cache.get(packageName)?.let { return@withContext it }

            val decoded = runCatching {
                val drawable = context.packageManager.getApplicationIcon(packageName)
                val targetSize = ICON_SIZE_PX
                drawable.toBitmap(width = targetSize, height = targetSize).asImageBitmap()
            }.getOrNull()

            if (decoded != null) {
                cache.put(packageName, decoded)
            }
            decoded
        }
    }

    private companion object {
        const val MAX_CACHED_ICONS = 80
        const val ICON_SIZE_PX = 128
    }
}
