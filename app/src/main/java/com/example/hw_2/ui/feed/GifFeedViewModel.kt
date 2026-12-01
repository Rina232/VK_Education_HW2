package com.example.hw_2.ui.feed

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.hw_2.BuildConfig
import com.example.hw_2.R
import com.example.hw_2.data.GifItem
import com.example.hw_2.data.GifRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class GifFeedViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GifRepository(application)
    private val pageSize = application.resources.getInteger(R.integer.page_size)

    private val _state = MutableStateFlow(FeedUiState())
    val state: StateFlow<FeedUiState> = _state

    private var offset = 0

    init {
        loadFirstPage()
    }

    fun loadFirstPage() {
        if (BuildConfig.GIPHY_API_KEY.isBlank()) {
            _state.value = FeedUiState(isLoading = false, errorMessage = R.string.error_no_api_key)
            return
        }
        _state.value = FeedUiState(isLoading = true)
        viewModelScope.launch {
            try {
                val items = repository.loadPage(0).distinctBy { it.id }
                offset = pageSize
                repository.saveToCache(items)
                _state.value = FeedUiState(
                    items = items,
                    isLoading = false,
                    errorMessage = if (items.isEmpty()) R.string.error_empty else null,
                    endReached = items.size < pageSize
                )
            } catch (e: IOException) {
                showCacheOrError()
            } catch (e: HttpException) {
                showCacheOrError()
            }
        }
    }

    fun loadMore() {
        val current = _state.value
        if (current.isLoading || current.isLoadingMore || current.pageError ||
            current.endReached || current.items.isEmpty()
        ) {
            return
        }
        _state.value = current.copy(isLoadingMore = true)
        viewModelScope.launch {
            try {
                val newItems = repository.loadPage(offset)
                offset += pageSize
                val deletedIds = _state.value.deletedItems.map { it.id }
                val visibleNewItems = newItems.filter { it.id !in deletedIds }
                val allItems = (_state.value.items + visibleNewItems).distinctBy { it.id }
                repository.saveToCache(allItems)
                _state.value = _state.value.copy(
                    items = allItems,
                    isLoadingMore = false,
                    endReached = newItems.size < pageSize
                )
            } catch (e: IOException) {
                _state.value = _state.value.copy(isLoadingMore = false, pageError = true)
            } catch (e: HttpException) {
                _state.value = _state.value.copy(isLoadingMore = false, pageError = true)
            }
        }
    }

    fun retryPage() {
        _state.value = _state.value.copy(pageError = false)
        loadMore()
    }

    fun deleteItem(item: GifItem) {
        val current = _state.value
        if (current.items.none { it.id == item.id }) return
        _state.value = current.copy(
            items = current.items.filter { it.id != item.id },
            deletedItems = current.deletedItems + item
        )
    }

    fun restoreLastDeleted() {
        val current = _state.value
        val lastDeleted = current.deletedItems.lastOrNull() ?: return
        val newItems = if (current.items.any { it.id == lastDeleted.id }) {
            current.items
        } else {
            current.items + lastDeleted
        }
        _state.value = current.copy(
            items = newItems,
            deletedItems = current.deletedItems.dropLast(1)
        )
    }

    fun offlineMessageShown() {
        _state.value = _state.value.copy(showOfflineMessage = false)
    }

    private suspend fun showCacheOrError() {
        val cachedItems: List<GifItem> = repository.loadFromCache()
        if (cachedItems.isNotEmpty()) {
            offset = cachedItems.size
            _state.value = FeedUiState(
                items = cachedItems,
                isLoading = false,
                showOfflineMessage = true
            )
        } else {
            _state.value = FeedUiState(isLoading = false, errorMessage = R.string.error_network)
        }
    }
}
