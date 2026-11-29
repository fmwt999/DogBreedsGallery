package com.example.dogbreedsgallery.data.repository

import com.example.dogbreedsgallery.data.local.entity.BreedEntity
import com.example.dogbreedsgallery.data.remote.dto.BreedDto
import com.example.dogbreedsgallery.domain.model.Breed

fun BreedDto.toEntity(isFavorite: Boolean = false): BreedEntity {
    return BreedEntity(
        id = id,
        name = name,
        temperament = temperament ?: "Не указан",
        origin = origin,
        lifeSpan = lifeSpan ?: "Не указана",
        description = description,
        imageUrl = image?.url ?: "",
        isFavorite = isFavorite
    )
}

fun BreedEntity.toDomain(): Breed {
    return Breed(
        id = id,
        name = name,
        temperament = temperament,
        origin = origin,
        lifeSpan = lifeSpan,
        description = description,
        imageUrl = imageUrl,
        isFavorite = isFavorite
    )
}
