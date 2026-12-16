package com.example.proj_soundvault.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.proj_soundvault.data.model.OfferConstants
import com.example.proj_soundvault.data.model.TransactionOffer
import com.example.proj_soundvault.data.repository.OfferRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OfferUiState(
    val activeTab: String = OfferConstants.TAB_OUTGOING,
    val searchQuery: String = "",
    val selectedStatus: String? = null,
    val offers: List<TransactionOffer> = emptyList(),
    val pendingOutgoingItemIds: Set<Int> = emptySet(),
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class OfferViewModel(
    private val repository: OfferRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OfferUiState())
    val uiState: StateFlow<OfferUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun loadOffers() {
        val current = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getOffers(
                type = current.activeTab,
                status = current.selectedStatus,
                search = current.searchQuery
            )
                .onSuccess { list ->
                    _uiState.update { it.copy(offers = list, isLoading = false) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(errorMessage = err.message, isLoading = false) }
                }
        }
    }

    fun onTabSelected(tab: String) {
        if (_uiState.value.activeTab == tab) return
        searchJob?.cancel()
        _uiState.update { it.copy(activeTab = tab, errorMessage = null) }
        loadOffers()
    }

    // Pencarian teks dengan debounce 300 ms (SRS 3.5 & NFR-2)
    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300L)
            loadOffers()
        }
    }

    fun onStatusSelected(status: String?) {
        _uiState.update { it.copy(selectedStatus = status) }
        loadOffers()
    }

    fun loadPendingOutgoingItemIds() {
        viewModelScope.launch {
            repository.getOffers(
                type = OfferConstants.TAB_OUTGOING,
                status = OfferConstants.STATUS_PENDING
            ).onSuccess { list ->
                _uiState.update { it.copy(pendingOutgoingItemIds = list.map { o -> o.itemId }.toSet()) }
            }
        }
    }

    fun submitOffer(
        itemId: Int,
        offerType: String,
        offeredPrice: Double? = null,
        onSuccess: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            repository.createOffer(
                itemId = itemId,
                offerType = offerType,
                offeredPrice = offeredPrice
            )
                .onSuccess { msg ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = msg,
                            pendingOutgoingItemIds = it.pendingOutgoingItemIds + itemId
                        )
                    }
                    loadOffers()
                    onSuccess(msg)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                }
        }
    }

    fun respondOffer(
        offerId: Int,
        action: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            repository.respondOffer(offerId, action)
                .onSuccess { msg ->
                    _uiState.update { it.copy(isSubmitting = false, successMessage = msg) }
                    loadOffers()
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                }
        }
    }

    fun cancelOffer(
        offerId: Int,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            repository.cancelOffer(offerId)
                .onSuccess { msg ->
                    _uiState.update { it.copy(isSubmitting = false, successMessage = msg) }
                    loadOffers()
                    loadPendingOutgoingItemIds()
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                }
        }
    }

    fun completeOffer(
        offerId: Int,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            repository.completeOffer(offerId)
                .onSuccess { msg ->
                    _uiState.update { it.copy(isSubmitting = false, successMessage = msg) }
                    loadOffers()
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    class Factory(private val repository: OfferRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(OfferViewModel::class.java)) {
                return OfferViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
