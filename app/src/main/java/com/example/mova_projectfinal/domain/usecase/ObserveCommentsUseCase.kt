package com.example.mova_projectfinal.domain.usecase

import com.example.mova_projectfinal.core.util.Resource
import com.example.mova_projectfinal.domain.model.Comment
import com.example.mova_projectfinal.domain.repository.CommentRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveCommentsUseCase @Inject constructor(private val repository: CommentRepository) {
    operator fun invoke(movieId: Int): Flow<Resource<List<Comment>>> =
        repository.observeComments(movieId)
}