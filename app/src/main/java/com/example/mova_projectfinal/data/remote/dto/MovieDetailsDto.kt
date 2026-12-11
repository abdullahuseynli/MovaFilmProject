package com.example.mova_projectfinal.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MovieDetailsDto(
    val id: Int,
    val title: String = "",
    val overview: String = "",
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    @SerialName("vote_average") val voteAverage: Double = 0.0,
    @SerialName("vote_count") val voteCount: Int = 0,
    @SerialName("release_date") val releaseDate: String? = null,
    val runtime: Int? = null,
    val genres: List<GenreDto> = emptyList(),
    @SerialName("production_countries") val productionCountries: List<CountryDto> = emptyList(),
    val credits: CreditsDto? = null,
    val videos: VideosDto? = null,
    val similar: MovieListResponseDto? = null
)

@Serializable
data class CountryDto(
    val name: String = ""
)

@Serializable
data class CreditsDto(
    val cast: List<CastDto> = emptyList(),
    val crew: List<CrewDto> = emptyList()
)

@Serializable
data class CastDto(
    val id: Int,
    val name: String = "",
    @SerialName("profile_path") val profilePath: String? = null
)

@Serializable
data class CrewDto(
    val id: Int,
    val name: String = "",
    val job: String = "",
    @SerialName("profile_path") val profilePath: String? = null
)

@Serializable
data class VideosDto(
    val results: List<VideoDto> = emptyList()
)

@Serializable
data class VideoDto(
    val key: String = "",
    val name: String = "",
    val site: String = "",
    val type: String = "",
    @SerialName("published_at") val publishedAt: String? = null
)