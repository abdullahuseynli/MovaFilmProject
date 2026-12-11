package com.example.mova_projectfinal.di

import android.content.Context
import androidx.room.Room
import com.example.mova_projectfinal.data.local.MovaDatabase
import com.example.mova_projectfinal.data.local.MyListDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MovaDatabase =
        Room.databaseBuilder(context, MovaDatabase::class.java, "mova.db").build()

    @Provides
    fun provideMyListDao(database: MovaDatabase): MyListDao = database.myListDao()
}