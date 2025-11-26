package com.example.showcase.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.showcase.data.model.Item
import com.example.showcase.ui.list.components.ListItemTile

sealed interface ListUiState {
    data object Loading : ListUiState
    data class Error(val message: String) : ListUiState
    data class Success(
        val items: List<Item>,
        val favorites: Set<String> = emptySet()
    ) : ListUiState
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun ListScreen(
    uiState: ListUiState,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onItemClick: (Item) -> Unit,
    onToggleFavorite: (Item) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(""))
    }

    var refreshing by remember { mutableStateOf(false) }

    val pullRefreshState = rememberPullRefreshState(
        refreshing = refreshing,
        onRefresh = {
            refreshing = true
            onRefresh()
        }
    )

    LaunchedEffect(uiState) {
        refreshing = uiState is ListUiState.Loading
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Showcase") },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .pullRefresh(pullRefreshState)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    placeholder = { Text("Search") },
                    singleLine = true
                )

                when (uiState) {
                    ListUiState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    is ListUiState.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = uiState.message)
                                Button(
                                    onClick = onRetry,
                                    modifier = Modifier.padding(top = 16.dp)
                                ) {
                                    Text("Retry")
                                }
                            }
                        }
                    }

                    is ListUiState.Success -> {
                        val filteredItems = remember(uiState.items, searchQuery.text) {
                            if (searchQuery.text.isBlank()) {
                                uiState.items
                            } else {
                            uiState.items.filter {
                                it.title.contains(searchQuery.text, ignoreCase = true) ||
                                        it.shortDescription.contains(searchQuery.text, ignoreCase = true) ||
                                        it.description.contains(searchQuery.text, ignoreCase = true)
                            }
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = filteredItems,
                                key = { it.id }
                            ) { item ->
                                ListItemTile(
                                    item = item,
                                    isFavorite = item.id in uiState.favorites,
                                    onClick = onItemClick,
                                    onToggleFavorite = onToggleFavorite
                                )
                            }
                        }
                    }
                }
            }

            PullRefreshIndicator(
                refreshing = refreshing,
                state = pullRefreshState,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ListScreenLoadingPreview() {
    ListScreen(
        uiState = ListUiState.Loading,
        onRefresh = {},
        onRetry = {},
        onItemClick = {},
        onToggleFavorite = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun ListScreenErrorPreview() {
    ListScreen(
        uiState = ListUiState.Error("Something went wrong"),
        onRefresh = {},
        onRetry = {},
        onItemClick = {},
        onToggleFavorite = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun ListScreenSuccessPreview() {
    val sampleItems = listOf(
        Item("1", "Item 1", "Short description 1", "Longer description 1", "https://example.com/1.jpg"),
        Item("2", "Item 2", "Short description 2", "Longer description 2", "https://example.com/2.jpg"),
        Item("3", "Item 3", "Short description 3", "Longer description 3", "https://example.com/3.jpg")
    )
    ListScreen(
        uiState = ListUiState.Success(
            items = sampleItems,
            favorites = setOf("1", "3")
        ),
        onRefresh = {},
        onRetry = {},
        onItemClick = {},
        onToggleFavorite = {}
    )
}
