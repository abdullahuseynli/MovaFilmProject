package com.example.mova_projectfinal.domain.usecase

import com.example.mova_projectfinal.domain.model.DownloadSettings
import com.example.mova_projectfinal.domain.repository.SettingsRepository
import javax.inject.Inject

class UpdateDownloadSettingsUseCase @Inject constructor(private val repository: SettingsRepository) {
    suspend operator fun invoke(transform: (DownloadSettings) -> DownloadSettings) =
        repository.updateDownloadSettings(transform)
}