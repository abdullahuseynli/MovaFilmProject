package com.example.mova_projectfinal.domain.model

enum class VideoQuality(val label: String) {
    AUTO("Auto"),
    LOW("Low (480p)"),
    MEDIUM("Medium (720p)"),
    HIGH("High (1080p)"),
    ULTRA("Ultra (4K)")
}

enum class AudioQuality(val label: String) {
    STANDARD("Standard"),
    HIGH("High"),
    DOLBY_ATMOS("Dolby Atmos")
}

enum class SubtitleLanguage(val label: String) {
    ENGLISH("English"),
    AZERBAIJANI("Azerbaijani"),
    TURKISH("Turkish"),
    RUSSIAN("Russian"),
    SPANISH("Spanish"),
    GERMAN("German"),
    FRENCH("French")
}

data class DownloadSettings(
    val wifiOnly: Boolean = true,
    val smartDownloads: Boolean = false,
    val videoQuality: VideoQuality = VideoQuality.HIGH,
    val audioQuality: AudioQuality = AudioQuality.DOLBY_ATMOS,
    val subtitleLanguage: SubtitleLanguage = SubtitleLanguage.ENGLISH
)