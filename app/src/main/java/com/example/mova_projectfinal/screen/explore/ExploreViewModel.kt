package com.example.mova_projectfinal.screen.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mova_projectfinal.core.util.Resource
import com.example.mova_projectfinal.domain.usecase.DiscoverMoviesUseCase
import com.example.mova_projectfinal.domain.usecase.GetGenresUseCase
import com.example.mova_projectfinal.domain.usecase.SearchMoviesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExploreViewModel @Inject constructor(
    private val getGenres: GetGenresUseCase,
    private val discoverMovies: DiscoverMoviesUseCase,
    private val searchMovies: SearchMoviesUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ExploreContract.State())
    val state = _state.asStateFlow()

    private val _effect = Channel<ExploreContract.Effect>()
    val effect = _effect.receiveAsFlow()

    private var loadJob: Job? = null

    init {
        loadGenres()
        loadMovies()
    }

    fun onIntent(intent: ExploreContract.Intent) {
        when (intent) {
            is ExploreContract.Intent.QueryChanged -> {
                _state.update { it.copy(query = intent.value) }
                loadMovies(debounce = true)
            }

            is ExploreContract.Intent.GenreSelected -> {
                _state.update { it.copy(selectedGenreId = intent.genreId) }
                loadMovies()
            }

            ExploreContract.Intent.Retry -> {
                if (_state.value.genres.isEmpty()) loadGenres()
                loadMovies()
            }

            is ExploreContract.Intent.MovieClicked ->
                sendEffect(ExploreContract.Effect.NavigateToDetails(intent.movieId))

            ExploreContract.Intent.FilterClicked,
            ExploreContract.Intent.NotificationsClicked ->
                sendEffect(ExploreContract.Effect.ShowMessage("Coming soon"))
        }
    }

    private fun loadGenres() {
        viewModelScope.launch {
            val result = getGenres()
            if (result is Resource.Success) {
                _state.update { it.copy(genres = result.data) }
            }
        }
    }

    private fun loadMovies(debounce: Boolean = false) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (debounce) delay(500)

            _state.update { it.copy(isLoading = true, error = null) }

            val current = _state.value
            val result = if (current.query.isBlank()) {
                discoverMovies(current.selectedGenreId)
            } else {
                searchMovies(current.query)
            }

            when (result) {
                is Resource.Success -> {
                    val genreId = current.selectedGenreId
                    val movies = result.data
                        .filter { it.posterUrl != null }
                        .filter { genreId == null || genreId in it.genreIds }

                    _state.update { it.copy(isLoading = false, movies = movies) }
                }
                is Resource.Error -> {
                    _state.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }

    private fun sendEffect(effect: ExploreContract.Effect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}