package com.example.mova_projectfinal.domain.repository

import com.example.mova_projectfinal.core.util.Resource
import com.example.mova_projectfinal.domain.model.RatingSummary
import kotlinx.coroutines.flow.Flow

interface RatingRepository {
    fun observeRatings(movieId: Int): Flow<Resource<RatingSummary>>
    suspend fun submitRating(movieId: Int, stars: Int): Resource<Unit>
}