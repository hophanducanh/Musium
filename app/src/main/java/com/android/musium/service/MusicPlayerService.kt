package com.android.musium.service

import android.content.Intent
import android.media.MediaPlayer
import android.os.Binder
import android.os.Bundle
import android.os.IBinder
import android.support.v4.media.MediaBrowserCompat
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.MediaMetadataCompat.METADATA_KEY_ARTIST
import android.support.v4.media.MediaMetadataCompat.METADATA_KEY_DURATION
import android.support.v4.media.MediaMetadataCompat.METADATA_KEY_TITLE
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import android.support.v4.media.session.PlaybackStateCompat.ACTION_PAUSE
import android.support.v4.media.session.PlaybackStateCompat.ACTION_PLAY
import android.support.v4.media.session.PlaybackStateCompat.ACTION_PLAY_PAUSE
import android.support.v4.media.session.PlaybackStateCompat.ACTION_SEEK_TO
import android.support.v4.media.session.PlaybackStateCompat.ACTION_SKIP_TO_NEXT
import android.support.v4.media.session.PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS
import android.support.v4.media.session.PlaybackStateCompat.STATE_PAUSED
import android.support.v4.media.session.PlaybackStateCompat.STATE_PLAYING
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import androidx.media.MediaBrowserServiceCompat
import com.android.musium.Constants
import com.android.musium.R
import com.android.musium.model.music.Song


@Suppress("DEPRECATION")
class MusicPlayerService : MediaBrowserServiceCompat() {

    private lateinit var mediaSession: MediaSessionCompat
    private lateinit var mediaPlayer: MediaPlayer
    private var songList: List<Song> = listOf()
    private var currentIndex = 0
    private val binder = MusicBinder()

    inner class MusicBinder : Binder() {
        fun getService(): MusicPlayerService = this@MusicPlayerService
    }

    override fun onCreate() {
        super.onCreate()
        mediaSession = MediaSessionCompat(this, "MusicService").apply {
            setFlags(MediaSessionCompat.FLAG_HANDLES_MEDIA_BUTTONS or MediaSessionCompat.FLAG_HANDLES_TRANSPORT_CONTROLS)
            setCallback(mediaSessionCallback)
            setSessionToken(sessionToken)
        }
    }

