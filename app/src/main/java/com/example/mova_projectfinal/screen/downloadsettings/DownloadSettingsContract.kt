package com.example.mova_projectfinal.screen.downloadsettings

import com.example.mova_projectfinal.domain.model.AudioQuality
import com.example.mova_projectfinal.domain.model.DownloadSettings
import com.example.mova_projectfinal.domain.model.StorageInfo
import com.example.mova_projectfinal.domain.model.SubtitleLanguage
import com.example.mova_projectfinal.domain.model.VideoQuality

class DownloadSettingsContract {

    enum class Picker {
        VIDEO_QUALITY,
        AUDIO_QUALITY,
        SUBTITLE_LANGUAGE
    }

    data class State(
        val settings: DownloadSettings = DownloadSettings(),
        val storage: StorageInfo? = null,
        val cacheSizeBytes: Long = 0,
        val picker: Picker? = null,
        val showClearCacheDialog: Boolean = false
    )

    sealed interface Intent {
        data class WifiOnlyChanged(val value: Boolean) : Intent
        data class SmartDownloadsChanged(val value: Boolean) : Intent
        data class PickerOpened(val picker: Picker) : Intent
        data object PickerDismissed : Intent
        data class VideoQualitySelected(val value: VideoQuality) : Intent
        data class AudioQualitySelected(val value: AudioQuality) : Intent
        data class SubtitleSelected(val value: SubtitleLanguage) : Intent
        data object DeleteDownloadsClicked : Intent
        data object ClearCacheClicked : Intent
        data object ClearCacheConfirmed : Intent
        data object ClearCacheDismissed : Intent
        data object BackClicked : Intent
    }

    sealed interface Effect {
        data object NavigateBack : Effect
        data class ShowMessage(val message: String) : Effect
    }
}