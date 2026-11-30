package com.example.dogbreedsgallery.data.repository

import com.example.dogbreedsgallery.data.local.dao.BreedDao
import com.example.dogbreedsgallery.data.remote.api.DogApiService
import com.example.dogbreedsgallery.domain.model.Breed
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class BreedRepository(
    private val breedDao: BreedDao,
    private val dogApiService: DogApiService
) {

    fun getBreeds(): Flow<List<Breed>> {
        return breedDao.getAllBreeds().map { breeds ->
            breeds.map { it.toDomain() }
        }
    }

    fun getFavoriteBreeds(): Flow<List<Breed>> {
        return breedDao.getFavoriteBreeds().map { breeds ->
            breeds.map { it.toDomain() }
        }
    }

    fun getBreedById(breedId: Int): Flow<Breed?> {
        return breedDao.getBreedById(breedId).map { breed ->
            breed?.toDomain()
        }
    }

    suspend fun refreshBreeds() {
        val remoteBreeds = dogApiService.getBreeds()

        // Получаем текущие данные, чтобы не потерять избранное
        val currentBreeds = breedDao.getAllBreeds().first()

        val favorites = currentBreeds
            .filter { it.isFavorite }
            .map { it.id }
            .toSet()

        val entities = remoteBreeds.map { breed ->
            breed.toEntity(isFavorite = breed.id in favorites)
        }

        breedDao.insertBreeds(entities)
    }

    suspend fun updateFavorite(breedId: Int, isFavorite: Boolean) {
        breedDao.updateFavorite(breedId, isFavorite)
    }
    suspend fun getBreedImages(breedId: Int): List<String> {
        return dogApiService.getBreedImages(
            breedId = breedId.toString(),
            limit = 20
        ).map { image ->
            image.url
        }
    }
}
