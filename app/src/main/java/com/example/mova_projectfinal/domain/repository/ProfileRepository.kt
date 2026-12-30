package com.example.mova_projectfinal.domain.repository

import com.example.mova_projectfinal.core.util.Resource
import com.example.mova_projectfinal.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    suspend fun saveProfile(profile: UserProfile): Resource<Unit>
    suspend fun getProfile(): Resource<UserProfile?>
    fun observeProfile(): Flow<Resource<UserProfile?>>
}