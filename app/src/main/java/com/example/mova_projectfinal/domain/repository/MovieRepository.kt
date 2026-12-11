package com.example.mova_projectfinal.domain.repository

import com.example.mova_projectfinal.core.util.Resource
import com.example.mova_projectfinal.domain.model.Genre
import com.example.mova_projectfinal.domain.model.Movie
import com.example.mova_projectfinal.domain.model.MovieDetails

interface MovieRepository {
    suspend fun getTrendingMovies(): Resource<List<Movie>>
    suspend fun getNewReleases(): Resource<List<Movie>>
    suspend fun searchMovies(query: String): Resource<List<Movie>>
    suspend fun discoverMovies(genreId: Int?): Resource<List<Movie>>
    suspend fun getGenres(): Resource<List<Genre>>
    suspend fun getMovieDetails(movieId: Int): Resource<MovieDetails>
}