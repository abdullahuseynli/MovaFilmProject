package com.example.mova_projectfinal.domain.usecase

import com.example.mova_projectfinal.core.util.Resource
import com.example.mova_projectfinal.domain.model.UserProfile
import com.example.mova_projectfinal.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveProfileUseCase @Inject constructor(private val repository: ProfileRepository) {
    operator fun invoke(): Flow<Resource<UserProfile?>> = repository.observeProfile()
}