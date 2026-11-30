package com.example.dogbreedsgallery.presentation.screens.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.example.dogbreedsgallery.domain.model.Breed

@Composable
fun DetailsScreen(
    breed: Breed,
    imageUrls: List<String>,
    onBackClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    val photos = (imageUrls.ifEmpty { listOf(breed.imageUrl) })
        .filter { it.isNotBlank() }

    val pagerState = rememberPagerState(
        pageCount = { photos.size }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(onClick = onBackClick) {
                Text("Назад")
            }

            Button(onClick = onFavoriteClick) {
                Text(
                    if (breed.isFavorite) {
                        "★ В избранном"
                    } else {
                        "☆ В избранное"
                    }
                )
            }
        }

        Text(
            text = breed.name,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
        )

        if (photos.isNotEmpty()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
            ) { page ->
                SubcomposeAsyncImage(
                    model = photos[page],
                    contentDescription = "Фото породы ${breed.name}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    loading = {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    },
                    error = {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Фото недоступно")
                        }
                    }
                )
            }

            if (photos.size > 1) {
                Text(
                    text = "Фото ${pagerState.currentPage + 1} из ${photos.size}",
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 8.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Фотографии отсутствуют")
            }
        }

        Text(
            text = "Характеристики",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = 24.dp, bottom = 12.dp)
        )

        DetailItem(
            title = "Происхождение",
            value = breed.origin ?: "Не указано"
        )

        DetailItem(
            title = "Продолжительность жизни",
            value = breed.lifeSpan
        )

        DetailItem(
            title = "Темперамент",
            value = breed.temperament
        )

        DetailItem(
            title = "Описание",
            value = breed.description ?: "Описание отсутствует"
        )
    }
}

@Composable
private fun DetailItem(
    title: String,
    value: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}