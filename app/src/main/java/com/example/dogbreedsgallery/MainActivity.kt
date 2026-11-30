package com.example.dogbreedsgallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dogbreedsgallery.di.AppDependencies
import com.example.dogbreedsgallery.domain.model.Breed
import com.example.dogbreedsgallery.presentation.screens.catalog.CatalogScreen
import com.example.dogbreedsgallery.presentation.screens.details.DetailsScreen
import com.example.dogbreedsgallery.presentation.screens.favorites.FavoritesScreen
import com.example.dogbreedsgallery.presentation.viewmodel.BreedDetailsViewModel
import com.example.dogbreedsgallery.presentation.viewmodel.BreedViewModel
import com.example.dogbreedsgallery.presentation.viewmodel.FavoritesViewModel
import com.example.dogbreedsgallery.ui.theme.DogBreedsGalleryTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            DogBreedsGalleryTheme {

                val context = LocalContext.current

                val breedViewModel: BreedViewModel = viewModel(
                    factory = AppDependencies.provideBreedViewModelFactory(context)
                )

                val detailsViewModel: BreedDetailsViewModel = viewModel(
                    factory = AppDependencies.provideBreedDetailsViewModelFactory(context)
                )

                val favoritesViewModel: FavoritesViewModel = viewModel(
                    factory = AppDependencies.provideFavoritesViewModelFactory(context)
                )

                val uiState by breedViewModel.uiState
                    .collectAsStateWithLifecycle()

                val detailsUiState by detailsViewModel.uiState
                    .collectAsStateWithLifecycle()

                val favoriteBreeds by favoritesViewModel.favoriteBreeds
                    .collectAsStateWithLifecycle()

                var selectedTab by remember {
                    mutableStateOf("catalog")
                }

                var selectedBreedId by remember {
                    mutableStateOf<Int?>(null)
                }

                var previousTab by remember {
                    mutableStateOf("catalog")
                }

                val selectedBreed: Breed? = uiState.breeds.find {
                    it.id == selectedBreedId
                }

                LaunchedEffect(selectedBreedId) {
                    selectedBreedId?.let { breedId ->
                        detailsViewModel.loadImages(breedId)
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (selectedBreed == null) {
                            NavigationBar {

                                NavigationBarItem(
                                    selected = selectedTab == "catalog",
                                    onClick = {
                                        selectedTab = "catalog"
                                    },
                                    icon = {
                                        Text("🐕")
                                    },
                                    label = {
                                        Text("Каталог")
                                    }
                                )

                                NavigationBarItem(
                                    selected = selectedTab == "favorites",
                                    onClick = {
                                        selectedTab = "favorites"
                                    },
                                    icon = {
                                        Text("★")
                                    },
                                    label = {
                                        Text("Избранное")
                                    }
                                )
                            }
                        }
                    }
                ) { innerPadding ->

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {

                        if (selectedBreed != null) {

                            DetailsScreen(
                                breed = selectedBreed,
                                imageUrls = detailsUiState.imageUrls,
                                onBackClick = {
                                    selectedBreedId = null
                                    selectedTab = previousTab
                                },
                                onFavoriteClick = {
                                    breedViewModel.updateFavorite(
                                        selectedBreed.id,
                                        !selectedBreed.isFavorite
                                    )
                                }
                            )

                        } else {

                            when (selectedTab) {

                                "catalog" -> {
                                    CatalogScreen(
                                        uiState = uiState,
                                        onSearchQueryChange = {
                                            breedViewModel.updateSearchQuery(it)
                                        },
                                        onFavoriteClick = { breedId, isFavorite ->
                                            breedViewModel.updateFavorite(
                                                breedId,
                                                isFavorite
                                            )
                                        },
                                        onRetry = {
                                            breedViewModel.refreshBreeds()
                                        },
                                        onBreedClick = { breed ->
                                            previousTab = "catalog"
                                            selectedBreedId = breed.id
                                        }
                                    )
                                }

                                "favorites" -> {
                                    FavoritesScreen(
                                        breeds = favoriteBreeds,
                                        onBreedClick = { breed ->
                                            previousTab = "favorites"
                                            selectedBreedId = breed.id
                                        },
                                        onRemoveClick = { breedId ->
                                            favoritesViewModel.removeFromFavorites(
                                                breedId
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
