package com.example.dogbreedsgallery.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogbreedsgallery.data.repository.BreedRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BreedDetailsUiState(
    val imageUrls: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class BreedDetailsViewModel(
    private val repository: BreedRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BreedDetailsUiState())
    val uiState: StateFlow<BreedDetailsUiState> = _uiState.asStateFlow()

    fun loadImages(breedId: Int) {
        viewModelScope.launch {
            _uiState.value = BreedDetailsUiState(isLoading = true)

            try {
                val images = repository.getBreedImages(breedId)

                _uiState.value = BreedDetailsUiState(
                    imageUrls = images
                )
            } catch (e: Exception) {
                if (e is CancellationException) throw e

                _uiState.value = BreedDetailsUiState(
                    errorMessage = "Не удалось загрузить дополнительные фотографии."
                )
            }
        }
    }
}