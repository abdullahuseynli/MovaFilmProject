package com.example.mova_projectfinal.screen.moviedetails

import com.example.mova_projectfinal.domain.model.Genre
import com.example.mova_projectfinal.domain.model.Movie
import com.example.mova_projectfinal.domain.model.MovieDetails

class MovieDetailsContract {

    enum class DetailsTab(val label: String) {
        TRAILERS("Trailers"),
        MORE_LIKE_THIS("More Like This"),
        COMMENTS("Comments")
    }

    data class State(
        val isLoading: Boolean = true,
        val error: String? = null,
        val details: MovieDetails? = null,
        val genreNames: Map<Int, String> = emptyMap(),
        val selectedTab: DetailsTab = DetailsTab.TRAILERS,
        val similarGenreId: Int? = null,
        val isOverviewExpanded: Boolean = false,
        val isInMyList: Boolean = false
    ) {
        val similarChips: List<Genre>
            get() = details?.similar.orEmpty()
                .flatMap { it.genreIds }
                .groupingBy { it }
                .eachCount()
                .entries
                .sortedByDescending { it.value }
                .take(4)
                .mapNotNull { entry -> genreNames[entry.key]?.let { Genre(entry.key, it) } }

        val visibleSimilar: List<Movie>
            get() {
                val genreId = similarGenreId
                return details?.similar.orEmpty()
                    .filter { genreId == null || genreId in it.genreIds }
                    .sortedByDescending { it.rating }
            }
    }

    sealed interface Intent {
        data class TabSelected(val tab: DetailsTab) : Intent
        data class SimilarGenreSelected(val genreId: Int?) : Intent
        data object ToggleOverview : Intent
        data object Retry : Intent
        data object PlayClicked : Intent
        data object DownloadClicked : Intent
        data object BookmarkClicked : Intent
        data object ShareClicked : Intent
        data class TrailerClicked(val url: String) : Intent
        data class SimilarMovieClicked(val movieId: Int) : Intent
        data object BackClicked : Intent
    }

    sealed interface Effect {
        data object NavigateBack : Effect
        data class NavigateToMovie(val movieId: Int) : Effect
        data class OpenUrl(val url: String) : Effect
        data class Share(val text: String) : Effect
        data class ShowMessage(val message: String) : Effect
    }
}