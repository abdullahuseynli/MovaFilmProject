package com.example.mova_projectfinal.domain.usecase

import com.example.mova_projectfinal.domain.repository.MovieRepository
import javax.inject.Inject

class DiscoverMoviesUseCase @Inject constructor(private val repository: MovieRepository) {
    suspend operator fun invoke(genreId: Int?) = repository.discoverMovies(genreId)
}