package com.example.mova_projectfinal.domain.usecase

import com.example.mova_projectfinal.domain.model.PremiumPlan
import com.example.mova_projectfinal.domain.repository.SubscriptionRepository
import javax.inject.Inject

class GetPlansUseCase @Inject constructor(private val repository: SubscriptionRepository) {
    operator fun invoke(): List<PremiumPlan> = repository.getPlans()
}