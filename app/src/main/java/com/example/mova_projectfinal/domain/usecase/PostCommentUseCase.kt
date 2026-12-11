package com.example.mova_projectfinal.domain.usecase

import com.example.mova_projectfinal.core.util.Resource
import com.example.mova_projectfinal.domain.repository.AuthRepository
import com.example.mova_projectfinal.domain.repository.CommentRepository
import com.example.mova_projectfinal.domain.repository.ProfileRepository
import javax.inject.Inject

class PostCommentUseCase @Inject constructor(
    private val commentRepository: CommentRepository,
    private val profileRepository: ProfileRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(movieId: Int, text: String): Resource<Unit> {
        val user = authRepository.getCurrentUser()
            ?: return Resource.Error("You are not signed in")

        val trimmed = text.trim()
        if (trimmed.isEmpty()) return Resource.Error("Comment is empty")

        val profile = when (val result = profileRepository.getProfile()) {
            is Resource.Success -> result.data
            is Resource.Error -> null
        }
        val name = profile?.nickname?.takeIf { it.isNotBlank() }
            ?: profile?.fullName?.takeIf { it.isNotBlank() }
            ?: user.email.substringBefore("@")

        return commentRepository.addComment(
            movieId = movieId,
            userId = user.id,
            userName = name.take(50),
            text = trimmed.take(500)
        )
    }
}