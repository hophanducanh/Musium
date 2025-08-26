package com.android.musium.api

import com.android.musium.model.wallpaper.CollectionResponse
import com.android.musium.model.wallpaper.CuratedResponse
import com.android.musium.model.wallpaper.WallpaperResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @GET("collections/featured")
    suspend fun getCollections(
        @Query("page") page: Int? = null,
        @Query("per_page") perPage: Int? = null
    ): Response<CollectionResponse>

    @GET("curated")
    suspend fun getCurated(
        @Query("page") page: Int? = null,
        @Query("per_page") perPage: Int? = null
    ): Response<CuratedResponse>

    @GET("collections/{id}")
    suspend fun getWallpaper(
        @Path("id") id: Int,
        @Query("type") type: String = "photos",
        @Query("page") page: Int? = null,
        @Query("per_page") perPage: Int? = null
    ): Response<WallpaperResponse>
}