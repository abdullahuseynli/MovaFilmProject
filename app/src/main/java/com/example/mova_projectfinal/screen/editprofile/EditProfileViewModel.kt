package com.example.mova_projectfinal.screen.editprofile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mova_projectfinal.core.util.Resource
import com.example.mova_projectfinal.core.util.Validators
import com.example.mova_projectfinal.domain.model.UserProfile
import com.example.mova_projectfinal.domain.usecase.GetCurrentUserUseCase
import com.example.mova_projectfinal.domain.usecase.GetProfileUseCase
import com.example.mova_projectfinal.domain.usecase.SaveProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    getCurrentUser: GetCurrentUserUseCase,
    private val getProfile: GetProfileUseCase,
    private val saveProfile: SaveProfileUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(
        EditProfileContract.State(email = getCurrentUser()?.email.orEmpty())
    )
    val state = _state.asStateFlow()

    private val _effect = Channel<EditProfileContract.Effect>()
    val effect = _effect.receiveAsFlow()

    init {
        load()
    }

    fun onIntent(intent: EditProfileContract.Intent) {
        when (intent) {
            is EditProfileContract.Intent.FullNameChanged ->
                _state.update { it.copy(fullName = intent.value, fullNameError = null) }

            is EditProfileContract.Intent.NicknameChanged ->
                _state.update { it.copy(nickname = intent.value, nicknameError = null) }

            is EditProfileContract.Intent.PhoneChanged ->
                _state.update { it.copy(phone = intent.value, phoneError = null) }

            is EditProfileContract.Intent.GenderSelected ->
                _state.update { it.copy(gender = intent.value) }

            is EditProfileContract.Intent.CountrySelected ->
                _state.update { it.copy(country = intent.value) }

            EditProfileContract.Intent.UpdateClicked -> update()

            EditProfileContract.Intent.BackClicked ->
                sendEffect(EditProfileContract.Effect.NavigateBack)
        }
    }

    private fun load() {
        viewModelScope.launch {
            when (val result = getProfile()) {
                is Resource.Success -> {
                    val profile = result.data
                    _state.update {
                        it.copy(
                            isLoading = false,
                            fullName = profile?.fullName.orEmpty(),
                            nickname = profile?.nickname.orEmpty(),
                            phone = profile?.phone.orEmpty(),
                            gender = profile?.gender.orEmpty(),
                            country = profile?.country.orEmpty()
                        )
                    }
                }
                is Resource.Error -> {
                    sendEffect(EditProfileContract.Effect.ShowMessage(result.message))
                    sendEffect(EditProfileContract.Effect.NavigateBack)
                }
            }
        }
    }

    private fun update() {
        val current = _state.value
        val fullNameError = Validators.fullNameError(current.fullName)
        val nicknameError = Validators.nicknameError(current.nickname)
        val phoneError = Validators.phoneError(current.phone)

        if (fullNameError != null || nicknameError != null || phoneError != null) {
            _state.update {
                it.copy(
                    fullNameError = fullNameError,
                    nicknameError = nicknameError,
                    phoneError = phoneError
                )
            }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }

            val profile = UserProfile(
                fullName = current.fullName,
                nickname = current.nickname,
                email = current.email,
                phone = current.phone,
                gender = current.gender,
                country = current.country
            )

            when (val result = saveProfile(profile)) {
                is Resource.Success -> {
                    _state.update { it.copy(isSaving = false) }
                    sendEffect(EditProfileContract.Effect.ShowMessage("Profile updated"))
                    sendEffect(EditProfileContract.Effect.NavigateBack)
                }
                is Resource.Error -> {
                    _state.update { it.copy(isSaving = false) }
                    sendEffect(EditProfileContract.Effect.ShowMessage(result.message))
                }
            }
        }
    }

    private fun sendEffect(effect: EditProfileContract.Effect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}