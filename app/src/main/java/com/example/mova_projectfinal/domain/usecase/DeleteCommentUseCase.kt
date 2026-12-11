package com.example.mova_projectfinal.domain.usecase

import com.example.mova_projectfinal.domain.repository.CommentRepository
import javax.inject.Inject

class DeleteCommentUseCase @Inject constructor(private val repository: CommentRepository) {
    suspend operator fun invoke(movieId: Int, commentId: String) =
        repository.deleteComment(movieId, commentId)
}