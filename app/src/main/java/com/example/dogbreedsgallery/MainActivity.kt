package com.example.dogbreedsgallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dogbreedsgallery.di.AppDependencies
import com.example.dogbreedsgallery.presentation.screens.catalog.CatalogScreen
import com.example.dogbreedsgallery.presentation.viewmodel.BreedViewModel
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

                val uiState by breedViewModel.uiState
                    .collectAsStateWithLifecycle()

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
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
                            }
                        )
                    }
                }
            }
        }
    }
}
