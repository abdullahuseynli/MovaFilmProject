package com.example.mova_projectfinal.screen.moviedetails

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.mova_projectfinal.core.util.Resource
import com.example.mova_projectfinal.domain.model.Movie
import com.example.mova_projectfinal.domain.model.MovieDetails
import com.example.mova_projectfinal.domain.usecase.GetGenresUseCase
import com.example.mova_projectfinal.domain.usecase.GetMovieDetailsUseCase
import com.example.mova_projectfinal.domain.usecase.ObserveSavedMovieIdsUseCase
import com.example.mova_projectfinal.domain.usecase.ToggleMyListUseCase
import com.example.mova_projectfinal.navigation.Screen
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
class MovieDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getMovieDetails: GetMovieDetailsUseCase,
    private val getGenres: GetGenresUseCase,
    private val observeSavedIds: ObserveSavedMovieIdsUseCase,
    private val toggleMyList: ToggleMyListUseCase
) : ViewModel() {

    private val movieId = savedStateHandle.toRoute<Screen.MovieDetails>().movieId

    private val _state = MutableStateFlow(MovieDetailsContract.State())
    val state = _state.asStateFlow()

    private val _effect = Channel<MovieDetailsContract.Effect>()
    val effect = _effect.receiveAsFlow()

    init {
        load()
        observeMyList()
    }

    fun onIntent(intent: MovieDetailsContract.Intent) {
        when (intent) {
            is MovieDetailsContract.Intent.TabSelected ->
                _state.update { it.copy(selectedTab = intent.tab) }

            is MovieDetailsContract.Intent.SimilarGenreSelected ->
                _state.update { it.copy(similarGenreId = intent.genreId) }

            MovieDetailsContract.Intent.ToggleOverview ->
                _state.update { it.copy(isOverviewExpanded = !it.isOverviewExpanded) }

            MovieDetailsContract.Intent.Retry -> load()

            MovieDetailsContract.Intent.PlayClicked -> play()

            MovieDetailsContract.Intent.ShareClicked -> share()

            MovieDetailsContract.Intent.BookmarkClicked -> toggleBookmark()

            is MovieDetailsContract.Intent.TrailerClicked ->
                sendEffect(MovieDetailsContract.Effect.OpenUrl(intent.url))

            is MovieDetailsContract.Intent.SimilarMovieClicked ->
                sendEffect(MovieDetailsContract.Effect.NavigateToMovie(intent.movieId))

            MovieDetailsContract.Intent.BackClicked ->
                sendEffect(MovieDetailsContract.Effect.NavigateBack)

            MovieDetailsContract.Intent.DownloadClicked ->
                sendEffect(MovieDetailsContract.Effect.ShowMessage("Coming soon"))
        }
    }

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            val detailsDeferred = async { getMovieDetails(movieId) }
            val genresDeferred = async { getGenres() }

            val detailsResult = detailsDeferred.await()
            val genresResult = genresDeferred.await()

            when (detailsResult) {
                is Resource.Success -> {
                    val genreNames = (genresResult as? Resource.Success)
                        ?.data
                        ?.associate { it.id to it.name }
                        .orEmpty()

                    _state.update {
                        it.copy(
                            isLoading = false,
                            details = detailsResult.data,
                            genreNames = genreNames
                        )
                    }
                }
                is Resource.Error -> {
                    _state.update { it.copy(isLoading = false, error = detailsResult.message) }
                }
            }
        }
    }
    private fun observeMyList() {
        viewModelScope.launch {
            observeSavedIds().collect { ids ->
                _state.update { it.copy(isInMyList = movieId in ids) }
            }
        }
    }

    private fun toggleBookmark() {
        val details = _state.value.details ?: return
        viewModelScope.launch {
            val added = toggleMyList(details.toMovie())
            sendEffect(
                MovieDetailsContract.Effect.ShowMessage(
                    if (added) "Added to My List" else "Removed from My List"
                )
            )
        }
    }

    private fun play() {
        val trailer = _state.value.details?.trailers?.firstOrNull()
        if (trailer == null) {
            sendEffect(MovieDetailsContract.Effect.ShowMessage("No trailer available"))
        } else {
            sendEffect(MovieDetailsContract.Effect.OpenUrl(trailer.watchUrl))
        }
    }

    private fun share() {
        val details = _state.value.details ?: return
        sendEffect(
            MovieDetailsContract.Effect.Share(
                "${details.title}: https://www.themoviedb.org/movie/${details.id}"
            )
        )
    }

    private fun sendEffect(effect: MovieDetailsContract.Effect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}

private fun MovieDetails.toMovie() = Movie(
    id = id,
    title = title,
    overview = overview,
    posterUrl = posterUrl,
    bannerUrl = posterUrl,
    backdropUrl = backdropUrl,
    rating = rating,
    releaseDate = year,
    genreIds = genres.map { it.id }
)