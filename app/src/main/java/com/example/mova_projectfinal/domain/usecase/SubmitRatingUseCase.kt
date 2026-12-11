package com.example.mova_projectfinal.domain.usecase

import com.example.mova_projectfinal.core.util.Resource
import com.example.mova_projectfinal.domain.repository.RatingRepository
import javax.inject.Inject

class SubmitRatingUseCase @Inject constructor(private val repository: RatingRepository) {
    suspend operator fun invoke(movieId: Int, stars: Int): Resource<Unit> {
        if (stars !in 1..5) return Resource.Error("Please select a rating")
        return repository.submitRating(movieId, stars)
    }
}