    private val mediaSessionCallback = object : MediaSessionCompat.Callback() {
        override fun onPlay() {
            super.onPlay()
            play()
        }

        override fun onPause() {
            super.onPause()
            pause()
        }

        override fun onSkipToPrevious() {
            super.onSkipToPrevious()
            prev()
        }

        override fun onSkipToNext() {
            super.onSkipToNext()
            next()
        }

        override fun onSeekTo(pos: Long) {
            super.onSeekTo(pos)
            mediaPlayer.seekTo(pos.toInt())
            val currentState = if (mediaPlayer.isPlaying) STATE_PLAYING else STATE_PAUSED

            val playbackState = PlaybackStateCompat.Builder()
                .setState(currentState, pos, 1f)
                .setActions(mediaSession.controller.playbackState.actions)
                .build()
            mediaSession.setPlaybackState(playbackState)
        }
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.hasExtra("playlist") == true) {
            songList = intent.getSerializableExtra("playlist") as List<Song>
            currentIndex = intent.getIntExtra("index", 0)
            playSong()
        }
        return START_NOT_STICKY
    }

    private fun playSong() {
        stopCurrent()
        val song = songList.getOrNull(currentIndex) ?: return

        mediaPlayer = MediaPlayer().apply {
            setDataSource(applicationContext, song.uri.toUri())
            setOnPreparedListener {
                start()
                sendStatusBroadcast()
                updateNotificationAndSession(song, true)
                mediaSession.isActive = true
                Log.d("MusicService", "SESSION ACTIVE: playSong()")
            }
            setOnCompletionListener {
                next()
            }
            prepareAsync()
        }
    }

    private fun stopCurrent() {
        if (::mediaPlayer.isInitialized) {
            mediaPlayer.reset()
        } else {
            mediaPlayer = MediaPlayer()
        }
        val playbackState = PlaybackStateCompat.Builder()
            .setState(PlaybackStateCompat.STATE_STOPPED, 0, 1f)
            .setActions(0)
            .build()
        mediaSession.setPlaybackState(playbackState)
        Log.d("MusicService", "Playback state set to STOPPED in stopCurrent()")
    }

    fun play() {
        if (!mediaPlayer.isPlaying) {
            mediaPlayer.start()
            sendStatusBroadcast()
            updateNotificationAndSession(getCurrentSong(), true)
            mediaSession.isActive = true
            Log.d("MusicService", "SESSION ACTIVE: play()")
        }
    }

    fun pause() {
        if (mediaPlayer.isPlaying) {
            mediaPlayer.pause()
            sendStatusBroadcast()
            updateNotificationAndSession(getCurrentSong(), false)
            Log.d("MusicService", "SESSION REMAINS ACTIVE, state changed to PAUSED")
        }
    }

    fun next() {
        currentIndex = (currentIndex + 1) % songList.size
        playSong()
        sendStatusBroadcast()
    }

    fun prev() {
        currentIndex = if (currentIndex - 1 < 0) songList.size - 1 else currentIndex - 1
        playSong()
        sendStatusBroadcast()
    }

    fun isPlaying(): Boolean = ::mediaPlayer.isInitialized && mediaPlayer.isPlaying
    fun getCurrentSong(): Song? = songList.getOrNull(currentIndex)

    private fun sendStatusBroadcast() {
        val intent = Intent("com.musium.STATUS_UPDATE")
            .apply {
                putExtra("song", getCurrentSong())
                putExtra("isPlaying", isPlaying())
                setPackage(packageName)
            }
        sendBroadcast(intent)
    }

    private fun updateNotificationAndSession(song: Song?, isPlaying: Boolean) {
        if (song == null) return

        val metadata = MediaMetadataCompat.Builder()
            .putString(METADATA_KEY_TITLE, song.name)
            .putString(METADATA_KEY_ARTIST, song.singer)
            .putLong(METADATA_KEY_DURATION, song.duration)
            .build()
        mediaSession.setMetadata(metadata)

        val state =
            if (isPlaying) STATE_PLAYING else STATE_PAUSED
        val playbackState = PlaybackStateCompat.Builder()
            .setState(state, mediaPlayer.currentPosition.toLong(), 1f)
            .setActions(
                ACTION_PLAY or ACTION_PAUSE or ACTION_PLAY_PAUSE or ACTION_SKIP_TO_NEXT or ACTION_SKIP_TO_PREVIOUS or ACTION_SEEK_TO
            )
            .build()
        mediaSession.setPlaybackState(playbackState)

        val notification = NotificationCompat.Builder(this, Constants.NOTIFICATION_CHANNEL_ID)
            .setContentTitle(song.name)
            .setContentText(song.singer)
            .setSmallIcon(R.drawable.ic_app)
            .setStyle(
                androidx.media.app.NotificationCompat.MediaStyle()
                    .setMediaSession(mediaSession.sessionToken)
                    .setShowActionsInCompactView(0, 1, 2)
            )
            .build()

        startForeground(1, notification)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::mediaPlayer.isInitialized) {
            mediaPlayer.release()
        }
        mediaSession.isActive = false
        Log.d("MusicService", "SESSION INACTIVE: onDestroy()")
        mediaSession.release()
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        if (::mediaPlayer.isInitialized && mediaPlayer.isPlaying) {
            mediaPlayer.stop()
            mediaPlayer.release()
        }
        stopSelf()
    }

    override fun onGetRoot(
        clientPackageName: String,
        clientUid: Int,
        rootHints: Bundle?
    ): BrowserRoot? {
        return BrowserRoot("media_root", null)
    }

    override fun onLoadChildren(
        parentId: String,
        result: Result<MutableList<MediaBrowserCompat.MediaItem>>
    ) {
        result.sendResult(null)
    }

}

