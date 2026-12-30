package com.example.mova_projectfinal.domain.model

enum class PlanType(val label: String) {
    MONTHLY("Monthly"),
    YEARLY("Yearly")
}

data class PremiumPlan(
    val type: PlanType,
    val priceCents: Int,
    val periodLabel: String,
    val features: List<String>
)

data class Subscription(
    val planType: PlanType,
    val startedAtMillis: Long
)