package com.example.mova_projectfinal.domain.model

data class MovieDetails(
    val id: Int,
    val title: String,
    val overview: String,
    val backdropUrl: String?,
    val posterUrl: String?,
    val rating: Double,
    val voteCount: Int,
    val year: String,
    val runtimeMinutes: Int?,
    val country: String,
    val genres: List<Genre>,
    val director: Person?,
    val cast: List<Person>,
    val trailers: List<Trailer>,
    val similar: List<Movie>
)

data class Person(
    val id: Int,
    val name: String,
    val role: String,
    val photoUrl: String?
)

data class Trailer(
    val key: String,
    val name: String,
    val type: String,
    val date: String,
    val thumbnailUrl: String,
    val watchUrl: String
)