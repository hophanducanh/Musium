package com.android.musium.adapter

import android.content.Context
import android.graphics.drawable.Drawable
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.android.musium.R
import com.android.musium.databinding.ItemLoadingBinding
import com.android.musium.databinding.ItemWallpaperBinding
import com.android.musium.model.wallpaper.Photo
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target

private const val VIEW_TYPE_ITEM = 0
private const val VIEW_TYPE_LOADING = 1

class WallpaperAdapter(private val context: Context) :
    ListAdapter<Photo, RecyclerView.ViewHolder>(WallpaperDiffCallback) {

    private var itemClickListener: ((Photo) -> Unit)? = null
    private var btnFavoriteListener: ((Photo) -> Unit)? = null

    fun setOnClickListener(listen: (Photo) -> Unit) {
        itemClickListener = listen
    }
    fun setOnClickBtnFavorite(listen: (Photo) -> Unit){
        btnFavoriteListener = listen
    }
    override fun getItemViewType(position: Int): Int {
        val item = getItem(position)
        return when {
            item == null -> VIEW_TYPE_LOADING
            else -> VIEW_TYPE_ITEM
        }
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_ITEM) {
            val binding =
                ItemWallpaperBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            ItemViewHolder(binding)
        } else {
            val binding =
                ItemLoadingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            LoadingViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is ItemViewHolder) {
            val wallpaper = getItem(position)
            wallpaper?.let { holder.bind(it) }
        }
    }

    inner class ItemViewHolder(private val binding: ItemWallpaperBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(wallpaper: Photo) {
            val ratio = "${wallpaper.width}:${wallpaper.height}"
            (binding.wallpaper.layoutParams as ConstraintLayout.LayoutParams).dimensionRatio = ratio

            binding.btnFavorite.visibility = View.GONE


            Glide.with(context)
                .load(wallpaper.src.large)
                .placeholder(R.drawable.placeholder_background)
                .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                .skipMemoryCache(false)
                .listener(object : RequestListener<Drawable> {
                    override fun onLoadFailed(
                        e: GlideException?,
                        model: Any?,
                        target: Target<Drawable?>,
                        isFirstResource: Boolean
                    ): Boolean {
                        return false
                    }

                    override fun onResourceReady(
                        resource: Drawable,
                        model: Any,
                        target: Target<Drawable?>?,
                        dataSource: DataSource,
                        isFirstResource: Boolean
                    ): Boolean {
                        binding.btnFavorite.visibility = View.VISIBLE
                        return false
                    }
                })
                .into(binding.wallpaper)

            binding.root.setOnClickListener {
                itemClickListener?.invoke(wallpaper)
            }

            binding.btnFavorite.isSelected = wallpaper.liked

            binding.btnFavorite.setOnClickListener {
                btnFavoriteListener?.invoke(wallpaper)
            }
        }
    }

    inner class LoadingViewHolder(binding: ItemLoadingBinding) :
        RecyclerView.ViewHolder(binding.root)

    companion object {
        val WallpaperDiffCallback = object : DiffUtil.ItemCallback<Photo>() {

            override fun areItemsTheSame(
                oldItem: Photo,
                newItem: Photo
            ): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(
                oldItem: Photo,
                newItem: Photo
            ): Boolean {
                return oldItem == newItem
            }
        }
    }
}