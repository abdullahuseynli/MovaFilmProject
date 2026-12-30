package com.example.mova_projectfinal.domain.usecase

import com.example.mova_projectfinal.domain.repository.AuthRepository
import javax.inject.Inject

class LogoutUseCase @Inject constructor(private val repository: AuthRepository) {
    operator fun invoke() = repository.logout()
}