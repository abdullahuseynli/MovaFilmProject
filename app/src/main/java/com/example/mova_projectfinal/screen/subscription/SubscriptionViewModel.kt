package com.example.mova_projectfinal.screen.subscription

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mova_projectfinal.core.util.Resource
import com.example.mova_projectfinal.domain.usecase.CancelSubscriptionUseCase
import com.example.mova_projectfinal.domain.usecase.GetPlansUseCase
import com.example.mova_projectfinal.domain.usecase.ObserveSubscriptionUseCase
import com.example.mova_projectfinal.domain.usecase.SubscribeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SubscriptionViewModel @Inject constructor(
    getPlans: GetPlansUseCase,
    private val observeSubscription: ObserveSubscriptionUseCase,
    private val subscribe: SubscribeUseCase,
    private val cancelSubscription: CancelSubscriptionUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(SubscriptionContract.State(plans = getPlans()))
    val state = _state.asStateFlow()

    private val _effect = Channel<SubscriptionContract.Effect>()
    val effect = _effect.receiveAsFlow()

    private var selectionInitialized = false

    init {
        observe()
    }

    fun onIntent(intent: SubscriptionContract.Intent) {
        when (intent) {
            is SubscriptionContract.Intent.PlanSelected ->
                _state.update { it.copy(selected = intent.type) }

            SubscriptionContract.Intent.ContinueClicked -> submit()

            SubscriptionContract.Intent.SuccessDismissed -> {
                _state.update { it.copy(showSuccessDialog = false) }
                sendEffect(SubscriptionContract.Effect.NavigateBack)
            }

            SubscriptionContract.Intent.CancelSubscriptionClicked ->
                _state.update { it.copy(showCancelDialog = true) }

            SubscriptionContract.Intent.CancelDismissed ->
                _state.update { it.copy(showCancelDialog = false) }

            SubscriptionContract.Intent.CancelConfirmed -> cancel()

            SubscriptionContract.Intent.BackClicked ->
                sendEffect(SubscriptionContract.Effect.NavigateBack)
        }
    }

    private fun observe() {
        viewModelScope.launch {
            observeSubscription().collect { subscription ->
                _state.update { current ->
                    // Ekran ilk açılanda cari plan seçili görünsün
                    val selected = if (!selectionInitialized && subscription != null) {
                        subscription.planType
                    } else {
                        current.selected
                    }
                    selectionInitialized = true
                    current.copy(activePlan = subscription?.planType, selected = selected)
                }
            }
        }
    }

    private fun submit() {
        val current = _state.value
        if (!current.canContinue) return

        viewModelScope.launch {
            _state.update { it.copy(isProcessing = true) }

            when (val result = subscribe(current.selected)) {
                is Resource.Success ->
                    _state.update { it.copy(isProcessing = false, showSuccessDialog = true) }
                is Resource.Error -> {
                    _state.update { it.copy(isProcessing = false) }
                    sendEffect(SubscriptionContract.Effect.ShowMessage(result.message))
                }
            }
        }
    }

    private fun cancel() {
        viewModelScope.launch {
            _state.update { it.copy(showCancelDialog = false) }
            cancelSubscription()
            sendEffect(SubscriptionContract.Effect.ShowMessage("Subscription cancelled"))
        }
    }

    private fun sendEffect(effect: SubscriptionContract.Effect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}