package com.example.dogbreedsgallery.data.remote.dto

import com.squareup.moshi.Json

data class BreedDto(
    val id: Int,
    val name: String,
    val temperament: String? = null,
    val origin: String? = null,

    @Json(name = "life_span")
    val lifeSpan: String? = null,

    @Json(name = "bred_for")
    val bredFor: String? = null,

    @Json(name = "breed_group")
    val breedGroup: String? = null,

    val description: String? = null,
    val image: BreedImageDto? = null
)

data class BreedImageDto(
    val id: String? = null,
    val url: String? = null,
    val width: Int? = null,
    val height: Int? = null
)
