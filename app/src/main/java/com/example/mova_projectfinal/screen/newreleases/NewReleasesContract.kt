package com.example.mova_projectfinal.screen.newreleases

import com.example.mova_projectfinal.core.util.DateUtils
import com.example.mova_projectfinal.domain.model.Movie

class NewReleasesContract {

    enum class Filter(val label: String) {
        ALL("All"),
        NEW("New"),
        EARLIER("Earlier")
    }

    data class State(
        val movies: List<Movie> = emptyList(),
        val genreNames: Map<Int, String> = emptyMap(),
        val filter: Filter = Filter.ALL,
        val isLoading: Boolean = true,
        val error: String? = null
    ) {
        val visibleMovies: List<Movie>
            get() = when (filter) {
                Filter.ALL -> movies
                Filter.NEW -> movies.filter { DateUtils.isRecent(it.releaseDate) }
                Filter.EARLIER -> movies.filterNot { DateUtils.isRecent(it.releaseDate) }
            }
    }

    sealed interface Intent {
        data class FilterSelected(val filter: Filter) : Intent
        data object Retry : Intent
        data class MovieClicked(val movieId: Int) : Intent
        data object BackClicked : Intent
    }

    sealed interface Effect {
        data object NavigateBack : Effect
        data class NavigateToDetails(val movieId: Int) : Effect
        data class ShowMessage(val message: String) : Effect
    }
}