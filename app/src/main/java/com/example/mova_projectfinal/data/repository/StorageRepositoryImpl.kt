package com.example.mova_projectfinal.data.repository

import android.content.Context
import android.os.Environment
import android.os.StatFs
import coil3.SingletonImageLoader
import com.example.mova_projectfinal.domain.model.StorageInfo
import com.example.mova_projectfinal.domain.repository.StorageRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class StorageRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : StorageRepository {

    override suspend fun getStorageInfo(): StorageInfo = withContext(Dispatchers.IO) {
        val stat = StatFs(Environment.getDataDirectory().path)
        val total = stat.totalBytes
        StorageInfo(
            usedBytes = (total - stat.availableBytes).coerceAtLeast(0),
            totalBytes = total
        )
    }

    override suspend fun getCacheSizeBytes(): Long = withContext(Dispatchers.IO) {
        listOfNotNull(context.cacheDir, context.externalCacheDir).sumOf { dir ->
            dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        }
    }

    override suspend fun clearCache() {
        withContext(Dispatchers.IO) {
            val imageLoader = SingletonImageLoader.get(context)
            imageLoader.memoryCache?.clear()
            imageLoader.diskCache?.clear()
            context.externalCacheDir?.listFiles()?.forEach { it.deleteRecursively() }
        }
    }
}