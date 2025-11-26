package com.example.showcase.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.showcase.data.datastore.FavoritesStore
import com.example.showcase.data.model.Item
import com.example.showcase.data.repository.ItemRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface UiState {
    data object Loading : UiState
    data class Error(val message: String) : UiState
    data class Success(
        val items: List<Item>,
        val favorites: Set<String> = emptySet()
    ) : UiState
}

@HiltViewModel
class ItemViewModel @Inject constructor(
    private val repository: ItemRepository,
    private val favoritesStore: FavoritesStore
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<UiState> = combine(
        repository.getItems(),
        favoritesStore.favoriteIds,
        _isLoading,
        _error
    ) { items, favorites, isLoading, error ->
        when {
            error != null -> UiState.Error(error)
            isLoading -> UiState.Loading
            else -> UiState.Success(items = items, favorites = favorites)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UiState.Loading
    )

    fun refresh() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                kotlinx.coroutines.delay(1000)
                _isLoading.value = false
            } catch (e: Exception) {
                _error.value = e.message ?: "Unknown error occurred"
                _isLoading.value = false
            }
        }
    }

    fun retry() {
        _error.value = null
        refresh()
    }

    fun toggleFavorite(item: Item) {
        viewModelScope.launch {
            try {
                favoritesStore.toggleFavorite(item.id)
            } catch (e: Exception) {
                _error.value = "Failed to update favorites"
            }
        }
    }

    fun getItemById(id: String): StateFlow<Item?> {
        return repository.getItemById(id)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = null
            )
    }
}



