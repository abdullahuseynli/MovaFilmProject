package com.example.mova_projectfinal.domain.repository

import com.example.mova_projectfinal.core.util.Resource
import com.example.mova_projectfinal.domain.model.PlanType
import com.example.mova_projectfinal.domain.model.PremiumPlan
import com.example.mova_projectfinal.domain.model.Subscription
import kotlinx.coroutines.flow.Flow

interface SubscriptionRepository {
    fun getPlans(): List<PremiumPlan>
    fun observeSubscription(): Flow<Subscription?>
    suspend fun subscribe(plan: PlanType): Resource<Unit>
    suspend fun cancel()
}