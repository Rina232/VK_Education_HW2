package com.example.hw_2.data

import android.content.Context
import com.example.hw_2.BuildConfig
import com.example.hw_2.R

class GifRepository(context: Context) {

    private val api = RetrofitClient.api
    private val cache = GifCache(context)
    private val pageSize = context.resources.getInteger(R.integer.page_size)
    private val rating = context.getString(R.string.giphy_rating)

    suspend fun loadPage(offset: Int): List<GifItem> {
        val response = api.getTrending(BuildConfig.GIPHY_API_KEY, pageSize, offset, rating)
        return response.data.orEmpty().mapNotNull { toGifItem(it) }
    }

    suspend fun saveToCache(items: List<GifItem>) {
        cache.save(items)
    }

    suspend fun loadFromCache(): List<GifItem> {
        return cache.load()
    }

    private fun toGifItem(dto: GifDto): GifItem? {
        val id = dto.id ?: return null
        val image = dto.images?.fixedWidth ?: return null
        val url = image.url ?: return null
        return GifItem(
            id = id,
            title = dto.title.orEmpty(),
            url = url,
            width = image.width?.toIntOrNull() ?: 0,
            height = image.height?.toIntOrNull() ?: 0
        )
    }
}
