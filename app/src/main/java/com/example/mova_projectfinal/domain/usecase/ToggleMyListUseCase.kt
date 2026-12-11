package com.example.mova_projectfinal.domain.usecase

import com.example.mova_projectfinal.domain.model.Movie
import com.example.mova_projectfinal.domain.repository.MyListRepository
import javax.inject.Inject

class ToggleMyListUseCase @Inject constructor(private val repository: MyListRepository) {
    suspend operator fun invoke(movie: Movie): Boolean = repository.toggle(movie)
}