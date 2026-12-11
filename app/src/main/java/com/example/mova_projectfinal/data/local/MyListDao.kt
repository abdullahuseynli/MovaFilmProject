package com.example.mova_projectfinal.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MyListDao {

    @Query("SELECT * FROM my_list WHERE userId = :userId ORDER BY addedAt DESC")
    fun observeAll(userId: String): Flow<List<MovieEntity>>

    @Query("SELECT id FROM my_list WHERE userId = :userId")
    fun observeIds(userId: String): Flow<List<Int>>

    @Query("SELECT EXISTS(SELECT 1 FROM my_list WHERE userId = :userId AND id = :id)")
    suspend fun exists(userId: String, id: Int): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: MovieEntity)

    @Query("DELETE FROM my_list WHERE userId = :userId AND id = :id")
    suspend fun delete(userId: String, id: Int)
}