package com.example.mova_projectfinal.data.mapper

import com.example.mova_projectfinal.data.remote.dto.MovieDetailsDto
import com.example.mova_projectfinal.data.remote.dto.VideoDto
import com.example.mova_projectfinal.domain.model.MovieDetails
import com.example.mova_projectfinal.domain.model.Person
import com.example.mova_projectfinal.domain.model.Trailer

private const val IMAGE_BASE = "https://image.tmdb.org/t/p/"

private fun profileUrl(path: String?): String? = path?.let { "${IMAGE_BASE}w185$it" }

private fun VideoDto.toTrailer() = Trailer(
    key = key,
    name = name,
    type = type,
    date = publishedAt.orEmpty().take(10),
    thumbnailUrl = "https://img.youtube.com/vi/$key/hqdefault.jpg",
    watchUrl = "https://www.youtube.com/watch?v=$key"
)

fun MovieDetailsDto.toDomain(): MovieDetails {
    val director = credits?.crew.orEmpty().firstOrNull { it.job == "Director" }

    val trailers = videos?.results.orEmpty()
        .filter {
            it.site == "YouTube" && it.key.isNotBlank() &&
                    (it.type == "Trailer" || it.type == "Teaser")
        }
        .sortedWith(
            compareByDescending<VideoDto> { it.type == "Trailer" }
                .thenByDescending { it.publishedAt.orEmpty() }
        )
        .take(10)
        .map { it.toTrailer() }

    return MovieDetails(
        id = id,
        title = title,
        overview = overview,
        backdropUrl = (backdropPath ?: posterPath)?.let { "${IMAGE_BASE}w780$it" },
        posterUrl = posterPath?.let { "${IMAGE_BASE}w500$it" },
        rating = voteAverage,
        voteCount = voteCount,
        year = releaseDate.orEmpty().take(4),
        runtimeMinutes = runtime?.takeIf { it > 0 },
        country = productionCountries.firstOrNull()?.name.orEmpty(),
        genres = genres.map { it.toDomain() },
        director = director?.let {
            Person(it.id, it.name, "Director", profileUrl(it.profilePath))
        },
        cast = credits?.cast.orEmpty().take(4).map {
            Person(it.id, it.name, "Cast", profileUrl(it.profilePath))
        },
        trailers = trailers,
        similar = similar?.results.orEmpty()
            .map { it.toDomain() }
            .filter { it.posterUrl != null }
    )
}