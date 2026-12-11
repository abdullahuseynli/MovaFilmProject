package com.example.mova_projectfinal.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mova_projectfinal.core.util.Resource
import com.example.mova_projectfinal.domain.usecase.GetGenresUseCase
import com.example.mova_projectfinal.domain.usecase.GetNewReleasesUseCase
import com.example.mova_projectfinal.domain.usecase.GetTrendingMoviesUseCase
import com.example.mova_projectfinal.domain.usecase.ObserveSavedMovieIdsUseCase
import com.example.mova_projectfinal.domain.usecase.ToggleMyListUseCase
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
class HomeViewModel @Inject constructor(
    private val getTrendingMovies: GetTrendingMoviesUseCase,
    private val getNewReleases: GetNewReleasesUseCase,
    private val getGenres: GetGenresUseCase,
    private val observeSavedIds: ObserveSavedMovieIdsUseCase,
    private val toggleMyList: ToggleMyListUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(HomeContract.State())
    val state = _state.asStateFlow()

    private val _effect = Channel<HomeContract.Effect>()
    val effect = _effect.receiveAsFlow()

    init {
        load()
        observeSaved()
    }

    fun onIntent(intent: HomeContract.Intent) {
        when (intent) {
            HomeContract.Intent.Retry -> load()

            is HomeContract.Intent.MovieClicked ->
                sendEffect(HomeContract.Effect.NavigateToDetails(intent.movieId))

            HomeContract.Intent.SeeAllTopClicked ->
                sendEffect(HomeContract.Effect.NavigateToTop10)

            HomeContract.Intent.SeeAllNewClicked ->
                sendEffect(HomeContract.Effect.NavigateToNewReleases)

            HomeContract.Intent.MyListClicked -> toggleBanner()

            HomeContract.Intent.PlayClicked,
            HomeContract.Intent.SearchClicked,
            HomeContract.Intent.NotificationsClicked ->
                sendEffect(HomeContract.Effect.ShowMessage("Coming soon"))
        }
    }

    private fun observeSaved() {
        viewModelScope.launch {
            observeSavedIds().collect { ids ->
                _state.update { it.copy(savedIds = ids) }
            }
        }
    }

    private fun toggleBanner() {
        val banner = _state.value.banner ?: return
        viewModelScope.launch {
            val added = toggleMyList(banner)
            sendEffect(
                HomeContract.Effect.ShowMessage(
                    if (added) "Added to My List" else "Removed from My List"
                )
            )
        }
    }

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            val trendingDeferred = async { getTrendingMovies() }
            val newDeferred = async { getNewReleases() }
            val genresDeferred = async { getGenres() }

            val trending = trendingDeferred.await()
            val new = newDeferred.await()
            val genres = genresDeferred.await()

            when (trending) {
                is Resource.Error -> {
                    _state.update { it.copy(isLoading = false, error = trending.message) }
                }
                is Resource.Success -> {
                    val genreNames = (genres as? Resource.Success)
                        ?.data
                        ?.associate { it.id to it.name }
                        .orEmpty()

                    val banner = trending.data.firstOrNull { it.bannerUrl != null }

                    _state.update {
                        it.copy(
                            isLoading = false,
                            banner = banner,
                            bannerGenres = banner?.genreIds
                                ?.mapNotNull { id -> genreNames[id] }
                                ?.take(3)
                                ?.joinToString(", ")
                                .orEmpty(),
                            topMovies = trending.data.take(10),
                            newReleases = (new as? Resource.Success)?.data.orEmpty()
                        )
                    }
                }
            }
        }
    }

    private fun sendEffect(effect: HomeContract.Effect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}