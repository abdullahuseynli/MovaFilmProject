package com.example.mova_projectfinal.screen.top10

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mova_projectfinal.core.util.Resource
import com.example.mova_projectfinal.domain.usecase.DiscoverMoviesUseCase
import com.example.mova_projectfinal.domain.usecase.GetGenresUseCase
import com.example.mova_projectfinal.domain.usecase.GetTrendingMoviesUseCase
import com.example.mova_projectfinal.domain.usecase.ObserveSavedMovieIdsUseCase
import com.example.mova_projectfinal.domain.usecase.ToggleMyListUseCase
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
class Top10ViewModel @Inject constructor(
    private val getTrendingMovies: GetTrendingMoviesUseCase,
    private val discoverMovies: DiscoverMoviesUseCase,
    private val getGenres: GetGenresUseCase,
    private val observeSavedIds: ObserveSavedMovieIdsUseCase,
    private val toggleMyList: ToggleMyListUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(Top10Contract.State())
    val state = _state.asStateFlow()

    private val _effect = Channel<Top10Contract.Effect>()
    val effect = _effect.receiveAsFlow()

    private var loadJob: Job? = null

    init {
        loadGenres()
        loadMovies()
        observeSaved()
    }

    fun onIntent(intent: Top10Contract.Intent) {
        when (intent) {
            is Top10Contract.Intent.GenreSelected -> {
                _state.update { it.copy(selectedGenreId = intent.genreId, movies = emptyList()) }
                loadMovies()
            }

            Top10Contract.Intent.Retry -> {
                if (_state.value.genres.isEmpty()) loadGenres()
                loadMovies()
            }

            Top10Contract.Intent.BackClicked ->
                sendEffect(Top10Contract.Effect.NavigateBack)

            is Top10Contract.Intent.MovieClicked ->
                sendEffect(Top10Contract.Effect.NavigateToDetails(intent.movieId))

            is Top10Contract.Intent.BookmarkClicked -> viewModelScope.launch {
                val added = toggleMyList(intent.movie)
                sendEffect(
                    Top10Contract.Effect.ShowMessage(
                        if (added) "Added to My List" else "Removed from My List"
                    )
                )
            }
        }
    }

    private fun observeSaved() {
        viewModelScope.launch {
            observeSavedIds().collect { ids ->
                _state.update { it.copy(savedIds = ids) }
            }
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

    private fun loadMovies() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            val genreId = _state.value.selectedGenreId
            val result = if (genreId == null) getTrendingMovies() else discoverMovies(genreId)

            when (result) {
                is Resource.Success -> {
                    val top10 = result.data
                        .filter { it.posterUrl != null }
                        .take(10)
                    _state.update { it.copy(isLoading = false, movies = top10) }
                }
                is Resource.Error -> {
                    _state.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }

    private fun sendEffect(effect: Top10Contract.Effect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}