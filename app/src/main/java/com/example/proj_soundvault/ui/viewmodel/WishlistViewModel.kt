package com.example.proj_soundvault.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.proj_soundvault.data.model.WishlistItem
import com.example.proj_soundvault.data.repository.WishlistRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WishlistUiState(
    val items: List<WishlistItem> = emptyList(),
    val wishlistedItemIds: Set<Int> = emptySet(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class WishlistViewModel(
    private val repository: WishlistRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WishlistUiState())
    val uiState: StateFlow<WishlistUiState> = _uiState.asStateFlow()

    // Simpan peta itemId -> idWishlist agar toggle dari Katalog/Detail tetap akurat walau search aktif
    private var itemToWishlistId: Map<Int, Int> = emptyMap()
    private var searchJob: Job? = null

    fun loadWishlists() {
        viewModelScope.launch {
            val query = _uiState.value.searchQuery
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getWishlists(query)
                .onSuccess { list ->
                    if (query.isBlank()) {
                        itemToWishlistId = list.associate { it.itemId to it.idWishlist }
                    }
                    _uiState.update {
                        it.copy(
                            items = list,
                            wishlistedItemIds = if (query.isBlank()) itemToWishlistId.keys else it.wishlistedItemIds,
                            isLoading = false
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300L)
            loadWishlists()
        }
    }

    fun toggleWishlist(itemId: Int) {
        if (_uiState.value.isSubmitting) return
        val existingId = itemToWishlistId[itemId]
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            if (existingId != null) {
                repository.deleteWishlist(existingId)
                    .onSuccess { msg ->
                        itemToWishlistId = itemToWishlistId - itemId
                        _uiState.update {
                            it.copy(
                                items = it.items.filterNot { w -> w.idWishlist == existingId },
                                wishlistedItemIds = itemToWishlistId.keys,
                                isSubmitting = false,
                                successMessage = msg
                            )
                        }
                    }
                    .onFailure { err ->
                        _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                    }
            } else {
                repository.addWishlist(itemId)
                    .onSuccess { added ->
                        itemToWishlistId = itemToWishlistId + (added.itemId to added.idWishlist)
                        _uiState.update {
                            it.copy(
                                items = listOf(added) + it.items,
                                wishlistedItemIds = itemToWishlistId.keys,
                                isSubmitting = false,
                                successMessage = "Produk disimpan ke wishlist"
                            )
                        }
                    }
                    .onFailure { err ->
                        _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                    }
            }
        }
    }

    fun updateNotes(idWishlist: Int, notes: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.updateNotes(idWishlist, notes)
                .onSuccess { updated ->
                    _uiState.update { state ->
                        state.copy(
                            items = state.items.map { if (it.idWishlist == idWishlist) updated else it },
                            isSubmitting = false,
                            successMessage = "Catatan wishlist diperbarui"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                }
        }
    }

    fun deleteWishlist(idWishlist: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.deleteWishlist(idWishlist)
                .onSuccess { msg ->
                    val removedItemId = itemToWishlistId.entries.firstOrNull { it.value == idWishlist }?.key
                    if (removedItemId != null) {
                        itemToWishlistId = itemToWishlistId - removedItemId
                    }
                    _uiState.update { state ->
                        state.copy(
                            items = state.items.filterNot { it.idWishlist == idWishlist },
                            wishlistedItemIds = itemToWishlistId.keys,
                            isSubmitting = false,
                            successMessage = msg
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    class Factory(private val repository: WishlistRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(WishlistViewModel::class.java)) {
                return WishlistViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
