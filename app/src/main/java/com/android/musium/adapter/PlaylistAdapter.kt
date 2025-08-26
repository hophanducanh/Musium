package com.android.musium.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.recyclerview.widget.RecyclerView
import com.android.musium.R
import com.android.musium.databinding.ItemPlaylistBinding
import com.android.musium.model.music.Playlist
import com.android.musium.model.music.PlaylistWithSongs
import com.bumptech.glide.Glide

class PlaylistAdapter(
    private val context: Context,
    private var list: MutableList<PlaylistWithSongs>
) : RecyclerView.Adapter<PlaylistAdapter.ViewHolder>() {

    private var currentPlayingPlaylistId: Int? = null

    fun setCurrentPlayingPlaylistId(id: Int?) {
        val oldPlaylistId = currentPlayingPlaylistId
        currentPlayingPlaylistId = id

        val oldIndex = list.indexOfFirst { it.playlist.id == oldPlaylistId }
        val newIndex = list.indexOfFirst { it.playlist.id == id }
        if (oldIndex != -1) {
            notifyItemChanged(oldIndex)
        }
        if (newIndex != -1) {
            notifyItemChanged(newIndex)
        }
    }

    private var clickListener: ((Playlist) -> Unit)? = null
    private var longClickListener: ((Playlist) -> Unit)? = null

    fun setOnItemClickListener(listener: (Playlist) -> Unit) {
        this.clickListener = listener
    }

    fun setOnLongClickListener(listener: (Playlist) -> Unit) {
        this.longClickListener = listener
    }

    inner class ViewHolder(val binding: ItemPlaylistBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding =
            ItemPlaylistBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        with(holder) {
            with(list[position]) {
                binding.tvPlaylistTitle.text = this.playlist.title

                val isPlaying = playlist.id == currentPlayingPlaylistId
                holder.binding.tvPlaylistTitle.setTextColor(
                    ContextCompat.getColor(
                        context,
                        if (isPlaying) R.color.colorPrimary else R.color.white
                    )
                )
                binding.tvPlaylistSongs.text =
                    "${this.songs.size} song${if (this.songs.size > 1) "s" else ""}"
                binding.icPin.visibility = if (this.playlist.isPinned) View.VISIBLE else View.GONE

                val uri = try {
                    this.playlist.image.toUri()
                } catch (e: Exception) {
                    null
                }

                uri?.let {
                    Log.d("PlaylistAdapter", "Loading image from URI: $it")
                    Glide.with(itemView.context)
                        .load(it)
                        .placeholder(R.drawable.ic_playlist)
                        .into(binding.imgPlaylist)
                }

                binding.root.setOnClickListener {
                    binding.root.animateClick {
                        clickListener?.invoke(this.playlist)
                    }
                }

                binding.root.setOnLongClickListener {
                    binding.root.animateClick {
                        longClickListener?.invoke(this.playlist)
                    }
                    true
                }
            }
        }
    }

    private fun View.animateClick(onAction: () -> Unit) {
        this.animate()
            .scaleX(0.95f)
            .scaleY(0.95f)
            .setDuration(100)
            .withEndAction {
                this.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(100)
                    .start()
                onAction()
            }
            .start()
    }

    override fun getItemCount(): Int {
        return list.size
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(newList: List<PlaylistWithSongs>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }
}