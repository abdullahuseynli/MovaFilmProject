package com.example.mova_projectfinal.screen.rating

import com.example.mova_projectfinal.domain.model.RatingSummary

class RatingContract {

    data class State(
        val summary: RatingSummary = RatingSummary.EMPTY,
        val isLoading: Boolean = true,
        val error: String? = null,
        val isSheetVisible: Boolean = false,
        val selectedStars: Int = 0,
        val isSubmitting: Boolean = false
    ) {
        val canSubmit: Boolean
            get() = selectedStars in 1..5 && !isSubmitting
    }

    sealed interface Intent {
        data object OpenSheet : Intent
        data object Dismissed : Intent
        data class StarSelected(val stars: Int) : Intent
        data object SubmitClicked : Intent
    }

    sealed interface Effect {
        data class ShowMessage(val message: String) : Effect
    }
}