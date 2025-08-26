package com.android.musium.component.activity

import android.annotation.SuppressLint
import android.content.*
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.ui.setupWithNavController
import com.android.musium.R
import com.android.musium.broadcast.MusicBroadcastReceiver
import com.android.musium.databinding.ActivityHomeBinding
import com.android.musium.service.MusicPlayerService
import com.android.musium.viewModel.MusicViewModel
import com.android.musium.viewModel.WallpaperViewModel
import com.bumptech.glide.Glide
import com.google.android.material.bottomnavigation.BottomNavigationView

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private val wallpaperViewModel: WallpaperViewModel by viewModels()
    private val musicViewModel: MusicViewModel by viewModels()
    private lateinit var musicService: MusicPlayerService
    private var isServiceBound = false

    private lateinit var musicReceiver: MusicBroadcastReceiver

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as MusicPlayerService.MusicBinder
            musicService = binder.getService()
            isServiceBound = true
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isServiceBound = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        bindService(
            Intent(this, MusicPlayerService::class.java),
            serviceConnection,
            BIND_AUTO_CREATE
        )

        registerBroadcastReceiver()
        setupMiniPlayerControls()
        setUpBottomNavigation()

        binding.miniPlayerLayout.visibility = View.GONE
        wallpaperViewModel.fetchInitialWallpaper()
        musicViewModel.isPlaying.observe(this) { isPlaying ->
            val iconRes = if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
            binding.btnPause.setImageResource(iconRes)

        }
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    private fun registerBroadcastReceiver() {
        musicReceiver = MusicBroadcastReceiver { song, isPlaying ->
            binding.miniPlayerLayout.visibility = View.VISIBLE

            binding.tvSongName.text = song.name
            binding.tvSingerName.text = song.singer
            Glide.with(this)
                .load(song.img)
                .placeholder(R.drawable.ic_song)
                .into(binding.imgSong)
            musicViewModel.updateCurrentPlayingStatus(song, isPlaying)
        }

        val filter = IntentFilter("com.musium.STATUS_UPDATE")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(musicReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(musicReceiver, filter)
        }
    }

    private fun setupMiniPlayerControls() {
        binding.btnPause.setOnClickListener {
            if (isServiceBound) {
                if (musicService.isPlaying()) musicService.pause()
                else musicService.play()
            }
        }
        binding.btnNext.setOnClickListener {
            if (isServiceBound) musicService.next()
        }
        binding.btnPrevious.setOnClickListener {
            if (isServiceBound) musicService.prev()
        }
    }

    private fun setUpBottomNavigation() {
        val navView: BottomNavigationView = binding.navView
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.fragment_container) as androidx.navigation.fragment.NavHostFragment
        val navController = navHostFragment.navController
        navView.setupWithNavController(navController)
        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.musicFragment, R.id.playlistFragment -> navView.menu.findItem(R.id.musicFragment)?.isChecked =
                    true

                R.id.wallpaperFragment, R.id.categoryFragment, R.id.categoryDetailFragment -> navView.menu.findItem(
                    R.id.wallpaperFragment
                )?.isChecked = true

                R.id.favoriteFragment -> navView.menu.findItem(R.id.favoriteFragment)?.isChecked =
                    true
            }
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        if (isServiceBound) {
            unbindService(serviceConnection)
            isServiceBound = false
        }
        unregisterReceiver(musicReceiver)
    }

    fun showMiniPlayer() {
        binding.miniPlayerLayout.visibility = View.VISIBLE
    }
}
