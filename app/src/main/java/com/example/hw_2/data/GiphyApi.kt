package com.example.hw_2.data

import com.example.hw_2.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface GiphyApi {

    @GET("v1/gifs/trending")
    suspend fun getTrending(
        @Query("api_key") apiKey: String,
        @Query("limit") limit: Int,
        @Query("offset") offset: Int,
        @Query("rating") rating: String
    ): GiphyResponse
}

object RetrofitClient {

    private val okHttpClient = OkHttpClient.Builder().build()

    val api: GiphyApi = Retrofit.Builder()
        .baseUrl(BuildConfig.GIPHY_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(GiphyApi::class.java)
}
