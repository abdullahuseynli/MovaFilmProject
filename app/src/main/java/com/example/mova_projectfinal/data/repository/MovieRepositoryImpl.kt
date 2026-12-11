package com.example.mova_projectfinal.data.repository

import com.example.mova_projectfinal.core.util.Resource
import com.example.mova_projectfinal.core.util.safeApiCall
import com.example.mova_projectfinal.data.mapper.toDomain
import com.example.mova_projectfinal.data.remote.TmdbApi
import com.example.mova_projectfinal.domain.model.Genre
import com.example.mova_projectfinal.domain.model.Movie
import com.example.mova_projectfinal.domain.model.MovieDetails
import com.example.mova_projectfinal.domain.repository.MovieRepository
import javax.inject.Inject

class MovieRepositoryImpl @Inject constructor(
    private val api: TmdbApi
) : MovieRepository {

    override suspend fun getTrendingMovies(): Resource<List<Movie>> = safeApiCall {
        api.getTrendingMovies().results.map { it.toDomain() }
    }

    override suspend fun getNewReleases(): Resource<List<Movie>> = safeApiCall {
        api.getNowPlaying().results.map { it.toDomain() }
    }

    override suspend fun searchMovies(query: String): Resource<List<Movie>> = safeApiCall {
        api.searchMovies(query).results.map { it.toDomain() }
    }

    override suspend fun discoverMovies(genreId: Int?): Resource<List<Movie>> = safeApiCall {
        api.discoverMovies(genres = genreId?.toString()).results.map { it.toDomain() }
    }

    override suspend fun getGenres(): Resource<List<Genre>> = safeApiCall {
        api.getGenres().genres.map { it.toDomain() }
    }

    override suspend fun getMovieDetails(movieId: Int): Resource<MovieDetails> = safeApiCall {
        api.getMovieDetails(movieId).toDomain()
    }
}