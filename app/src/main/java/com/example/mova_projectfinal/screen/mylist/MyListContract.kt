package com.example.mova_projectfinal.screen.mylist

import com.example.mova_projectfinal.domain.model.Genre
import com.example.mova_projectfinal.domain.model.Movie

class MyListContract {

    data class State(
        val movies: List<Movie> = emptyList(),
        val genreNames: Map<Int, String> = emptyMap(),
        val selectedGenreId: Int? = null,
        val isLoading: Boolean = true
    ) {
        val genreChips: List<Genre>
            get() = movies
                .flatMap { it.genreIds }
                .groupingBy { it }
                .eachCount()
                .entries
                .sortedByDescending { it.value }
                .take(6)
                .mapNotNull { entry -> genreNames[entry.key]?.let { Genre(entry.key, it) } }

        val visibleMovies: List<Movie>
            get() {
                val genreId = selectedGenreId
                return if (genreId == null) movies else movies.filter { genreId in it.genreIds }
            }
    }

    sealed interface Intent {
        data class GenreSelected(val genreId: Int?) : Intent
        data class MovieClicked(val movieId: Int) : Intent
        data class RemoveClicked(val movie: Movie) : Intent
        data object ExploreMoviesClicked : Intent
        data object NotificationsClicked : Intent
    }

    sealed interface Effect {
        data class NavigateToDetails(val movieId: Int) : Effect
        data object NavigateToExplore : Effect
        data class ShowMessage(val message: String) : Effect
    }
}