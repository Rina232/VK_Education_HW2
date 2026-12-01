package com.example.hw_2.ui.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.res.stringResource
import com.example.hw_2.R
import com.example.hw_2.data.GifItem
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GifFeedScreen(viewModel: GifFeedViewModel) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val offlineText = stringResource(R.string.offline_cache_message)
    val deleteText = stringResource(R.string.delete)

    LaunchedEffect(state.showOfflineMessage) {
        if (state.showOfflineMessage) {
            viewModel.offlineMessageShown()
            snackbarHostState.showSnackbar(offlineText)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.feed_title)) },
                actions = {
                    TextButton(onClick = { viewModel.restoreLastDeleted() }) {
                        Text(text = stringResource(R.string.restore))
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val error = state.errorMessage
            when {
                state.isLoading -> FullScreenLoading()
                error != null -> ErrorStub(message = error, onRetry = { viewModel.loadFirstPage() })
                else -> GifGrid(
                    items = state.items,
                    isLoadingMore = state.isLoadingMore,
                    hasPageError = state.pageError,
                    onLoadMore = { viewModel.loadMore() },
                    onRetryPage = { viewModel.retryPage() },
                    onItemClick = { index, item ->
                        val position = index + 1
                        val message = if (item.title.isBlank()) {
                            context.getString(R.string.gif_position_message, position)
                        } else {
                            context.getString(R.string.gif_position_with_title_message, position, item.title)
                        }
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            val result = snackbarHostState.showSnackbar(
                                message = message,
                                actionLabel = deleteText,
                                duration = SnackbarDuration.Short
                            )
                            if (result == SnackbarResult.ActionPerformed) {
                                viewModel.deleteItem(item)
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun GifGrid(
    items: List<GifItem>,
    isLoadingMore: Boolean,
    hasPageError: Boolean,
    onLoadMore: () -> Unit,
    onRetryPage: () -> Unit,
    onItemClick: (Int, GifItem) -> Unit
) {
    val gridState = rememberLazyStaggeredGridState()
    val spacing = dimensionResource(R.dimen.grid_spacing)

    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Fixed(integerResource(R.integer.grid_columns)),
        state = gridState,
        contentPadding = PaddingValues(dimensionResource(R.dimen.grid_padding)),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalItemSpacing = spacing,
        modifier = Modifier.fillMaxSize()
    ) {
        itemsIndexed(items, key = { _, item -> item.id }) { index, item ->
            GifCard(item = item, onClick = { onItemClick(index, item) })
            if (index == items.lastIndex) {
                LaunchedEffect(items.size) {
                    onLoadMore()
                }
            }
        }
        if (isLoadingMore) {
            item(span = StaggeredGridItemSpan.FullLine) {
                LoadingMoreFooter()
            }
        }
        if (hasPageError) {
            item(span = StaggeredGridItemSpan.FullLine) {
                PageErrorFooter(onRetry = onRetryPage)
            }
        }
    }
}
