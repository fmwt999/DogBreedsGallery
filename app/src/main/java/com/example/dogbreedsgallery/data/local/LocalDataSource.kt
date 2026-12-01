package com.example.dogbreedsgallery.data.local

import com.example.dogbreedsgallery.data.local.dao.BreedDao
import com.example.dogbreedsgallery.data.local.entity.BreedEntity
import kotlinx.coroutines.flow.Flow

class LocalDataSource(
    private val breedDao: BreedDao
) {

    fun getAllBreeds(): Flow<List<BreedEntity>> {
        return breedDao.getAllBreeds()
    }

    fun getFavoriteBreeds(): Flow<List<BreedEntity>> {
        return breedDao.getFavoriteBreeds()
    }

    fun getBreedById(breedId: Int): Flow<BreedEntity?> {
        return breedDao.getBreedById(breedId)
    }

    suspend fun insertBreeds(breeds: List<BreedEntity>) {
        breedDao.insertBreeds(breeds)
    }

    suspend fun updateFavorite(breedId: Int, isFavorite: Boolean) {
        breedDao.updateFavorite(breedId, isFavorite)
    }
}