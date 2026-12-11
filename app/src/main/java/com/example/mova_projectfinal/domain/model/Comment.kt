package com.example.mova_projectfinal.domain.model

data class Comment(
    val id: String,
    val userId: String,
    val userName: String,
    val text: String,
    val createdAtMillis: Long,
    val likeCount: Int,
    val isLikedByMe: Boolean
)