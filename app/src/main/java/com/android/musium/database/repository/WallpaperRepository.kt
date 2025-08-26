package com.android.musium.database.repository

import androidx.lifecycle.LiveData
import com.android.musium.database.dao.WallpaperDAO
import com.android.musium.model.wallpaper.Photo

class WallpaperRepository(private val wallpaperDAO: WallpaperDAO) {
    val allFavoriteWallpaper: LiveData<List<Photo>> = wallpaperDAO.getAllFavoriteWallpapers()
    suspend fun insert(photo: Photo){
        wallpaperDAO.insert(photo)
    }
    suspend fun update(photo: Photo){
        wallpaperDAO.update(photo)
    }
    suspend fun delete(photo: Photo){
        wallpaperDAO.delete(photo)
    }

    suspend fun isFavorite(id: Int): Boolean {
        return wallpaperDAO.getFavoriteById(id) != null
    }

    suspend fun getAllFavoriteIds(): List<Int> {
        return wallpaperDAO.getAllFavoriteIds()
    }

}