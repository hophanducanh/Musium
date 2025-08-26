package com.android.musium.database.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.android.musium.model.music.Song

@Dao
interface SongDAO {

    @Insert
    suspend fun insert(song: Song)

    @Update
    suspend fun update(song: Song)

    @Delete
    suspend fun delete(song: Song)

    @Query("SELECT * FROM song_table WHERE playlist_id = :playlistId")
    fun getSongsByPlaylist(playlistId: Int): LiveData<List<Song>>

    @Query("SELECT * FROM song_table WHERE isFavorite = 1")
    fun getAllFavoriteSongs(): LiveData<List<Song>>
}