package com.example.dogbreedsgallery.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogbreedsgallery.data.repository.BreedRepository
import com.example.dogbreedsgallery.domain.model.Breed
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val repository: BreedRepository
) : ViewModel() {

    val favoriteBreeds: StateFlow<List<Breed>> =
        repository.getFavoriteBreeds()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    fun removeFromFavorites(breedId: Int) {
        viewModelScope.launch {
            repository.updateFavorite(
                breedId = breedId,
                isFavorite = false
            )
        }
    }
}