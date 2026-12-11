package com.example.mova_projectfinal.screen.mylist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mova_projectfinal.core.util.Resource
import com.example.mova_projectfinal.domain.usecase.GetGenresUseCase
import com.example.mova_projectfinal.domain.usecase.ObserveMyListUseCase
import com.example.mova_projectfinal.domain.usecase.ToggleMyListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MyListViewModel @Inject constructor(
    private val observeMyList: ObserveMyListUseCase,
    private val toggleMyList: ToggleMyListUseCase,
    private val getGenres: GetGenresUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MyListContract.State())
    val state = _state.asStateFlow()

    private val _effect = Channel<MyListContract.Effect>()
    val effect = _effect.receiveAsFlow()

    init {
        observe()
        loadGenres()
    }

    fun onIntent(intent: MyListContract.Intent) {
        when (intent) {
            is MyListContract.Intent.GenreSelected ->
                _state.update { it.copy(selectedGenreId = intent.genreId) }

            is MyListContract.Intent.MovieClicked ->
                sendEffect(MyListContract.Effect.NavigateToDetails(intent.movieId))

            is MyListContract.Intent.RemoveClicked -> viewModelScope.launch {
                toggleMyList(intent.movie)
                sendEffect(MyListContract.Effect.ShowMessage("Removed from My List"))
            }

            MyListContract.Intent.ExploreMoviesClicked ->
                sendEffect(MyListContract.Effect.NavigateToExplore)

            MyListContract.Intent.NotificationsClicked ->
                sendEffect(MyListContract.Effect.ShowMessage("Coming soon"))
        }
    }

    private fun observe() {
        viewModelScope.launch {
            observeMyList().collect { movies ->
                _state.update { current ->
                    val selected = current.selectedGenreId
                        ?.takeIf { id -> movies.any { id in it.genreIds } }

                    current.copy(movies = movies, selectedGenreId = selected, isLoading = false)
                }
            }
        }
    }

    private fun loadGenres() {
        viewModelScope.launch {
            val result = getGenres()
            if (result is Resource.Success) {
                _state.update { it.copy(genreNames = result.data.associate { g -> g.id to g.name }) }
            }
        }
    }

    private fun sendEffect(effect: MyListContract.Effect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}