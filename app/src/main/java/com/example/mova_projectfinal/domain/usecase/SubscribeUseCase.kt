package com.example.mova_projectfinal.domain.usecase

import com.example.mova_projectfinal.domain.model.PlanType
import com.example.mova_projectfinal.domain.repository.SubscriptionRepository
import javax.inject.Inject

class SubscribeUseCase @Inject constructor(private val repository: SubscriptionRepository) {
    suspend operator fun invoke(plan: PlanType) = repository.subscribe(plan)
}