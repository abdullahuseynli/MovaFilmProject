package com.example.mova_projectfinal.screen.newreleases

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mova_projectfinal.core.util.Resource
import com.example.mova_projectfinal.domain.usecase.GetGenresUseCase
import com.example.mova_projectfinal.domain.usecase.GetNewReleasesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewReleasesViewModel @Inject constructor(
    private val getNewReleases: GetNewReleasesUseCase,
    private val getGenres: GetGenresUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(NewReleasesContract.State())
    val state = _state.asStateFlow()

    private val _effect = Channel<NewReleasesContract.Effect>()
    val effect = _effect.receiveAsFlow()

    init {
        load()
    }

    fun onIntent(intent: NewReleasesContract.Intent) {
        when (intent) {
            is NewReleasesContract.Intent.FilterSelected ->
                _state.update { it.copy(filter = intent.filter) }

            NewReleasesContract.Intent.Retry -> load()

            NewReleasesContract.Intent.BackClicked ->
                sendEffect(NewReleasesContract.Effect.NavigateBack)

            is NewReleasesContract.Intent.MovieClicked ->
                sendEffect(NewReleasesContract.Effect.NavigateToDetails(intent.movieId))
        }
    }

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            val moviesDeferred = async { getNewReleases() }
            val genresDeferred = async { getGenres() }

            val moviesResult = moviesDeferred.await()
            val genresResult = genresDeferred.await()

            when (moviesResult) {
                is Resource.Success -> {

                    val genreNames = (genresResult as? Resource.Success)
                        ?.data
                        ?.associate { it.id to it.name }
                        .orEmpty()

                    val movies = moviesResult.data
                        .filter { it.backdropUrl != null || it.posterUrl != null }
                        .sortedByDescending { it.releaseDate }

                    _state.update {
                        it.copy(isLoading = false, movies = movies, genreNames = genreNames)
                    }
                }
                is Resource.Error -> {
                    _state.update { it.copy(isLoading = false, error = moviesResult.message) }
                }
            }
        }
    }

    private fun sendEffect(effect: NewReleasesContract.Effect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}