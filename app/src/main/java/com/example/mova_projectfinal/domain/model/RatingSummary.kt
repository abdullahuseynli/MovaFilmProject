package com.example.mova_projectfinal.domain.model

data class RatingSummary(
    val average: Double,
    val totalCount: Int,
    val distribution: Map<Int, Int>,
    val myRating: Int?
) {
    val scoreOutOfTen: Double
        get() = average * 2

    companion object {
        val EMPTY = RatingSummary(
            average = 0.0,
            totalCount = 0,
            distribution = (1..5).associateWith { 0 },
            myRating = null
        )
    }
}