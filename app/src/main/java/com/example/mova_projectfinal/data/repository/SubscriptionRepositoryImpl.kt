package com.example.mova_projectfinal.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.mova_projectfinal.core.util.Resource
import com.example.mova_projectfinal.domain.model.PlanType
import com.example.mova_projectfinal.domain.model.PremiumPlan
import com.example.mova_projectfinal.domain.model.Subscription
import com.example.mova_projectfinal.domain.repository.SubscriptionRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

class SubscriptionRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val auth: FirebaseAuth
) : SubscriptionRepository {

    private val features = listOf(
        "Watch all you want. Ad-free.",
        "Allows streaming of 4K.",
        "Video & Audio Quality is Better."
    )

    private val plans = listOf(
        PremiumPlan(PlanType.MONTHLY, priceCents = 999, periodLabel = "month", features = features),
        PremiumPlan(PlanType.YEARLY, priceCents = 9999, periodLabel = "year", features = features)
    )

    private fun planKey(uid: String) = stringPreferencesKey("premium_plan_$uid")
    private fun startedKey(uid: String) = longPreferencesKey("premium_started_$uid")

    override fun getPlans(): List<PremiumPlan> = plans

    override fun observeSubscription(): Flow<Subscription?> {
        val uid = auth.currentUser?.uid.orEmpty()

        return dataStore.data
            .catch { error ->
                if (error is IOException) emit(emptyPreferences()) else throw error
            }
            .map { prefs ->
                val type = PlanType.entries.firstOrNull { it.name == prefs[planKey(uid)] }
                type?.let { Subscription(it, prefs[startedKey(uid)] ?: 0L) }
            }
    }

    override suspend fun subscribe(plan: PlanType): Resource<Unit> {
        val uid = auth.currentUser?.uid ?: return Resource.Error("You are not signed in")
        delay(1_500)

        dataStore.edit { prefs ->
            prefs[planKey(uid)] = plan.name
            prefs[startedKey(uid)] = System.currentTimeMillis()
        }
        return Resource.Success(Unit)
    }

    override suspend fun cancel() {
        val uid = auth.currentUser?.uid ?: return
        dataStore.edit { prefs ->
            prefs.remove(planKey(uid))
            prefs.remove(startedKey(uid))
        }
    }
}