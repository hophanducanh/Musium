package com.android.musium.broadcast

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.android.musium.model.music.Song

class MusicBroadcastReceiver(
    private val onStatusUpdate: (song: Song, isPlaying: Boolean) -> Unit,
) : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == "com.musium.STATUS_UPDATE") {
            val song = intent.getSerializableExtra("song") as? Song ?: return
            val isPlaying = intent.getBooleanExtra("isPlaying", false)
            onStatusUpdate.invoke(song, isPlaying)
        }
    }
}

