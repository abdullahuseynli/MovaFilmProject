package com.example.mova_projectfinal.screen.rating

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.mova_projectfinal.core.util.Resource
import com.example.mova_projectfinal.domain.usecase.ObserveRatingsUseCase
import com.example.mova_projectfinal.domain.usecase.SubmitRatingUseCase
import com.example.mova_projectfinal.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RatingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeRatings: ObserveRatingsUseCase,
    private val submitRating: SubmitRatingUseCase
) : ViewModel() {

    private val movieId = savedStateHandle.toRoute<Screen.MovieDetails>().movieId

    private val _state = MutableStateFlow(RatingContract.State())
    val state = _state.asStateFlow()

    private val _effect = Channel<RatingContract.Effect>()
    val effect = _effect.receiveAsFlow()

    private var observeJob: Job? = null

    init {
        observe()
    }

    fun onIntent(intent: RatingContract.Intent) {
        when (intent) {
            RatingContract.Intent.OpenSheet -> {
                if (_state.value.error != null) observe()
                _state.update {
                    it.copy(
                        isSheetVisible = true,
                        selectedStars = it.summary.myRating ?: 0
                    )
                }
            }

            RatingContract.Intent.Dismissed ->
                _state.update { it.copy(isSheetVisible = false) }

            is RatingContract.Intent.StarSelected ->
                _state.update { it.copy(selectedStars = intent.stars) }

            RatingContract.Intent.SubmitClicked -> submit()
        }
    }

    private fun observe() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            observeRatings(movieId).collect { result ->
                when (result) {
                    is Resource.Success -> _state.update {
                        it.copy(isLoading = false, error = null, summary = result.data)
                    }
                    is Resource.Error -> _state.update {
                        it.copy(isLoading = false, error = result.message)
                    }
                }
            }
        }
    }

    private fun submit() {
        val current = _state.value
        if (!current.canSubmit) return

        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true) }

            when (val result = submitRating(movieId, current.selectedStars)) {
                is Resource.Success -> {
                    _state.update { it.copy(isSubmitting = false, isSheetVisible = false) }
                    _effect.send(RatingContract.Effect.ShowMessage("Thanks for rating!"))
                }
                is Resource.Error -> {
                    _state.update { it.copy(isSubmitting = false) }
                    _effect.send(RatingContract.Effect.ShowMessage(result.message))
                }
            }
        }
    }
}