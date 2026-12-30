package com.example.mova_projectfinal.domain.usecase

import com.example.mova_projectfinal.domain.repository.StorageRepository
import javax.inject.Inject

class ClearCacheUseCase @Inject constructor(private val repository: StorageRepository) {
    suspend operator fun invoke() = repository.clearCache()
}