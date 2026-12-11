package com.example.mova_projectfinal.data.remote

import com.example.mova_projectfinal.data.remote.dto.GenreListResponseDto
import com.example.mova_projectfinal.data.remote.dto.MovieDetailsDto
import com.example.mova_projectfinal.data.remote.dto.MovieListResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApi {

    @GET("trending/movie/week")
    suspend fun getTrendingMovies(@Query("page") page: Int = 1): MovieListResponseDto

    @GET("movie/now_playing")
    suspend fun getNowPlaying(@Query("page") page: Int = 1): MovieListResponseDto

    @GET("search/movie")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("page") page: Int = 1
    ): MovieListResponseDto

    @GET("discover/movie")
    suspend fun discoverMovies(
        @Query("with_genres") genres: String? = null,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("page") page: Int = 1
    ): MovieListResponseDto

    @GET("genre/movie/list")
    suspend fun getGenres(): GenreListResponseDto

    @GET("movie/{id}")
    suspend fun getMovieDetails(
        @Path("id") id: Int,
        @Query("append_to_response") append: String = "credits,videos,similar"
    ): MovieDetailsDto
}