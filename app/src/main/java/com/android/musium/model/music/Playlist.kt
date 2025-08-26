package com.android.musium.model.music

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable


@Entity(tableName = "playlist_table")
data class Playlist(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val image: String,
    val title: String,
    val description: String,
    val isPinned: Boolean = false,
    val pinnedAt: Long? = null
) : Serializable