package com.example.mova_projectfinal.data.repository

import com.example.mova_projectfinal.core.util.Resource
import com.example.mova_projectfinal.domain.model.Comment
import com.example.mova_projectfinal.domain.repository.CommentRepository
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

class CommentRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : CommentRepository {

    private fun commentsRef(movieId: Int) =
        firestore.collection("movies")
            .document(movieId.toString())
            .collection("comments")

    override fun observeComments(movieId: Int): Flow<Resource<List<Comment>>> = callbackFlow {
        val myUid = auth.currentUser?.uid.orEmpty()

        val registration = commentsRef(movieId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(100)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.toUserMessage()))
                    return@addSnapshotListener
                }
                val comments = snapshot?.documents.orEmpty().mapNotNull { it.toComment(myUid) }
                trySend(Resource.Success(comments))
            }

        // Flow bağlananda (ekran bağlananda) dinləməni dayandır
        awaitClose { registration.remove() }
    }

    override suspend fun addComment(
        movieId: Int,
        userId: String,
        userName: String,
        text: String
    ): Resource<Unit> = safeFirestoreCall {
        val data = hashMapOf<String, Any>(
            "userId" to userId,
            "userName" to userName,
            "text" to text,
            "createdAt" to FieldValue.serverTimestamp(),
            "likedBy" to emptyList<String>()
        )
        withTimeoutOrNull(5_000) { commentsRef(movieId).add(data).await() }
        Unit
    }

    override suspend fun toggleLike(
        movieId: Int,
        commentId: String,
        like: Boolean
    ): Resource<Unit> {
        val uid = auth.currentUser?.uid ?: return Resource.Error("You are not signed in")
        return safeFirestoreCall {
            val operation = if (like) FieldValue.arrayUnion(uid) else FieldValue.arrayRemove(uid)
            withTimeoutOrNull(5_000) {
                commentsRef(movieId).document(commentId).update("likedBy", operation).await()
            }
            Unit
        }
    }

    override suspend fun deleteComment(movieId: Int, commentId: String): Resource<Unit> =
        safeFirestoreCall {
            withTimeoutOrNull(5_000) {
                commentsRef(movieId).document(commentId).delete().await()
            }
            Unit
        }

    private fun DocumentSnapshot.toComment(myUid: String): Comment? {
        val text = getString("text") ?: return null
        val likedBy = (get("likedBy") as? List<*>)?.filterIsInstance<String>().orEmpty()

        val createdAt = getTimestamp(
            "createdAt",
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
        )?.toDate()?.time ?: System.currentTimeMillis()

        return Comment(
            id = id,
            userId = getString("userId").orEmpty(),
            userName = getString("userName").orEmpty().ifBlank { "User" },
            text = text,
            createdAtMillis = createdAt,
            likeCount = likedBy.size,
            isLikedByMe = myUid in likedBy
        )
    }

    private suspend fun <T> safeFirestoreCall(block: suspend () -> T): Resource<T> = try {
        Resource.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Resource.Error(e.toUserMessage())
    }

    private fun Exception.toUserMessage(): String = when {
        this is FirebaseNetworkException -> "No internet connection"
        this is FirebaseFirestoreException &&
                code == FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            "Permission denied. Check your Firestore rules"
        this is FirebaseFirestoreException &&
                code == FirebaseFirestoreException.Code.UNAVAILABLE -> "No internet connection"
        else -> "Something went wrong. Please try again"
    }
}