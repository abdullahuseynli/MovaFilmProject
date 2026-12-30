package com.example.mova_projectfinal.screen.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mova_projectfinal.core.util.Resource
import com.example.mova_projectfinal.domain.usecase.GetCurrentUserUseCase
import com.example.mova_projectfinal.domain.usecase.LogoutUseCase
import com.example.mova_projectfinal.domain.usecase.ObserveProfileUseCase
import com.example.mova_projectfinal.domain.usecase.ObserveSubscriptionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    getCurrentUser: GetCurrentUserUseCase,
    private val observeProfile: ObserveProfileUseCase,
    private val observeSubscription: ObserveSubscriptionUseCase,
    private val logout: LogoutUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(
        ProfileContract.State(email = getCurrentUser()?.email.orEmpty())
    )
    val state = _state.asStateFlow()

    private val _effect = Channel<ProfileContract.Effect>()
    val effect = _effect.receiveAsFlow()

    init {
        observeProfileData()
        observePremium()
    }

    fun onIntent(intent: ProfileContract.Intent) {
        when (intent) {
            is ProfileContract.Intent.MenuClicked -> when (intent.item) {
                ProfileContract.MenuItem.EDIT_PROFILE ->
                    sendEffect(ProfileContract.Effect.NavigateToEditProfile)

                ProfileContract.MenuItem.DOWNLOAD ->
                    sendEffect(ProfileContract.Effect.NavigateToDownloadSettings)
                else -> sendEffect(ProfileContract.Effect.ShowMessage("Coming soon"))
            }

            ProfileContract.Intent.JoinPremiumClicked ->
                sendEffect(ProfileContract.Effect.NavigateToSubscription)

            ProfileContract.Intent.DarkModeToggled ->
                sendEffect(ProfileContract.Effect.ShowMessage("Light theme is coming soon"))

            ProfileContract.Intent.LogoutClicked ->
                _state.update { it.copy(showLogoutDialog = true) }

            ProfileContract.Intent.LogoutDismissed ->
                _state.update { it.copy(showLogoutDialog = false) }

            ProfileContract.Intent.LogoutConfirmed -> {
                _state.update { it.copy(showLogoutDialog = false) }
                logout()
                sendEffect(ProfileContract.Effect.LoggedOut)
            }
        }
    }
    private fun observeProfileData() {
        viewModelScope.launch {
            observeProfile().collect { result ->
                if (result is Resource.Success) {
                    _state.update {
                        it.copy(
                            fullName = result.data?.fullName.orEmpty(),
                            nickname = result.data?.nickname.orEmpty()
                        )
                    }
                }
            }
        }
    }

    private fun observePremium() {
        viewModelScope.launch {
            observeSubscription().collect { subscription ->
                _state.update { it.copy(activePlan = subscription?.planType) }
            }
        }
    }

    private fun sendEffect(effect: ProfileContract.Effect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}