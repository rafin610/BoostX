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
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

interface AppIconLoader {
    fun getCachedIcon(packageName: String): ImageBitmap?
    suspend fun loadIcon(packageName: String): ImageBitmap?
    fun observeCacheUpdates(): Flow<Int> = flowOf(0)

    suspend fun preloadIcons(packageNames: Collection<String>) {
        for (pkg in packageNames) {
            if (getCachedIcon(pkg) == null) {
                loadIcon(pkg)
            }
        }
    }
}

@Singleton
class AppIconSource @Inject constructor(
    @ApplicationContext private val context: Context,
) : AppIconLoader {
    private val cache = object : LruCache<String, ImageBitmap>(MAX_CACHED_ICONS) {}
    private val _cacheUpdates = MutableStateFlow(0)

    override fun getCachedIcon(packageName: String): ImageBitmap? = cache.get(packageName)

    override fun observeCacheUpdates(): Flow<Int> = _cacheUpdates.asStateFlow()

    fun clearCache() {
        cache.evictAll()
        _cacheUpdates.update { it + 1 }
    }

    fun trimToHalf() {
        cache.trimToSize((cache.size() / 2).coerceAtLeast(0))
        _cacheUpdates.update { it + 1 }
    }

    fun cachedCount(): Int = cache.size()

    override suspend fun loadIcon(packageName: String): ImageBitmap? {
        cache.get(packageName)?.let { return it }

        val decoded = decodeAndCacheIcon(packageName)
        if (decoded != null) {
            _cacheUpdates.update { it + 1 }
        }
        return decoded
    }

    override suspend fun preloadIcons(packageNames: Collection<String>) {
        val missing = packageNames
            .asSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && cache.get(it) == null }
            .distinct()
            .toList()
        if (missing.isEmpty()) return

        val semaphore = Semaphore(MAX_CONCURRENT_ICON_LOADS)
        var loadedAny = false
        coroutineScope {
            missing.map { pkg ->
                async(Dispatchers.IO) {
                    semaphore.withPermit {
                        if (decodeAndCacheIcon(pkg) != null) {
                            loadedAny = true
                        }
                    }
                }
            }.awaitAll()
        }
        if (loadedAny) {
            _cacheUpdates.update { it + 1 }
        }
    }

    private suspend fun decodeAndCacheIcon(packageName: String): ImageBitmap? {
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
        const val MAX_CONCURRENT_ICON_LOADS = 4
    }
}
