package com.android.musium.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy.Companion.IGNORE
import androidx.room.Query
import androidx.room.Update
import com.android.musium.model.wallpaper.Photo

@Dao
interface WallpaperDAO {
    @Insert(onConflict = IGNORE)
    suspend fun insert(photo: Photo)

    @Delete
    suspend fun delete(photo: Photo)

    @Update
    suspend fun update(photo: Photo)

    @Query("SELECT * FROM favorite_wallpaper_table")
    fun getAllFavoriteWallpapers(): LiveData<List<Photo>>

    @Query("SELECT id FROM favorite_wallpaper_table")
    suspend fun getAllFavoriteIds(): List<Int>

    @Query("SELECT * FROM favorite_wallpaper_table WHERE id = :id")
    suspend fun getFavoriteById(id: Int): Photo?

}