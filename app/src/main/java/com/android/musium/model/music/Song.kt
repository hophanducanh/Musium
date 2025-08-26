package com.android.musium.model.music

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(
    tableName = "song_table",
    foreignKeys = [
        ForeignKey(
            entity = Playlist::class,
            parentColumns = ["id"],
            childColumns = ["playlist_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Song(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val img: String,
    val uri: String,
    val name: String,
    val singer: String,
    val duration: Long,
    @ColumnInfo(name = "playlist_id")
    val playlistId: Long,
    val isHided: Boolean = false,
    val isFavorite: Boolean = false
    ) : Serializable