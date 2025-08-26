package com.android.musium.viewModel

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.android.musium.api.ApiClient
import com.android.musium.database.DatabaseManager
import com.android.musium.database.repository.WallpaperRepository
import com.android.musium.model.wallpaper.Photo
import kotlinx.coroutines.launch

class WallpaperViewModel(application: Application) : AndroidViewModel(application) {

    private val wallpaperRepository: WallpaperRepository
    val allFavoriteWallpaper: LiveData<List<Photo>>

    private val _photos = MutableLiveData<List<Photo>>()
    val photos: LiveData<List<Photo>> = _photos

    private val _isLoadingMore = MutableLiveData<Boolean>()
    val isLoadingMore: LiveData<Boolean> = _isLoadingMore

    private val _wallpaperBitmap = MutableLiveData<Bitmap?>()
    val wallpaperBitmap: LiveData<Bitmap?> get() = _wallpaperBitmap

    private var currentPage = 1
    private val perPage = 15
    private var isLoading = false
    private var isLastPage = false

    init {
        val wallpaperDAO = DatabaseManager.getDatabase(application).wallpaperDAO()
        wallpaperRepository = WallpaperRepository(wallpaperDAO)
        allFavoriteWallpaper = wallpaperRepository.allFavoriteWallpaper
        fetchInitialWallpaper()
    }

    fun setWallpaperBitmap(bitmap: Bitmap?) {
        _wallpaperBitmap.value = bitmap
    }

    fun fetchInitialWallpaper() {
        if (_photos.value.isNullOrEmpty()) {
            fetchAndCombineData()
        }
    }

    fun fetchNextPage() {
        if (isLoading || isLastPage) return
        currentPage++
        fetchAndCombineData()
    }

    fun onFavoriteClicked(photo: Photo) {
        viewModelScope.launch {
            val isCurrentlyFavorite = wallpaperRepository.isFavorite(photo.id)
            if (isCurrentlyFavorite) {
                wallpaperRepository.delete(photo)
            } else {
                val updatedPhoto = photo.copy(liked = true)
                wallpaperRepository.insert(updatedPhoto)
            }
            updatePhotoStateInList(photo.id, !isCurrentlyFavorite)
        }
    }

    private fun fetchAndCombineData() {
        if (isLoading || isLastPage) return
        isLoading = true
        if (currentPage > 1) {
            _isLoadingMore.value = true
        }

        viewModelScope.launch {
            try {
                val favoriteIds = wallpaperRepository.getAllFavoriteIds().toSet()

                val response = ApiClient.api.getCurated(currentPage, perPage)
                if (response.isSuccessful) {
                    val apiPhotos = response.body()?.photos
                    if (!apiPhotos.isNullOrEmpty()) {
                        val combinedList = apiPhotos.map { apiPhoto ->
                            apiPhoto.copy(liked = favoriteIds.contains(apiPhoto.id))
                        }

                        val currentList = _photos.value ?: emptyList()
                        _photos.value = currentList + combinedList
                    } else {
                        isLastPage = true
                    }
                }
            } catch (e: Exception) {
                Log.e("WallpaperViewModel", "API call failed", e)
            } finally {
                isLoading = false
                _isLoadingMore.value = false
            }
        }
    }

    private fun updatePhotoStateInList(photoId: Int, isLiked: Boolean) {
        val currentList = _photos.value?.toMutableList() ?: return
        val index = currentList.indexOfFirst { it.id == photoId }
        if (index != -1) {
            val updatedPhoto = currentList[index].copy(liked = isLiked)
            currentList[index] = updatedPhoto
            _photos.value = currentList
        }
    }

    fun refreshFavoriteStatus() {
        viewModelScope.launch {
            val currentList = _photos.value ?: return@launch
            if (currentList.isEmpty()) return@launch
            val favoriteIds = wallpaperRepository.getAllFavoriteIds().toSet()
            val updatedList = currentList.map { photo ->
                photo.copy(liked = favoriteIds.contains(photo.id))
            }
            _photos.value = updatedList
        }
    }
}