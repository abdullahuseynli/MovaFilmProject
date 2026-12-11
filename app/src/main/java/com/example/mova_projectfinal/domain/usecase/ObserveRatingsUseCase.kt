package com.example.mova_projectfinal.domain.usecase

import com.example.mova_projectfinal.core.util.Resource
import com.example.mova_projectfinal.domain.model.RatingSummary
import com.example.mova_projectfinal.domain.repository.RatingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveRatingsUseCase @Inject constructor(private val repository: RatingRepository) {
    operator fun invoke(movieId: Int): Flow<Resource<RatingSummary>> =
        repository.observeRatings(movieId)
}