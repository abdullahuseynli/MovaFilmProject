package com.example.mova_projectfinal.domain.usecase

import com.example.mova_projectfinal.domain.model.DownloadSettings
import com.example.mova_projectfinal.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveDownloadSettingsUseCase @Inject constructor(private val repository: SettingsRepository) {
    operator fun invoke(): Flow<DownloadSettings> = repository.observeDownloadSettings()
}