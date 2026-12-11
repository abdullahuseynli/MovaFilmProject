package com.example.mova_projectfinal.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [MovieEntity::class], version = 1, exportSchema = false)
abstract class MovaDatabase : RoomDatabase() {
    abstract fun myListDao(): MyListDao
}