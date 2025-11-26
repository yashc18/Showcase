package com.example.showcase

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.showcase.data.model.Item
import com.example.showcase.ui.detail.DetailScreen
import com.example.showcase.ui.list.ListScreen
import com.example.showcase.ui.list.ListUiState
import com.example.showcase.ui.theme.ShowcaseTheme
import com.example.showcase.viewmodel.ItemViewModel
import com.example.showcase.viewmodel.UiState
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class ShowcaseApplication : Application()

@Composable
fun App() {
    ShowcaseTheme {
        val navController = rememberNavController()
        val viewModel: ItemViewModel = hiltViewModel()
        
        val uiState by viewModel.uiState.collectAsState()
        
        NavHost(
            navController = navController,
            startDestination = "list"
        ) {
            composable("list") {
                val listUiState = when (val state = uiState) {
                    is UiState.Loading -> ListUiState.Loading
                    is UiState.Error -> ListUiState.Error(state.message)
                    is UiState.Success -> ListUiState.Success(
                        items = state.items,
                        favorites = state.favorites
                    )
                }
                
                ListScreen(
                    uiState = listUiState,
                    onRefresh = { viewModel.refresh() },
                    onRetry = { viewModel.retry() },
                    onItemClick = { item ->
                        navController.navigate("detail/${item.id}")
                    },
                    onToggleFavorite = { item ->
                        viewModel.toggleFavorite(item)
                    }
                )
            }
            composable("detail/{itemId}") { backStackEntry ->
                val itemId = backStackEntry.arguments?.getString("itemId")
                val item = when (val state = uiState) {
                    is UiState.Success -> itemId?.let { id -> state.items.find { it.id == id } }
                    else -> null
                }
                val isFavorite = when (val state = uiState) {
                    is UiState.Success -> itemId?.let { it in state.favorites } ?: false
                    else -> false
                }
                
                DetailScreen(
                    item = item,
                    isFavorite = isFavorite,
                    onBack = { navController.popBackStack() },
                    onToggleFavorite = { item ->
                        viewModel.toggleFavorite(item)
                    }
                )
            }
        }
    }
}


