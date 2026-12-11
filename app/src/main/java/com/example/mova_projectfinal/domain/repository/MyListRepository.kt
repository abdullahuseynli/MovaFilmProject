package com.example.mova_projectfinal.domain.repository

import com.example.mova_projectfinal.domain.model.Movie
import kotlinx.coroutines.flow.Flow

interface MyListRepository {
    fun observeMyList(): Flow<List<Movie>>
    fun observeSavedIds(): Flow<Set<Int>>

    suspend fun toggle(movie: Movie): Boolean
}