package com.example.dogbreedsgallery.di

import android.content.Context
import com.example.dogbreedsgallery.data.repository.BreedRepository

object AppDependencies {

    fun provideBreedRepository(context: Context): BreedRepository {
        val database = DatabaseModule.getDatabase(context)

        return BreedRepository(
            breedDao = database.breedDao(),
            dogApiService = NetworkModule.dogApiService
        )
    }
}
