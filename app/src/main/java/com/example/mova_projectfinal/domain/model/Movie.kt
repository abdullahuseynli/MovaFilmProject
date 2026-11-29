package com.example.mova_projectfinal.domain.model


data class Movie(
    val id: Int,
    val title: String,
    val overview: String,
    val posterUrl: String?,
    val bannerUrl: String?,
    val rating: Double,
    val releaseDate: String,
    val genreIds: List<Int>,
    val backdropUrl: String?
)