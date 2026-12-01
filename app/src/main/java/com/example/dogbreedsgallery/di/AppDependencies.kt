package com.example.dogbreedsgallery.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.dogbreedsgallery.data.repository.BreedRepository
import com.example.dogbreedsgallery.presentation.viewmodel.BreedViewModel
import com.example.dogbreedsgallery.presentation.viewmodel.BreedDetailsViewModel
import com.example.dogbreedsgallery.presentation.viewmodel.FavoritesViewModel
import com.example.dogbreedsgallery.data.local.LocalDataSource
import com.example.dogbreedsgallery.data.remote.RemoteDataSource

object AppDependencies {

    fun provideBreedRepository(context: Context): BreedRepository {
        val database = DatabaseModule.getDatabase(context)

        val localDataSource = LocalDataSource(
            database.breedDao()
        )

        val remoteDataSource = RemoteDataSource(
            NetworkModule.dogApiService
        )

        return BreedRepository(
            localDataSource = localDataSource,
            remoteDataSource = remoteDataSource
        )
    }

    fun provideBreedViewModelFactory(
        context: Context
    ): ViewModelProvider.Factory {

        return object : ViewModelProvider.Factory {

            override fun <T : ViewModel> create(
                modelClass: Class<T>
            ): T {
                if (modelClass.isAssignableFrom(BreedViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return BreedViewModel(
                        repository = provideBreedRepository(context)
                    ) as T
                }

                throw IllegalArgumentException(
                    "Unknown ViewModel class: ${modelClass.name}"
                )
            }
        }
    }
    fun provideBreedDetailsViewModelFactory(
        context: Context
    ): ViewModelProvider.Factory {

        return object : ViewModelProvider.Factory {

            override fun <T : ViewModel> create(
                modelClass: Class<T>
            ): T {
                if (modelClass.isAssignableFrom(BreedDetailsViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return BreedDetailsViewModel(
                        repository = provideBreedRepository(context)
                    ) as T
                }

                throw IllegalArgumentException(
                    "Unknown ViewModel class: ${modelClass.name}"
                )
            }
        }
    }
    fun provideFavoritesViewModelFactory(
        context: Context
    ): ViewModelProvider.Factory {

        return object : ViewModelProvider.Factory {

            override fun <T : ViewModel> create(
                modelClass: Class<T>
            ): T {
                if (modelClass.isAssignableFrom(FavoritesViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return FavoritesViewModel(
                        repository = provideBreedRepository(context)
                    ) as T
                }

                throw IllegalArgumentException(
                    "Unknown ViewModel class: ${modelClass.name}"
                )
            }
        }
    }
}