package com.example.dogbreedsgallery.data.remote.api

import com.example.dogbreedsgallery.data.remote.dto.BreedDto
import retrofit2.http.GET

interface DogApiService {

    @GET("breeds")
    suspend fun getBreeds(): List<BreedDto>
}
