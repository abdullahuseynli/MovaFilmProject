package com.example.mova_projectfinal.data.mapper

import com.example.mova_projectfinal.data.remote.dto.GenreDto
import com.example.mova_projectfinal.data.remote.dto.MovieDto
import com.example.mova_projectfinal.domain.model.Genre
import com.example.mova_projectfinal.domain.model.Movie

private const val IMAGE_BASE_URL = "https://image.tmdb.org/t/p/"

fun MovieDto.toDomain() = Movie(
    id = id,
    title = title,
    overview = overview,
    posterUrl = posterPath?.let { "${IMAGE_BASE_URL}w500$it" },
    bannerUrl = posterPath?.let { "${IMAGE_BASE_URL}w780$it" },
    backdropUrl = backdropPath?.let { "${IMAGE_BASE_URL}w500$it" },
    rating = voteAverage,
    releaseDate = releaseDate.orEmpty(),
    genreIds = genreIds
)

fun GenreDto.toDomain() = Genre(id = id, name = name)