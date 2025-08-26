package com.android.musium.component.fragment

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.net.toUri
import com.android.musium.R
import com.android.musium.databinding.BottomLayoutPlaylistBinding
import com.android.musium.model.music.Playlist
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class PlaylistBottomLayoutFragment(private val playlist: Playlist) : BottomSheetDialogFragment() {
    private lateinit var binding: BottomLayoutPlaylistBinding
    var actionListener: PlaylistActionListener? = null

    interface PlaylistActionListener {
        fun onEdit(playlist: Playlist)
        fun onPin(playlist: Playlist)
        fun onDelete(playlist: Playlist)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = BottomLayoutPlaylistBinding.inflate(inflater, container, false)
        return binding.root
    }

    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val uri = this.playlist.image.toUri()
        uri.let {
            Glide.with(requireContext())
                .load(it)
                .placeholder(R.drawable.ic_playlist)
                .into(binding.imgPlaylist)
        }

        binding.tvPlaylistTitle.text = playlist.title

        binding.btnEditPlaylist.setOnClickListener {
            actionListener?.onEdit(playlist)
            dismiss()
        }

        if (playlist.isPinned) {
            binding.tvPin.text = "Unpin playlist"
            binding.icPin.setImageResource(R.drawable.ic_unpin)
        } else {
            binding.tvPin.text = "Pin playlist"
            binding.icPin.setImageResource(R.drawable.ic_pin)
        }

        binding.btnPinPlaylist.setOnClickListener {
            actionListener?.onPin(playlist)
            dismiss()
        }
        binding.btnDeletePlaylist.setOnClickListener {
            actionListener?.onDelete(playlist)
            dismiss()
        }
    }

}

