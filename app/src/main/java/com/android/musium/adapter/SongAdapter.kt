package com.android.musium.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.android.musium.R
import com.android.musium.databinding.ItemSongBinding
import com.android.musium.model.music.Song
import com.bumptech.glide.Glide

class SongAdapter(
    private val context: Context,
) : ListAdapter<Song, SongAdapter.ViewHolder>(songDiffUtil) {

    private var itemClickListener: ((Song) -> Unit)? = null
    private var btnOptionClickListener: ((Song) -> Unit)? = null

    private var currentPlayingSongId: Int? = null
    fun setOnItemClickListener(listener: (Song) -> Unit) {
        itemClickListener = listener
    }

    fun setOnBtnOptionClickListener(listener: (Song) -> Unit) {
        btnOptionClickListener = listener
    }

    inner class ViewHolder(val binding: ItemSongBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSongBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }


    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val song = getItem(position)
        val binding = holder.binding

        binding.tvSongName.text = song.name
        binding.tvSingerName.text = song.singer

        val isPlaying = song.id == currentPlayingSongId
        if (isPlaying) {
            binding.tvSongName.setTextColor(ContextCompat.getColor(context, R.color.colorPrimary))
            binding.icPlayMusic.visibility = View.VISIBLE
        } else {
            binding.tvSongName.setTextColor(ContextCompat.getColor(context, R.color.white))
            binding.icPlayMusic.visibility = View.GONE
        }

        val isFavorite = song.isFavorite
        if (isFavorite) {
            binding.icFavorite.visibility = View.VISIBLE
        } else {
            binding.icFavorite.visibility = View.GONE
        }

        Glide.with(context)
            .load(song.uri)
            .placeholder(R.drawable.ic_song)
            .into(binding.imgSong)

        binding.root.setOnClickListener {
            itemClickListener?.invoke(song)
        }

        binding.btnOption.setOnClickListener {
            btnOptionClickListener?.invoke(song)
        }
    }

    fun getSongs(): List<Song> = currentList

    fun setCurrentPlayingSongId(songId: Int?) {
        val oldId = currentPlayingSongId
        currentPlayingSongId = songId

        val oldIndex = currentList.indexOfFirst { it.id == oldId }
        val newIndex = currentList.indexOfFirst { it.id == songId }

        if (oldIndex != -1) {
            notifyItemChanged(oldIndex)
        }
        if (newIndex != -1) {
            notifyItemChanged(newIndex)
        }
    }

    companion object {
        val songDiffUtil = object  : DiffUtil.ItemCallback<Song>(){
            override fun areItemsTheSame(
                oldItem: Song,
                newItem: Song
            ): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(
                oldItem: Song,
                newItem: Song
            ): Boolean {
                return oldItem == newItem
            }

        }
    }

}
