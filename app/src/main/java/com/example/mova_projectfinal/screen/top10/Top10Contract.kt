package com.example.mova_projectfinal.screen.top10

import com.example.mova_projectfinal.domain.model.Genre
import com.example.mova_projectfinal.domain.model.Movie

class Top10Contract {

    data class State(
        val genres: List<Genre> = emptyList(),
        val selectedGenreId: Int? = null,
        val movies: List<Movie> = emptyList(),
        val isLoading: Boolean = true,
        val error: String? = null,
        val savedIds: Set<Int> = emptySet()
    )

    sealed interface Intent {
        data class GenreSelected(val genreId: Int?) : Intent
        data object Retry : Intent
        data class MovieClicked(val movieId: Int) : Intent
        data class BookmarkClicked(val movie: Movie) : Intent
        data object BackClicked : Intent
    }

    sealed interface Effect {
        data object NavigateBack : Effect
        data class NavigateToDetails(val movieId: Int) : Effect
        data class ShowMessage(val message: String) : Effect
    }
}