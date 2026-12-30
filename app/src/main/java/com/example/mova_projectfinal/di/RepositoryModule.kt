package com.example.mova_projectfinal.di

import com.example.mova_projectfinal.data.repository.AuthRepositoryImpl
import com.example.mova_projectfinal.data.repository.CommentRepositoryImpl
import com.example.mova_projectfinal.data.repository.MovieRepositoryImpl
import com.example.mova_projectfinal.data.repository.MyListRepositoryImpl
import com.example.mova_projectfinal.data.repository.ProfileRepositoryImpl
import com.example.mova_projectfinal.data.repository.RatingRepositoryImpl
import com.example.mova_projectfinal.data.repository.SettingsRepositoryImpl
import com.example.mova_projectfinal.data.repository.StorageRepositoryImpl
import com.example.mova_projectfinal.data.repository.SubscriptionRepositoryImpl
import com.example.mova_projectfinal.data.repository.UserPrefsRepositoryImpl
import com.example.mova_projectfinal.domain.repository.AuthRepository
import com.example.mova_projectfinal.domain.repository.CommentRepository
import com.example.mova_projectfinal.domain.repository.MovieRepository
import com.example.mova_projectfinal.domain.repository.MyListRepository
import com.example.mova_projectfinal.domain.repository.ProfileRepository
import com.example.mova_projectfinal.domain.repository.RatingRepository
import com.example.mova_projectfinal.domain.repository.SettingsRepository
import com.example.mova_projectfinal.domain.repository.StorageRepository
import com.example.mova_projectfinal.domain.repository.SubscriptionRepository
import com.example.mova_projectfinal.domain.repository.UserPrefsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindUserPrefsRepository(impl: UserPrefsRepositoryImpl): UserPrefsRepository

    @Binds
    @Singleton
    abstract fun bindProfileRepository(impl: ProfileRepositoryImpl): ProfileRepository

    @Binds
    @Singleton
    abstract fun bindMovieRepository(impl: MovieRepositoryImpl): MovieRepository

    @Binds
    @Singleton
    abstract fun bindCommentRepository(impl: CommentRepositoryImpl): CommentRepository

    @Binds
    @Singleton
    abstract fun bindRatingRepository(impl: RatingRepositoryImpl): RatingRepository

    @Binds
    @Singleton
    abstract fun bindMyListRepository(impl: MyListRepositoryImpl): MyListRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindStorageRepository(impl: StorageRepositoryImpl): StorageRepository

    @Binds
    @Singleton
    abstract fun bindSubscriptionRepository(impl: SubscriptionRepositoryImpl): SubscriptionRepository
}