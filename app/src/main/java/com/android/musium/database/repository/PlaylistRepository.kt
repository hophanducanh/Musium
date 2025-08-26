package com.android.musium.database.repository

import androidx.lifecycle.LiveData
import com.android.musium.database.dao.PlaylistDAO
import com.android.musium.model.music.Playlist
import com.android.musium.model.music.PlaylistWithSongs

class PlaylistRepository(private val playlistDAO: PlaylistDAO) {
    val allPlaylist: LiveData<List<Playlist>> = playlistDAO.getAllPlaylists()
    val allPinnedPlaylist: LiveData<List<PlaylistWithSongs>> = playlistDAO.getAllPinnedPlaylists()
    suspend fun insert(playlist: Playlist) {
        playlistDAO.insert(playlist)
    }

    suspend fun update(playlist: Playlist) {
        playlistDAO.update(playlist)
    }

    suspend fun delete(playlist: Playlist) {
        playlistDAO.delete(playlist)
    }

    suspend fun getPlaylistWithSongs(playlistId: Int): PlaylistWithSongs {
        return playlistDAO.getPlaylistWithSongs(playlistId)
    }
}