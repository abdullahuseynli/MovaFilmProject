package com.example.mova_projectfinal.domain.usecase

import com.example.mova_projectfinal.domain.repository.SubscriptionRepository
import javax.inject.Inject

class CancelSubscriptionUseCase @Inject constructor(private val repository: SubscriptionRepository) {
    suspend operator fun invoke() = repository.cancel()
}