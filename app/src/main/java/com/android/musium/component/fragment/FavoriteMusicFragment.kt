package com.android.musium.component.fragment

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.musium.adapter.SongAdapter
import com.android.musium.component.activity.HomeActivity
import com.android.musium.databinding.FragmentFavoriteMusicBinding
import com.android.musium.model.music.Song
import com.android.musium.service.MusicPlayerService
import com.android.musium.viewModel.MusicViewModel

class FavoriteMusicFragment : Fragment() {
    private var _binding: FragmentFavoriteMusicBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: SongAdapter
    private lateinit var musicViewModel: MusicViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentFavoriteMusicBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupAdapter()

        musicViewModel = ViewModelProvider(requireActivity())[MusicViewModel::class.java]
        musicViewModel.allFavoriteSong.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)

            if (list.isEmpty()) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.nestedScrollView.visibility = View.GONE
            } else {
                binding.tvEmpty.visibility = View.GONE
                binding.nestedScrollView.visibility = View.VISIBLE
            }
        }

        musicViewModel.currentPlayingSongId.observe(viewLifecycleOwner) {
            adapter.setCurrentPlayingSongId(it)
        }
    }

    private fun setupAdapter() {
        adapter = SongAdapter(requireContext())
        binding.rvListFavoriteSong.layoutManager = LinearLayoutManager(requireContext())
        binding.rvListFavoriteSong.adapter = adapter

        adapter.setOnItemClickListener { selectedSong ->
            val allSongs = adapter.getSongs()
            val index = allSongs.indexOfFirst { it.id == selectedSong.id }

            playSongs(allSongs, index, requireContext())
        }

        adapter.setOnBtnOptionClickListener { song ->
            showSongOptions(song)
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

            }

            override fun onHide(song: Song) {
            }

            override fun onRemove(song: Song) {
                musicViewModel.deleteSong(song)
            }
        }
        bottomSheet.show(parentFragmentManager, bottomSheet.tag)
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}