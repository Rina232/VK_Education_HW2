package com.example.hw_2.ui.feed

import com.example.hw_2.data.GifItem

data class FeedUiState(
    val items: List<GifItem> = emptyList(),
    val deletedItems: List<GifItem> = emptyList(),
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val errorMessage: Int? = null,
    val pageError: Boolean = false,
    val endReached: Boolean = false,
    val showOfflineMessage: Boolean = false
)
