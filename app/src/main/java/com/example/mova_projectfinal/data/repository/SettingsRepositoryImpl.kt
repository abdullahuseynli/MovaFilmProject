package com.example.mova_projectfinal.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.mova_projectfinal.domain.model.AudioQuality
import com.example.mova_projectfinal.domain.model.DownloadSettings
import com.example.mova_projectfinal.domain.model.SubtitleLanguage
import com.example.mova_projectfinal.domain.model.VideoQuality
import com.example.mova_projectfinal.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {

    private val wifiOnlyKey = booleanPreferencesKey("download_wifi_only")
    private val smartDownloadsKey = booleanPreferencesKey("download_smart")
    private val videoQualityKey = stringPreferencesKey("download_video_quality")
    private val audioQualityKey = stringPreferencesKey("download_audio_quality")
    private val subtitleKey = stringPreferencesKey("download_subtitle_language")

    override fun observeDownloadSettings(): Flow<DownloadSettings> =
        dataStore.data
            .catch { error ->
                if (error is IOException) emit(emptyPreferences()) else throw error
            }
            .map { it.toSettings() }

    override suspend fun updateDownloadSettings(
        transform: (DownloadSettings) -> DownloadSettings
    ) {
        dataStore.edit { prefs ->
            val updated = transform(prefs.toSettings())
            prefs[wifiOnlyKey] = updated.wifiOnly
            prefs[smartDownloadsKey] = updated.smartDownloads
            prefs[videoQualityKey] = updated.videoQuality.name
            prefs[audioQualityKey] = updated.audioQuality.name
            prefs[subtitleKey] = updated.subtitleLanguage.name
        }
    }

    private fun Preferences.toSettings(): DownloadSettings {
        val defaults = DownloadSettings()
        return DownloadSettings(
            wifiOnly = this[wifiOnlyKey] ?: defaults.wifiOnly,
            smartDownloads = this[smartDownloadsKey] ?: defaults.smartDownloads,
            videoQuality = VideoQuality.entries
                .firstOrNull { it.name == this[videoQualityKey] } ?: defaults.videoQuality,
            audioQuality = AudioQuality.entries
                .firstOrNull { it.name == this[audioQualityKey] } ?: defaults.audioQuality,
            subtitleLanguage = SubtitleLanguage.entries
                .firstOrNull { it.name == this[subtitleKey] } ?: defaults.subtitleLanguage
        )
    }
}