package com.example.mova_projectfinal.data.repository

import com.example.mova_projectfinal.core.util.Resource
import com.example.mova_projectfinal.core.util.toFirestoreUserMessage
import com.example.mova_projectfinal.domain.model.RatingSummary
import com.example.mova_projectfinal.domain.repository.RatingRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

class RatingRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : RatingRepository {

    private fun ratingsRef(movieId: Int) =
        firestore.collection("movies")
            .document(movieId.toString())
            .collection("ratings")

    override fun observeRatings(movieId: Int): Flow<Resource<RatingSummary>> = callbackFlow {
        val myUid = auth.currentUser?.uid.orEmpty()

        val registration = ratingsRef(movieId).addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(Resource.Error(error.toFirestoreUserMessage()))
                return@addSnapshotListener
            }
            val votes = snapshot?.documents.orEmpty().mapNotNull { doc ->
                val stars = doc.getLong("value")?.toInt()?.takeIf { it in 1..5 }
                stars?.let { doc.id to it }
            }

            val total = votes.size
            val average = if (total == 0) 0.0 else votes.sumOf { it.second }.toDouble() / total

            trySend(
                Resource.Success(
                    RatingSummary(
                        average = average,
                        totalCount = total,
                        distribution = (1..5).associateWith { star ->
                            votes.count { it.second == star }
                        },
                        myRating = votes.firstOrNull { it.first == myUid }?.second
                    )
                )
            )
        }

        awaitClose { registration.remove() }
    }

    override suspend fun submitRating(movieId: Int, stars: Int): Resource<Unit> {
        val uid = auth.currentUser?.uid ?: return Resource.Error("You are not signed in")

        return try {
            val data = hashMapOf<String, Any>(
                "value" to stars,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            withTimeoutOrNull(5_000) {
                ratingsRef(movieId).document(uid).set(data).await()
            }
            Resource.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(e.toFirestoreUserMessage())
        }
    }
}