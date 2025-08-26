package com.android.musium.component.fragment

import android.annotation.SuppressLint
import android.app.Activity.RESULT_OK
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.musium.R
import com.android.musium.adapter.SongAdapter
import com.android.musium.component.activity.HomeActivity
import com.android.musium.databinding.FragmentPlaylistBinding
import com.android.musium.model.music.Playlist
import com.android.musium.model.music.Song
import com.android.musium.service.MusicPlayerService
import com.android.musium.viewModel.MusicViewModel
import com.bumptech.glide.Glide
import java.io.InputStream
import java.io.OutputStream

class PlaylistFragment : Fragment() {

    private lateinit var binding: FragmentPlaylistBinding
    private lateinit var adapter: SongAdapter
    private lateinit var musicViewModel: MusicViewModel
    private lateinit var playlist: Playlist

    private var ringtone: Uri? = null

    private val pickAudioLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                handleAudioSelection(result.data)
            }
        }

    private val requestWriteSettingsLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (Settings.System.canWrite(requireContext())) {
                ringtone?.let { uri ->
                    setRingtone(uri)
                }
            } else {
                Toast.makeText(requireContext(), "Permission was not granted.", Toast.LENGTH_SHORT)
                    .show()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentPlaylistBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        playlist = arguments?.getSerializable("playlistData") as Playlist

        setupViewModel()
        setupAdapter()
        setupUI()
        setupListeners()
    }

    @SuppressLint("SetTextI18n")
    private fun setupViewModel() {
        musicViewModel = ViewModelProvider(requireActivity())[MusicViewModel::class.java]

        musicViewModel.loadPlaylistWithSongs(playlist.id)

        musicViewModel.getSongsByPlaylist(playlist.id).observe(viewLifecycleOwner) { songs ->
            adapter.submitList(songs)
            binding.tvPlaylistSongs.text = "${songs.size} song${if (songs.size > 1) "s" else ""}"
            binding.btnPlay.visibility = if (songs.isNotEmpty()) View.VISIBLE else View.GONE
            binding.btnShuffle.visibility = if (songs.isNotEmpty()) View.VISIBLE else View.GONE
        }

        musicViewModel.currentPlayingSongId.observe(viewLifecycleOwner) {
            adapter.setCurrentPlayingSongId(it)
        }
    }

    private fun setupAdapter() {
        adapter = SongAdapter(requireContext())
        binding.rvSongs.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSongs.adapter = adapter

        adapter.setOnItemClickListener { selectedSong ->
            val allSongs = adapter.getSongs()
            val index = allSongs.indexOfFirst { it.id == selectedSong.id }

            playSongs(allSongs, index, requireContext())
        }

        adapter.setOnBtnOptionClickListener { song ->
            showSongOptions(song)
        }
    }

    private fun setupUI() {
        binding.tvPlaylistTitle.text = playlist.title
        binding.tvPlaylistDescription.text = playlist.description

        playlist.image.toUri().let {
            Log.d("PlaylistAdapter", "Loading image from URI: $it")
            Glide.with(requireContext())
                .load(it)
                .placeholder(R.drawable.ic_playlist)
                .into(binding.imgPlaylist)
        }
    }

    private fun setupListeners() {
        binding.btnAddSong.setOnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                type = "audio/*"
                putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                addCategory(Intent.CATEGORY_OPENABLE)
            }
            pickAudioLauncher.launch(Intent.createChooser(intent, "Select Audio"))
        }

        binding.btnBack.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        binding.btnOption.setOnClickListener {
            val bottomSheet = PlaylistBottomLayoutFragment(playlist)
            bottomSheet.show(parentFragmentManager, bottomSheet.tag)
        }

        binding.btnPlay.setOnClickListener {
            val allSongs = adapter.getSongs()
            playSongs(allSongs, 0, requireContext())
        }

        binding.btnShuffle.setOnClickListener {
            val allSongs = adapter.getSongs()
            if (allSongs.isNotEmpty()) {
                val shuffledList = allSongs.shuffled()
                playSongs(shuffledList, 0, requireContext())
            }
        }
    }

    private fun playSongs(
        songs: List<Song>,
        startIndex: Int = 0,
        context: Context,
        showMiniPlayer: Boolean = true
    ) {
        if (songs.isEmpty() || startIndex !in songs.indices) return

        val intent = Intent(context, MusicPlayerService::class.java).apply {
            putExtra("playlist", ArrayList(songs))
            putExtra("index", startIndex)
        }
        context.startService(intent)

        if (showMiniPlayer) {
            (context as? HomeActivity)?.showMiniPlayer()
        }
    }


    private fun handleAudioSelection(data: Intent?) {
        val clipData = data?.clipData
        val uriList = mutableListOf<Uri>()

        if (clipData != null) {
            for (i in 0 until clipData.itemCount) {
                uriList.add(clipData.getItemAt(i).uri)
            }
        } else {
            data?.data?.let { uriList.add(it) }
        }

        for (uri in uriList) {
            requireContext().contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            addSongToDatabase(uri)
        }
    }

    private fun addSongToDatabase(uri: Uri) {
        val retriever = MediaMetadataRetriever()
        retriever.setDataSource(requireContext(), uri)

        val title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
            ?: "Unknown Title"
        val artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
            ?: "Unknown Artist"

        val durationString = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
        val durationMillis = durationString?.toLongOrNull() ?: 0L

        val song = Song(
            name = title,
            singer = artist,
            img = "",
            duration = durationMillis,
            playlistId = playlist.id.toLong(),
            uri = uri.toString()
        )

        musicViewModel.insertSong(song)
        retriever.release()
    }

    private fun showSongOptions(song: Song) {
        val bottomSheet = SongBottomLayoutFragment(song)
        bottomSheet.actionListener = object : SongBottomLayoutFragment.SongActionListener {
            override fun onEdit(song: Song) {
            }

            override fun onAddToPlaylist(song: Song) {
            }

            override fun onAddToFavorite(song: Song) {
                musicViewModel.favoriteSong(song)
            }

            override fun onSetRingtone(song: Song) {
                setRingtoneAction(song)
            }

            override fun onHide(song: Song) {
            }

            override fun onRemove(song: Song) {
                musicViewModel.deleteSong(song)
            }
        }
        bottomSheet.show(parentFragmentManager, bottomSheet.tag)
    }

    private fun setRingtoneAction(song: Song) {
        val ringtoneUri = song.uri.toUri()
        if (Settings.System.canWrite(requireContext())) {
            setRingtone(ringtoneUri)
        } else {
            ringtone = ringtoneUri
            requestWriteSettingsPermission()
        }
    }

    private fun setRingtone(ringtoneUri: Uri) {
        try {
            val contentResolver = requireContext().contentResolver
            val inputStream: InputStream? = contentResolver.openInputStream(ringtoneUri)

            if (inputStream == null) {
                Toast.makeText(
                    requireContext(),
                    "Error: Failed to open stream for the song.",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            val filename = getDisplayName(requireContext(), ringtoneUri) ?: "Ringtone.mp3"

            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                put(MediaStore.MediaColumns.MIME_TYPE, "audio/mpeg")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_RINGTONES)
                put(MediaStore.Audio.Media.IS_RINGTONE, true)
                put(MediaStore.Audio.Media.IS_ALARM, true)
                put(MediaStore.Audio.Media.IS_NOTIFICATION, true)
                put(MediaStore.Audio.Media.IS_MUSIC, false)
            }

            val newUri = contentResolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values)
            if (newUri != null) {
                val outputStream: OutputStream? = contentResolver.openOutputStream(newUri)
                outputStream?.use { output ->
                    inputStream.copyTo(output)
                }

                RingtoneManager.setActualDefaultRingtoneUri(
                    requireContext(),
                    RingtoneManager.TYPE_RINGTONE,
                    newUri
                )
                Toast.makeText(requireContext(), "Ringtone set successfully", Toast.LENGTH_SHORT)
                    .show()
            } else {
                Toast.makeText(
                    requireContext(),
                    "Error: Failed to create new ringtone file.",
                    Toast.LENGTH_SHORT
                ).show()
            }

            inputStream.close()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Error: Failed to set ringtone", Toast.LENGTH_SHORT)
                .show()
        }
    }

    private fun getDisplayName(context: Context, uri: Uri): String? {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val columnIndex = cursor.getColumnIndex("_display_name")
                if (columnIndex != -1) {
                    return cursor.getString(columnIndex)
                }
            }
        }
        return null
    }

    private fun requestWriteSettingsPermission() {
        val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
            data = "package:${requireActivity().packageName}".toUri()
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        requestWriteSettingsLauncher.launch(intent)
        Toast.makeText(
            requireContext(),
            "Please grant permission to set ringtone",
            Toast.LENGTH_LONG
        ).show()
    }

}
