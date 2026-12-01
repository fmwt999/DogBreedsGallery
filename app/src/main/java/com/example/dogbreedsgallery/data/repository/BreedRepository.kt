package com.example.dogbreedsgallery.data.repository

import com.example.dogbreedsgallery.data.local.LocalDataSource
import com.example.dogbreedsgallery.data.remote.RemoteDataSource
import com.example.dogbreedsgallery.domain.model.Breed
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class BreedRepository(
    private val localDataSource: LocalDataSource,
    private val remoteDataSource: RemoteDataSource
) {

    fun getBreeds(): Flow<List<Breed>> =
        localDataSource.getAllBreeds().map { breeds ->
            breeds.map { it.toDomain() }
        }

    fun getFavoriteBreeds(): Flow<List<Breed>> =
        localDataSource.getFavoriteBreeds().map { breeds ->
            breeds.map { it.toDomain() }
        }

    fun getBreedById(breedId: Int): Flow<Breed?> =
        localDataSource.getBreedById(breedId).map { breed ->
            breed?.toDomain()
        }

    suspend fun refreshBreeds() {
        val remoteBreeds = remoteDataSource.getBreeds()

        val currentBreeds = localDataSource.getAllBreeds().first()

        val favorites = currentBreeds
            .filter { it.isFavorite }
            .map { it.id }
            .toSet()

        val entities = remoteBreeds.map { breed ->
            breed.toEntity(isFavorite = breed.id in favorites)
        }

        localDataSource.insertBreeds(entities)
    }

    suspend fun updateFavorite(breedId: Int, isFavorite: Boolean) {
        localDataSource.updateFavorite(breedId, isFavorite)
    }

    suspend fun getBreedImages(breedId: Int): List<String> {
        return remoteDataSource
            .getBreedImages(breedId.toString())
            .map { it.url }
    }
}