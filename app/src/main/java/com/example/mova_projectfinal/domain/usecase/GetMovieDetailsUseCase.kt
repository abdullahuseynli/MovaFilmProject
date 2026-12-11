package com.example.mova_projectfinal.domain.usecase

import com.example.mova_projectfinal.domain.repository.MovieRepository
import javax.inject.Inject

class GetMovieDetailsUseCase @Inject constructor(private val repository: MovieRepository) {
    suspend operator fun invoke(movieId: Int) = repository.getMovieDetails(movieId)
}