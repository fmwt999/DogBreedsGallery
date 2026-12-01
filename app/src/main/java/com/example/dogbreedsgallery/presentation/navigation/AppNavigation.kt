
package com.example.dogbreedsgallery.presentation.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.dogbreedsgallery.di.AppDependencies
import com.example.dogbreedsgallery.presentation.screens.catalog.CatalogScreen
import com.example.dogbreedsgallery.presentation.screens.details.DetailsScreen
import com.example.dogbreedsgallery.presentation.screens.favorites.FavoritesScreen
import com.example.dogbreedsgallery.presentation.viewmodel.BreedDetailsViewModel
import com.example.dogbreedsgallery.presentation.viewmodel.BreedUiEvent
import com.example.dogbreedsgallery.presentation.viewmodel.BreedViewModel
import com.example.dogbreedsgallery.presentation.viewmodel.FavoritesViewModel

@Composable
fun AppNavigation() {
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

    val uiState by breedViewModel.uiState.collectAsStateWithLifecycle()
    val detailsUiState by detailsViewModel.uiState.collectAsStateWithLifecycle()
    val favoriteBreeds by favoritesViewModel.favoriteBreeds.collectAsStateWithLifecycle()

    val backStack = rememberNavBackStack(AppRoute.Catalog)
    val currentRoute = backStack.lastOrNull()

    val snackbarHostState = remember { SnackbarHostState() }

    // Получение одноразовых событий от BreedViewModel
    LaunchedEffect(breedViewModel) {
        breedViewModel.events.collect { event ->
            when (event) {
                BreedUiEvent.RefreshSuccess -> {
                    snackbarHostState.showSnackbar(
                        message = "Каталог успешно обновлён"
                    )
                }

                BreedUiEvent.RefreshError -> {
                    snackbarHostState.showSnackbar(
                        message = "Не удалось обновить каталог"
                    )
                }
            }
        }
    }

    LaunchedEffect(currentRoute) {
        if (currentRoute is AppRoute.Details) {
            detailsViewModel.loadImages(currentRoute.breedId)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        bottomBar = {
            if (
                currentRoute is AppRoute.Catalog ||
                currentRoute is AppRoute.Favorites
            ) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    NavigationBarItem(
                        selected = currentRoute is AppRoute.Catalog,
                        onClick = {
                            if (currentRoute !is AppRoute.Catalog) {
                                backStack.clear()
                                backStack.add(AppRoute.Catalog)
                            }
                        },
                        icon = { Text("🐕") },
                        label = { Text("Каталог") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )

                    NavigationBarItem(
                        selected = currentRoute is AppRoute.Favorites,
                        onClick = {
                            if (currentRoute !is AppRoute.Favorites) {
                                backStack.clear()
                                backStack.add(AppRoute.Favorites)
                            }
                        },
                        icon = { Text("★") },
                        label = { Text("Избранное") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavDisplay(
            backStack = backStack,
            modifier = Modifier.padding(innerPadding),
            onBack = {
                if (backStack.size > 1) {
                    backStack.removeLastOrNull()
                }
            },
            entryProvider = { key ->
                when (key) {
                    is AppRoute.Catalog -> NavEntry(key) {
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
                                backStack.add(AppRoute.Details(breed.id))
                            }
                        )
                    }

                    is AppRoute.Favorites -> NavEntry(key) {
                        FavoritesScreen(
                            breeds = favoriteBreeds,
                            onBreedClick = { breed ->
                                backStack.add(AppRoute.Details(breed.id))
                            },
                            onRemoveClick = { breedId ->
                                favoritesViewModel.removeFromFavorites(breedId)
                            }
                        )
                    }

                    is AppRoute.Details -> NavEntry(key) {
                        val breed = uiState.breeds.find {
                            it.id == key.breedId
                        }

                        if (breed != null) {
                            DetailsScreen(
                                breed = breed,
                                imageUrls = detailsUiState.imageUrls,
                                onBackClick = {
                                    if (backStack.size > 1) {
                                        backStack.removeLastOrNull()
                                    }
                                },
                                onFavoriteClick = {
                                    breedViewModel.updateFavorite(
                                        breed.id,
                                        !breed.isFavorite
                                    )
                                }
                            )
                        } else {
                            Text("Порода не найдена")
                        }
                    }

                    else -> error("Неизвестный маршрут: $key")
                }
            }
        )
    }
}
