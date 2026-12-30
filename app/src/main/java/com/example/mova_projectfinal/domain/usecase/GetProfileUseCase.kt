package com.example.mova_projectfinal.domain.usecase

import com.example.mova_projectfinal.domain.repository.ProfileRepository
import javax.inject.Inject

class GetProfileUseCase @Inject constructor(private val repository: ProfileRepository) {
    suspend operator fun invoke() = repository.getProfile()
}