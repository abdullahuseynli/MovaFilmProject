package com.example.mova_projectfinal.domain.usecase

import com.example.mova_projectfinal.domain.model.Comment
import com.example.mova_projectfinal.domain.repository.CommentRepository
import javax.inject.Inject

class ToggleCommentLikeUseCase @Inject constructor(private val repository: CommentRepository) {
    suspend operator fun invoke(movieId: Int, comment: Comment) =
        repository.toggleLike(movieId, comment.id, like = !comment.isLikedByMe)
}