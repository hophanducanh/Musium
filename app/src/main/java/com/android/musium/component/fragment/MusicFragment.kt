package com.android.musium.component.fragment

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.android.musium.R
import com.android.musium.adapter.PlaylistAdapter
import com.android.musium.component.activity.EditActivity
import com.android.musium.viewModel.MusicViewModel
import com.android.musium.databinding.FragmentMusicBinding
import com.android.musium.model.music.Playlist
import com.android.musium.model.music.PlaylistWithSongs
import java.util.Locale

class MusicFragment : Fragment() {
    private var _binding: FragmentMusicBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: PlaylistAdapter
    private lateinit var musicViewModel: MusicViewModel
    private var filterPlaylist: MutableList<PlaylistWithSongs> = mutableListOf()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMusicBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupViewModel()
        setupAdapter()
        setupListeners()
    }

    private fun setupViewModel() {
        musicViewModel = ViewModelProvider(requireActivity())[MusicViewModel::class.java]

        musicViewModel.allPinnedPlaylist.observe(viewLifecycleOwner) { list ->
            val sortedList = list.sortedWith(
                compareByDescending<PlaylistWithSongs> { it.playlist.isPinned }
                    .thenBy { it.playlist.pinnedAt ?: Long.MAX_VALUE }
            )
            filterPlaylist = sortedList.toMutableList()
            adapter.updateList(filterPlaylist)
        }

        musicViewModel.currentPlayingPlaylistId.observe(viewLifecycleOwner) {
            adapter.setCurrentPlayingPlaylistId(it)
        }
    }

    private fun setupAdapter() {
        adapter = PlaylistAdapter(requireContext(), mutableListOf())
        binding.rvPlaylist.adapter = adapter

        adapter.setOnItemClickListener { playlist ->
            openPlaylistFragment(playlist)
        }

        adapter.setOnLongClickListener { playlist ->
            showPlaylistOptions(playlist)
        }
    }

    private fun setupListeners() {
        binding.btnAddPlaylist.setOnClickListener {
            startActivity(Intent(requireContext(), EditActivity::class.java))
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                filterSearch(s.toString())
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun filterSearch(text: String) {
        val filtered = filterPlaylist.filter {
            it.playlist.title.lowercase(Locale.ROOT).contains(text.lowercase(Locale.ROOT))
        }
        adapter.updateList(filtered)
    }

    private fun openPlaylistFragment(playlist: Playlist) {
        val bundle = Bundle().apply {
            putSerializable("playlistData", playlist)
        }
        findNavController().navigate(R.id.action_musicFragment_to_playlistFragment, bundle)
    }

    private fun showPlaylistOptions(playlist: Playlist) {
        val bottomSheet = PlaylistBottomLayoutFragment(playlist)
        bottomSheet.actionListener = object : PlaylistBottomLayoutFragment.PlaylistActionListener {
            override fun onEdit(playlist: Playlist) {}
            override fun onPin(playlist: Playlist) {
                musicViewModel.pinPlaylist(playlist)
            }

            override fun onDelete(playlist: Playlist) {
                musicViewModel.deletePlaylist(playlist)
            }
        }
        bottomSheet.show(parentFragmentManager, bottomSheet.tag)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}