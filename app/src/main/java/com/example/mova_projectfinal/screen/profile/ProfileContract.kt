package com.example.mova_projectfinal.screen.profile

import com.example.mova_projectfinal.domain.model.PlanType

class ProfileContract {

    enum class MenuItem {
        EDIT_PROFILE,
        NOTIFICATION,
        DOWNLOAD,
        SECURITY,
        LANGUAGE,
        HELP_CENTER,
        PRIVACY_POLICY
    }

    data class State(
        val fullName: String = "",
        val nickname: String = "",
        val email: String = "",
        val activePlan: PlanType? = null,
        val showLogoutDialog: Boolean = false
    ) {
        val displayName: String
            get() = fullName
                .ifBlank { nickname }
                .ifBlank { email.substringBefore("@") }
                .ifBlank { "User" }
    }

    sealed interface Intent {
        data class MenuClicked(val item: MenuItem) : Intent
        data object JoinPremiumClicked : Intent
        data object DarkModeToggled : Intent
        data object LogoutClicked : Intent
        data object LogoutConfirmed : Intent
        data object LogoutDismissed : Intent
    }

    sealed interface Effect {
        data object NavigateToEditProfile : Effect
        data object NavigateToDownloadSettings : Effect
        data object NavigateToSubscription : Effect
        data object LoggedOut : Effect
        data class ShowMessage(val message: String) : Effect
    }
}