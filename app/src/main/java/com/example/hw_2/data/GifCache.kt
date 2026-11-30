package com.example.hw_2.data

import android.content.Context
import com.example.hw_2.R
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

class GifCache(context: Context) {

    private val file = File(context.filesDir, context.getString(R.string.feed_cache_file))
    private val gson = Gson()

    suspend fun save(items: List<GifItem>) {
        withContext(Dispatchers.IO) {
            try {
                file.writeText(gson.toJson(items))
            } catch (e: IOException) {
                file.delete()
            }
        }
    }

    suspend fun load(): List<GifItem> {
        return withContext(Dispatchers.IO) {
            if (!file.exists()) {
                emptyList()
            } else {
                try {
                    gson.fromJson(file.readText(), Array<GifItem>::class.java).toList()
                } catch (e: Exception) {
                    emptyList()
                }
            }
        }
    }
}
