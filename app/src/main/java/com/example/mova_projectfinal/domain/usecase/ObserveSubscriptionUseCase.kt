package com.example.mova_projectfinal.domain.usecase

import com.example.mova_projectfinal.domain.model.Subscription
import com.example.mova_projectfinal.domain.repository.SubscriptionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveSubscriptionUseCase @Inject constructor(private val repository: SubscriptionRepository) {
    operator fun invoke(): Flow<Subscription?> = repository.observeSubscription()
}