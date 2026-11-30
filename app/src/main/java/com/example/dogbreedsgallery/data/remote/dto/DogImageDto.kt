package com.example.dogbreedsgallery.data.remote.dto

data class DogImageDto(
    val id: String,
    val url: String,
    val width: Int? = null,
    val height: Int? = null
)
