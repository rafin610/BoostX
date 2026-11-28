package com.boostx.app.ui.screens.memory

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap

@Immutable
data class KeepAppItem(
    val packageName: String,
    val name: String,
    val isProtected: Boolean,
    val isDefaultCategory: Boolean,
    val icon: ImageBitmap? = null,
)

@Immutable
data class KeepAppsUiState(
    val apps: List<KeepAppItem> = emptyList(),
    val searchQuery: String = "",
    val protectedCount: Int = 0,
    val isLoading: Boolean = true,
) {
    val filteredApps: List<KeepAppItem>
        get() {
            val query = searchQuery.trim()
            if (query.isEmpty()) return apps
            return apps.filter { item ->
                item.name.contains(query, ignoreCase = true) ||
                    item.packageName.contains(query, ignoreCase = true)
            }
        }
}
