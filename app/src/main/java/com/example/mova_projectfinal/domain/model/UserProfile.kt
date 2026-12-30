package com.example.mova_projectfinal.domain.model

data class UserProfile(
    val fullName: String,
    val nickname: String,
    val email: String,
    val phone: String,
    val gender: String,
    val country: String = ""
)