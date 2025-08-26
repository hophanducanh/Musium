package com.android.musium.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.android.musium.model.music.Playlist
import com.android.musium.model.music.PlaylistWithSongs

@Dao
interface PlaylistDAO {
    @Insert
    suspend fun insert(playlist: Playlist)

    @Update
    suspend fun update(playlist: Playlist)

    @Delete
    suspend fun delete(playlist: Playlist)

    @Query("SELECT * from playlist_table")
    fun getAllPlaylists(): LiveData<List<Playlist>>

    @Transaction
    @Query("SELECT * FROM playlist_table ORDER BY isPinned DESC, pinnedAt ASC")
    fun getAllPinnedPlaylists(): LiveData<List<PlaylistWithSongs>>
    @Transaction
    @Query("SELECT * FROM playlist_table WHERE id = :playlistId")
    suspend fun getPlaylistWithSongs(playlistId: Int): PlaylistWithSongs

}