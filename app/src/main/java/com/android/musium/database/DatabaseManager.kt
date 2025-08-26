package com.android.musium.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.android.musium.database.dao.PlaylistDAO
import com.android.musium.database.dao.SongDAO
import com.android.musium.database.dao.WallpaperDAO
import com.android.musium.model.music.Playlist
import com.android.musium.model.music.Song
import com.android.musium.model.wallpaper.Photo

@Database(
    entities = [Playlist::class, Song::class, Photo::class],
    version = 1,
    exportSchema = false
)

@TypeConverters(Converters::class)
abstract class DatabaseManager : RoomDatabase() {
    abstract fun playlistDAO(): PlaylistDAO
    abstract fun songDAO(): SongDAO
    abstract fun wallpaperDAO(): WallpaperDAO

    companion object {
        @Volatile
        private var INSTANCE: DatabaseManager? = null

        fun getDatabase(context: Context): DatabaseManager {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DatabaseManager::class.java,
                    "musium_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}