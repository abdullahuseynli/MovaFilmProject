package com.example.mova_projectfinal.screen.explore

import com.example.mova_projectfinal.domain.model.Genre
import com.example.mova_projectfinal.domain.model.Movie

class ExploreContract {

    data class State(
        val query: String = "",
        val genres: List<Genre> = emptyList(),
        val selectedGenreId: Int? = null,
        val movies: List<Movie> = emptyList(),
        val isLoading: Boolean = true,
        val error: String? = null
    )

    sealed interface Intent {
        data class QueryChanged(val value: String) : Intent
        data class GenreSelected(val genreId: Int?) : Intent
        data object Retry : Intent
        data class MovieClicked(val movieId: Int) : Intent
        data object FilterClicked : Intent
        data object NotificationsClicked : Intent
    }

    sealed interface Effect {
        data class ShowMessage(val message: String) : Effect
        data class NavigateToDetails(val movieId: Int) : Effect
    }
}