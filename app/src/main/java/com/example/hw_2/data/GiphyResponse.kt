package com.example.hw_2.data

import com.google.gson.annotations.SerializedName

data class GiphyResponse(
    @SerializedName("data") val data: List<GifDto>?
)

data class GifDto(
    @SerializedName("id") val id: String?,
    @SerializedName("title") val title: String?,
    @SerializedName("images") val images: ImagesDto?
)

data class ImagesDto(
    @SerializedName("fixed_width") val fixedWidth: ImageDto?
)

data class ImageDto(
    @SerializedName("url") val url: String?,
    @SerializedName("width") val width: String?,
    @SerializedName("height") val height: String?
)
