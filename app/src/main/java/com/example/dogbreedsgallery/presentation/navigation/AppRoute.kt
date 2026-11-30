package com.example.dogbreedsgallery.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoute : NavKey {

    @Serializable
    data object Catalog : AppRoute

    @Serializable
    data object Favorites : AppRoute

    @Serializable
    data class Details(
        val breedId: Int
    ) : AppRoute
}