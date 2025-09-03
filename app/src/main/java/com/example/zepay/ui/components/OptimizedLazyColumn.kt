
package com.example.zepay.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Optimized LazyColumn with pagination, empty state, error handling
 */
@Composable
fun <T : Any> OptimizedLazyColumn(
    items: List<T>,
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    isLoading: Boolean = false,
    error: String? = null,
    emptyMessage: String = "Məlumat yoxdur",
    loadMoreThreshold: Int = 5, // Son 5 itemə çatanda load more
    onLoadMore: (() -> Unit)? = null,
    itemKey: ((item: T) -> Any)? = null, // Performance üçün key
    itemContent: @Composable LazyItemScope.(T) -> Unit
) {
    var isLoadingMore by remember { mutableStateOf(false) }

    // Load more trigger
    LaunchedEffect(items.size, state.layoutInfo.visibleItemsInfo) {
        if (!isLoading && !isLoadingMore && onLoadMore != null) {
            val lastVisibleIndex = state.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            val totalItems = items.size

            if (totalItems > 0 && lastVisibleIndex >= totalItems - loadMoreThreshold) {
                isLoadingMore = true
                onLoadMore()
                isLoadingMore = false
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        when {
            // Error state
            error != null -> {
                ErrorState(
                    message = error,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // Loading initial data
            isLoading && items.isEmpty() -> {
                LoadingState(
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // Empty state
            items.isEmpty() -> {
                EmptyState(
                    message = emptyMessage,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // Content
            else -> {
                LazyColumn(
                    state = state,
                    contentPadding = contentPadding,
                    verticalArrangement = verticalArrangement,
                    horizontalAlignment = horizontalAlignment,
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Items with proper key for performance
                    items(
                        items = items,
                        key = itemKey
                    ) { item ->
                        itemContent(item)
                    }

                    // Loading more indicator
                    if (isLoadingMore) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingState(modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorState(message: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.padding(16.dp)) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun EmptyState(message: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.padding(16.dp)) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

// Performance helper extensions
fun <T> List<T>.chunked(size: Int = 50): List<List<T>> {
    return this.chunked(size)
}

// Key generators for different entities
object ItemKeys {
    fun forIncomingGood(item: com.example.zepay.data.entities.IncomingGood): String {
        return "incoming_${item.id}_${item.date.time}"
    }

    fun forDailyTaken(item: com.example.zepay.data.entities.DailyTaken): String {
        return "taken_${item.id}_${item.date.time}"
    }

    fun forDailySent(item: com.example.zepay.data.entities.DailySent): String {
        return "sent_${item.id}_${item.date.time}"
    }

    fun forDailyExpense(item: com.example.zepay.data.entities.DailyExpense): String {
        return "expense_${item.id}_${item.date.time}"
    }

    fun forInitialBalance(item: com.example.zepay.data.entities.InitialBalance): String {
        return "balance_${item.id}_${item.date.time}"
    }
}

// Search optimization helper
@Composable
fun <T> rememberSearchFilter(
    items: List<T>,
    query: String,
    searchFields: (T) -> List<String>
): List<T> {
    return remember(items, query) {
        if (query.isBlank()) {
            items
        } else {
            val lowercaseQuery = query.lowercase().trim()
            items.filter { item ->
                searchFields(item).any { field ->
                    field.lowercase().contains(lowercaseQuery)
                }
            }
        }
    }
}