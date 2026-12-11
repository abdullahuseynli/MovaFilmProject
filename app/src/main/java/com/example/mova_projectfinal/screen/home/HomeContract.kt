package com.example.mova_projectfinal.screen.home

import com.example.mova_projectfinal.domain.model.Movie

class HomeContract {

    data class State(
        val isLoading: Boolean = true,
        val error: String? = null,
        val banner: Movie? = null,
        val bannerGenres: String = "",
        val topMovies: List<Movie> = emptyList(),
        val newReleases: List<Movie> = emptyList(),
        val savedIds: Set<Int> = emptySet()
    ) {
        val isBannerSaved: Boolean
            get() = banner?.let { it.id in savedIds } ?: false
    }

    sealed interface Intent {
        data object Retry : Intent
        data class MovieClicked(val movieId: Int) : Intent
        data object PlayClicked : Intent
        data object MyListClicked : Intent
        data object SeeAllTopClicked : Intent
        data object SeeAllNewClicked : Intent
        data object SearchClicked : Intent
        data object NotificationsClicked : Intent
    }

    sealed interface Effect {
        data class ShowMessage(val message: String) : Effect
        data object NavigateToTop10 : Effect
        data object NavigateToNewReleases : Effect
        data class NavigateToDetails(val movieId: Int) : Effect
    }
}