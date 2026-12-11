package com.example.mova_projectfinal.domain.repository

import com.example.mova_projectfinal.core.util.Resource
import com.example.mova_projectfinal.domain.model.Comment
import kotlinx.coroutines.flow.Flow

interface CommentRepository {
    fun observeComments(movieId: Int): Flow<Resource<List<Comment>>>
    suspend fun addComment(movieId: Int, userId: String, userName: String, text: String): Resource<Unit>
    suspend fun toggleLike(movieId: Int, commentId: String, like: Boolean): Resource<Unit>
    suspend fun deleteComment(movieId: Int, commentId: String): Resource<Unit>
}