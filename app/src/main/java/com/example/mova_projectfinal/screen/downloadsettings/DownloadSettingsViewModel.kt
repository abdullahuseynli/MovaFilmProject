package com.example.mova_projectfinal.screen.downloadsettings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mova_projectfinal.domain.model.DownloadSettings
import com.example.mova_projectfinal.domain.usecase.ClearCacheUseCase
import com.example.mova_projectfinal.domain.usecase.GetCacheSizeUseCase
import com.example.mova_projectfinal.domain.usecase.GetStorageInfoUseCase
import com.example.mova_projectfinal.domain.usecase.ObserveDownloadSettingsUseCase
import com.example.mova_projectfinal.domain.usecase.UpdateDownloadSettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DownloadSettingsViewModel @Inject constructor(
    private val observeSettings: ObserveDownloadSettingsUseCase,
    private val updateSettings: UpdateDownloadSettingsUseCase,
    private val getStorageInfo: GetStorageInfoUseCase,
    private val getCacheSize: GetCacheSizeUseCase,
    private val clearCache: ClearCacheUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(DownloadSettingsContract.State())
    val state = _state.asStateFlow()

    private val _effect = Channel<DownloadSettingsContract.Effect>()
    val effect = _effect.receiveAsFlow()

    init {
        observe()
        refreshStorage()
    }

    fun onIntent(intent: DownloadSettingsContract.Intent) {
        when (intent) {
            is DownloadSettingsContract.Intent.WifiOnlyChanged ->
                update { it.copy(wifiOnly = intent.value) }

            is DownloadSettingsContract.Intent.SmartDownloadsChanged ->
                update { it.copy(smartDownloads = intent.value) }

            is DownloadSettingsContract.Intent.PickerOpened ->
                _state.update { it.copy(picker = intent.picker) }

            DownloadSettingsContract.Intent.PickerDismissed ->
                _state.update { it.copy(picker = null) }

            is DownloadSettingsContract.Intent.VideoQualitySelected -> {
                update { it.copy(videoQuality = intent.value) }
                _state.update { it.copy(picker = null) }
            }

            is DownloadSettingsContract.Intent.AudioQualitySelected -> {
                update { it.copy(audioQuality = intent.value) }
                _state.update { it.copy(picker = null) }
            }

            is DownloadSettingsContract.Intent.SubtitleSelected -> {
                update { it.copy(subtitleLanguage = intent.value) }
                _state.update { it.copy(picker = null) }
            }

            DownloadSettingsContract.Intent.DeleteDownloadsClicked ->
                sendEffect(DownloadSettingsContract.Effect.ShowMessage("No downloads to delete"))

            DownloadSettingsContract.Intent.ClearCacheClicked -> {
                if (_state.value.cacheSizeBytes <= 0) {
                    sendEffect(DownloadSettingsContract.Effect.ShowMessage("Cache is already empty"))
                } else {
                    _state.update { it.copy(showClearCacheDialog = true) }
                }
            }

            DownloadSettingsContract.Intent.ClearCacheDismissed ->
                _state.update { it.copy(showClearCacheDialog = false) }

            DownloadSettingsContract.Intent.ClearCacheConfirmed -> clear()

            DownloadSettingsContract.Intent.BackClicked ->
                sendEffect(DownloadSettingsContract.Effect.NavigateBack)
        }
    }
    private fun update(transform: (DownloadSettings) -> DownloadSettings) {
        viewModelScope.launch { updateSettings(transform) }
    }

    private fun observe() {
        viewModelScope.launch {
            observeSettings().collect { settings ->
                _state.update { it.copy(settings = settings) }
            }
        }
    }

    private fun refreshStorage() {
        viewModelScope.launch {
            val storage = getStorageInfo()
            val cacheSize = getCacheSize()
            _state.update { it.copy(storage = storage, cacheSizeBytes = cacheSize) }
        }
    }

    private fun clear() {
        viewModelScope.launch {
            _state.update { it.copy(showClearCacheDialog = false) }
            clearCache()
            refreshStorage()
            sendEffect(DownloadSettingsContract.Effect.ShowMessage("Cache cleared"))
        }
    }

    private fun sendEffect(effect: DownloadSettingsContract.Effect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}