package com.example.mova_projectfinal.domain.repository

import com.example.mova_projectfinal.domain.model.DownloadSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeDownloadSettings(): Flow<DownloadSettings>
    suspend fun updateDownloadSettings(transform: (DownloadSettings) -> DownloadSettings)
}