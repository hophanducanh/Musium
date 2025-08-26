package com.android.musium.model.wallpaper

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.android.musium.database.Converters
import java.io.Serializable

data class CuratedResponse(
    val next_page: String,
    val page: Int,
    val per_page: Int,
    val photos: List<Photo>,
    val total_results: Int
)

@Entity(tableName = "favorite_wallpaper_table")
data class Photo(
    @PrimaryKey
    val id: Int,
    val alt: String,
    val avg_color: String,
    val height: Int,
    var liked: Boolean,
    val photographer: String,
    val photographer_id: Long,
    val photographer_url: String,
    @TypeConverters(Converters::class)
    val src: Src,
    val url: String,
    val width: Int
): Serializable