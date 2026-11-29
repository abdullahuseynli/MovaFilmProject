package com.example.mova_projectfinal.core.util

import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

suspend fun <T> safeApiCall(block: suspend () -> T): Resource<T> = try {
    Resource.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: IOException) {
    Resource.Error("No internet connection")
} catch (e: HttpException) {
    Resource.Error(
        when (e.code()) {
            401 -> "Invalid API token"
            404 -> "Not found"
            429 -> "Too many requests. Please wait a moment"
            else -> "Server error (${e.code()})"
        }
    )
} catch (e: Exception) {
    Resource.Error("Something went wrong. Please try again")
}