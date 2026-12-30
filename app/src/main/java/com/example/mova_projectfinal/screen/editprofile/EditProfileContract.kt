package com.example.mova_projectfinal.screen.editprofile

import java.util.Locale

class EditProfileContract {

    data class State(
        val fullName: String = "",
        val nickname: String = "",
        val email: String = "",
        val phone: String = "",
        val gender: String = "",
        val country: String = "",
        val fullNameError: String? = null,
        val nicknameError: String? = null,
        val phoneError: String? = null,
        val isLoading: Boolean = true,
        val isSaving: Boolean = false
    ) {
        val avatarName: String
            get() = fullName.ifBlank { nickname }.ifBlank { email }

        companion object {
            val genders = listOf("Male", "Female", "Other")
            val countries: List<String> by lazy {
                Locale.getISOCountries()
                    .map { code ->
                        Locale.Builder().setRegion(code).build().getDisplayCountry(Locale.ENGLISH)
                    }
                    .filter { it.isNotBlank() }
                    .distinct()
                    .sorted()
            }
        }
    }

    sealed interface Intent {
        data class FullNameChanged(val value: String) : Intent
        data class NicknameChanged(val value: String) : Intent
        data class PhoneChanged(val value: String) : Intent
        data class GenderSelected(val value: String) : Intent
        data class CountrySelected(val value: String) : Intent
        data object UpdateClicked : Intent
        data object BackClicked : Intent
    }

    sealed interface Effect {
        data object NavigateBack : Effect
        data class ShowMessage(val message: String) : Effect
    }
}