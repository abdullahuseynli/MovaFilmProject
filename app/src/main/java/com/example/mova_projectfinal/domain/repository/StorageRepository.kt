package com.example.mova_projectfinal.domain.repository

import com.example.mova_projectfinal.domain.model.StorageInfo

interface StorageRepository {
    suspend fun getStorageInfo(): StorageInfo
    suspend fun getCacheSizeBytes(): Long
    suspend fun clearCache()
}