package com.example.mova_projectfinal.domain.usecase

import com.example.mova_projectfinal.domain.repository.MyListRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveSavedMovieIdsUseCase @Inject constructor(private val repository: MyListRepository) {
    operator fun invoke(): Flow<Set<Int>> = repository.observeSavedIds()
}