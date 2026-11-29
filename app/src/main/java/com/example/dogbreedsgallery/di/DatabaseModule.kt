package com.example.dogbreedsgallery.di

import android.content.Context
import androidx.room.Room
import com.example.dogbreedsgallery.data.local.database.BreedDatabase

object DatabaseModule {

    @Volatile
    private var INSTANCE: BreedDatabase? = null

    fun getDatabase(context: Context): BreedDatabase {
        return INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                BreedDatabase::class.java,
                "dog_breeds_database"
            ).build().also { database ->
                INSTANCE = database
            }
        }
    }
}
