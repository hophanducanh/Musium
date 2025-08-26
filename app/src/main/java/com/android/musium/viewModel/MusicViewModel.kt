package com.android.musium.viewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.android.musium.database.DatabaseManager
import com.android.musium.database.repository.PlaylistRepository
import com.android.musium.database.repository.SongRepository
import com.android.musium.model.music.Playlist
import com.android.musium.model.music.PlaylistWithSongs
import com.android.musium.model.music.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MusicViewModel(application: Application) : AndroidViewModel(application) {

    val allPlaylist: LiveData<List<Playlist>>
    val allPinnedPlaylist: LiveData<List<PlaylistWithSongs>>
    val allFavoriteSong: LiveData<List<Song>>
    private val playlistRepository: PlaylistRepository
    private val songRepository: SongRepository

    private val _playlistWithSongs = MutableLiveData<PlaylistWithSongs>()

    private val _currentPlayingSongId = MutableLiveData<Int?>()
    val currentPlayingSongId: LiveData<Int?> get() = _currentPlayingSongId

    private val _currentPlayingPlaylistId = MutableLiveData<Int?>()
    val currentPlayingPlaylistId: LiveData<Int?> get() = _currentPlayingPlaylistId

    private val _isPlaying = MutableLiveData<Boolean>()
    val isPlaying: LiveData<Boolean> get() = _isPlaying

    init {
        val db = DatabaseManager.Companion.getDatabase(application)
        playlistRepository = PlaylistRepository(db.playlistDAO())
        allPlaylist = playlistRepository.allPlaylist
        allPinnedPlaylist = playlistRepository.allPinnedPlaylist
        songRepository = SongRepository(db.songDAO())
        allFavoriteSong = songRepository.allFavoriteSongs
    }

    fun insertPlaylist(playlist: Playlist) = viewModelScope.launch(Dispatchers.IO) {
        playlistRepository.insert(playlist)
    }

    fun deletePlaylist(playlist: Playlist) = viewModelScope.launch(Dispatchers.IO) {
        playlistRepository.delete(playlist)
    }

    fun updatePlaylist(playlist: Playlist) = viewModelScope.launch(Dispatchers.IO) {
        playlistRepository.update(playlist)
    }

    fun pinPlaylist(playlist: Playlist) {
        val newStatus = !playlist.isPinned
        val newPinnedAt = if (newStatus) System.currentTimeMillis() else null

        val updatedPlaylist = playlist.copy(
            isPinned = newStatus,
            pinnedAt = newPinnedAt
        )
        updatePlaylist(updatedPlaylist)
    }

    fun loadPlaylistWithSongs(playlistId: Int) = viewModelScope.launch(Dispatchers.IO) {
        val data = playlistRepository.getPlaylistWithSongs(playlistId)
        _playlistWithSongs.postValue(data)
    }


    fun insertSong(song: Song) = viewModelScope.launch(Dispatchers.IO) {
        songRepository.insert(song)
    }

    fun updateSong(song: Song) = viewModelScope.launch(Dispatchers.IO) {
        songRepository.update(song)
    }

    fun deleteSong(song: Song) = viewModelScope.launch(Dispatchers.IO) {
        songRepository.delete(song)
    }

    fun getSongsByPlaylist(playlistId: Int): LiveData<List<Song>> {
        return songRepository.getSongsByPlaylist(playlistId)
    }

    fun favoriteSong(song: Song) {
        val updatedSong = song.copy(isFavorite = !song.isFavorite)
        updateSong(updatedSong)
    }

    fun updateCurrentPlayingStatus(song: Song, playing: Boolean) {
        _currentPlayingSongId.postValue(song.id)
        _currentPlayingPlaylistId.postValue(song.playlistId.toInt())
        _isPlaying.postValue(playing)
    }
}