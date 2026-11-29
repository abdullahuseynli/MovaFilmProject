package com.example.mova_projectfinal.domain.usecase

import com.example.mova_projectfinal.domain.repository.MovieRepository
import javax.inject.Inject

class SearchMoviesUseCase @Inject constructor(private val repository: MovieRepository) {
    suspend operator fun invoke(query: String) = repository.searchMovies(query.trim())
}