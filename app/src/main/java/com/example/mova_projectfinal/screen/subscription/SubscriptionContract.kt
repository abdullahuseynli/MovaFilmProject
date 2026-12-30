package com.example.mova_projectfinal.screen.subscription

import com.example.mova_projectfinal.domain.model.PlanType
import com.example.mova_projectfinal.domain.model.PremiumPlan
import kotlin.math.roundToInt

class SubscriptionContract {

    data class State(
        val plans: List<PremiumPlan> = emptyList(),
        val selected: PlanType = PlanType.YEARLY,
        val activePlan: PlanType? = null,
        val isProcessing: Boolean = false,
        val showSuccessDialog: Boolean = false,
        val showCancelDialog: Boolean = false
    ) {
        val canContinue: Boolean
            get() = !isProcessing && selected != activePlan

        val buttonText: String
            get() = when {
                activePlan == null -> "Continue"
                selected == activePlan -> "Current Plan"
                else -> "Switch Plan"
            }

        fun savingsPercent(plan: PremiumPlan): Int? {
            if (plan.type != PlanType.YEARLY) return null
            val monthly = plans.firstOrNull { it.type == PlanType.MONTHLY } ?: return null
            val fullPrice = monthly.priceCents * 12
            val percent = ((fullPrice - plan.priceCents) * 100.0 / fullPrice).roundToInt()
            return percent.takeIf { it > 0 }
        }
    }

    sealed interface Intent {
        data class PlanSelected(val type: PlanType) : Intent
        data object ContinueClicked : Intent
        data object SuccessDismissed : Intent
        data object CancelSubscriptionClicked : Intent
        data object CancelConfirmed : Intent
        data object CancelDismissed : Intent
        data object BackClicked : Intent
    }

    sealed interface Effect {
        data object NavigateBack : Effect
        data class ShowMessage(val message: String) : Effect
    }
}