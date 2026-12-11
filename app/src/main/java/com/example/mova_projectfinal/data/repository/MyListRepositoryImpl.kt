package com.example.mova_projectfinal.data.repository

import com.example.mova_projectfinal.data.local.MyListDao
import com.example.mova_projectfinal.data.mapper.toDomain
import com.example.mova_projectfinal.data.mapper.toEntity
import com.example.mova_projectfinal.domain.model.Movie
import com.example.mova_projectfinal.domain.repository.MyListRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class MyListRepositoryImpl @Inject constructor(
    private val dao: MyListDao,
    private val auth: FirebaseAuth
) : MyListRepository {

    private fun userId(): String = auth.currentUser?.uid.orEmpty()

    override fun observeMyList(): Flow<List<Movie>> =
        dao.observeAll(userId()).map { list -> list.map { it.toDomain() } }

    override fun observeSavedIds(): Flow<Set<Int>> =
        dao.observeIds(userId()).map { it.toSet() }

    override suspend fun toggle(movie: Movie): Boolean {
        val uid = userId()
        return if (dao.exists(uid, movie.id)) {
            dao.delete(uid, movie.id)
            false
        } else {
            dao.insert(movie.toEntity(uid))
            true
        }
    }
}