package com.android.musium.component.fragment

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.net.toUri
import com.android.musium.R
import com.android.musium.databinding.BottomLayoutSongBinding
import com.android.musium.model.music.Song
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class SongBottomLayoutFragment(private val song: Song) : BottomSheetDialogFragment() {
    private lateinit var binding: BottomLayoutSongBinding
    var actionListener: SongActionListener? = null

    interface SongActionListener {
        fun onEdit(song: Song)
        fun onAddToPlaylist(song: Song)
        fun onAddToFavorite(song: Song)
        fun onSetRingtone(song: Song)
        fun onHide(song: Song)
        fun onRemove(song: Song)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = BottomLayoutSongBinding.inflate(inflater, container, false)
        return binding.root
    }

    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val uri = try {
            this.song.img.toUri()
        } catch (e: Exception) {
            null
        }

        uri?.let {
            Glide.with(requireContext())
                .load(it)
                .placeholder(R.drawable.ic_song)
                .into(binding.imgSong)
        }

        binding.tvSongName.text = song.name
        binding.tvSingerName.text = song.singer
        binding.btnEditPlaylist.setOnClickListener {
            actionListener?.onEdit(song)
            dismiss()
        }
        binding.btnAddToPlaylist.setOnClickListener {
            actionListener?.onAddToPlaylist(song)
            dismiss()
        }

        if (song.isFavorite) {
            binding.tvFavorite.text = "Remove from favorite"
        } else {
            binding.tvFavorite.text = "Add to favorite"
        }

        binding.btnAddToFavorite.setOnClickListener {
            actionListener?.onAddToFavorite(song)
            dismiss()
        }
        binding.btnSetRingtone.setOnClickListener {
            actionListener?.onSetRingtone(song)
            dismiss()
        }
        binding.btnHideSong.setOnClickListener {
            actionListener?.onHide(song)
            dismiss()
        }
        binding.btnRemoveSong.setOnClickListener {
            actionListener?.onRemove(song)
            dismiss()
        }
    }

}

