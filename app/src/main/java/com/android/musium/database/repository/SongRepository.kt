package com.android.musium.database.repository

import androidx.lifecycle.LiveData
import com.android.musium.database.dao.SongDAO
import com.android.musium.model.music.Song

class SongRepository(private val songDAO: SongDAO) {

    val allFavoriteSongs: LiveData<List<Song>> = songDAO.getAllFavoriteSongs()

    fun getSongsByPlaylist(playlistId: Int): LiveData<List<Song>> {
        return songDAO.getSongsByPlaylist(playlistId)
    }

    suspend fun insert(song: Song) {
        songDAO.insert(song)
    }

    suspend fun update(song: Song) {
        songDAO.update(song)
    }

    suspend fun delete(song: Song) {
        songDAO.delete(song)
    }
}