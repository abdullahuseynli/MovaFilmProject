package com.example.mova_projectfinal.data.repository

import com.example.mova_projectfinal.core.util.Resource
import com.example.mova_projectfinal.core.util.toFirestoreUserMessage
import com.example.mova_projectfinal.domain.model.UserProfile
import com.example.mova_projectfinal.domain.repository.ProfileRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

class ProfileRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : ProfileRepository {

    private fun DocumentSnapshot.toProfile() = UserProfile(
        fullName = getString("fullName").orEmpty(),
        nickname = getString("nickname").orEmpty(),
        email = getString("email").orEmpty(),
        phone = getString("phone").orEmpty(),
        gender = getString("gender").orEmpty(),
        country = getString("country").orEmpty()
    )

    override suspend fun saveProfile(profile: UserProfile): Resource<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Resource.Error("You are not signed in")

        return try {
            val data = mapOf(
                "fullName" to profile.fullName,
                "nickname" to profile.nickname,
                "email" to profile.email,
                "phone" to profile.phone,
                "gender" to profile.gender,
                "country" to profile.country
            )
            withTimeoutOrNull(5_000) {
                firestore.collection("users").document(uid)
                    .set(data, SetOptions.merge())
                    .await()
            }
            Resource.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(e.toFirestoreUserMessage())
        }
    }

    override suspend fun getProfile(): Resource<UserProfile?> {
        val uid = auth.currentUser?.uid
            ?: return Resource.Error("You are not signed in")

        return try {
            val doc = firestore.collection("users").document(uid).get().await()
            Resource.Success(if (doc.exists()) doc.toProfile() else null)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(e.toFirestoreUserMessage())
        }
    }

    override fun observeProfile(): Flow<Resource<UserProfile?>> = callbackFlow {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            trySend(Resource.Error("You are not signed in"))
            close()
            return@callbackFlow
        }

        val registration = firestore.collection("users").document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.toFirestoreUserMessage()))
                    return@addSnapshotListener
                }
                trySend(Resource.Success(snapshot?.takeIf { it.exists() }?.toProfile()))
            }

        awaitClose { registration.remove() }
    }
}