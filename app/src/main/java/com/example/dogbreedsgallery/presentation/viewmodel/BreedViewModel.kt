
package com.example.dogbreedsgallery.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogbreedsgallery.data.repository.BreedRepository
import com.example.dogbreedsgallery.domain.model.Breed
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BreedUiState(
    val breeds: List<Breed> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val filteredBreeds: List<Breed>
        get() = breeds.filter {
            it.name.contains(searchQuery, ignoreCase = true)
        }
}

sealed interface BreedUiEvent {
    data object RefreshSuccess : BreedUiEvent
    data object RefreshError : BreedUiEvent
}

class BreedViewModel(
    private val repository: BreedRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BreedUiState())
    val uiState: StateFlow<BreedUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<BreedUiEvent>()
    val events = _events.asSharedFlow()

    init {
        observeBreeds()
        refreshBreeds()
    }

    private fun observeBreeds() {
        viewModelScope.launch {
            repository.getBreeds().collect { breeds ->
                _uiState.update {
                    it.copy(breeds = breeds)
                }
            }
        }
    }

    fun refreshBreeds() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null)
            }

            try {
                repository.refreshBreeds()
                _events.emit(BreedUiEvent.RefreshSuccess)

            } catch (e: Exception) {
                if (e is CancellationException) throw e

                _uiState.update {
                    it.copy(
                        errorMessage = "Не удалось загрузить породы. Проверьте подключение к интернету."
                    )
                }

                _events.emit(BreedUiEvent.RefreshError)

            } finally {
                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update {
            it.copy(searchQuery = query)
        }
    }

    fun updateFavorite(breedId: Int, isFavorite: Boolean) {
        viewModelScope.launch {
            repository.updateFavorite(breedId, isFavorite)
        }
    }
}
