package com.example.mova_projectfinal.data.mapper

import com.example.mova_projectfinal.data.local.MovieEntity
import com.example.mova_projectfinal.domain.model.Movie

fun Movie.toEntity(userId: String) = MovieEntity(
    userId = userId,
    id = id,
    title = title,
    posterUrl = posterUrl,
    rating = rating,
    genreIds = genreIds.joinToString(","),
    addedAt = System.currentTimeMillis()
)
fun MovieEntity.toDomain() = Movie(
    id = id,
    title = title,
    overview = "",
    posterUrl = posterUrl,
    bannerUrl = null,
    backdropUrl = null,
    rating = rating,
    releaseDate = "",
    genreIds = genreIds.split(",").mapNotNull { it.trim().toIntOrNull() }
)