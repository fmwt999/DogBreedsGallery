package com.example.dogbreedsgallery.data.remote

import com.example.dogbreedsgallery.data.remote.api.DogApiService
import com.example.dogbreedsgallery.data.remote.dto.BreedDto
import com.example.dogbreedsgallery.data.remote.dto.DogImageDto

class RemoteDataSource(
    private val dogApiService: DogApiService
) {

    suspend fun getBreeds(): List<BreedDto> {
        return dogApiService.getBreeds()
    }

    suspend fun getBreedImages(breedId: String): List<DogImageDto> {
        return dogApiService.getBreedImages(
            breedId = breedId,
            limit = 20
        )
    }
}