package com.example.mova_projectfinal.data.local

import androidx.room.Entity
@Entity(tableName = "my_list", primaryKeys = ["userId", "id"])
data class MovieEntity(
    val userId: String,
    val id: Int,
    val title: String,
    val posterUrl: String?,
    val rating: Double,
    val genreIds: String,
    val addedAt: Long
)