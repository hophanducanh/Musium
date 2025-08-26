package com.android.musium.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.android.musium.R
import com.android.musium.databinding.ItemCategoryBinding
import com.android.musium.model.wallpaper.Collection
import com.android.musium.model.wallpaper.Photo
import com.bumptech.glide.Glide

class CategoryAdapter(private val context: Context, private var list: MutableList<Collection>) :
    ListAdapter<Collection, CategoryAdapter.ViewHolder>(CategoryDiffCallback) {

    private var itemClickListener: ((Photo) -> Unit)? = null

    fun setOnClickListener(listen: (Photo) -> Unit) {
        itemClickListener = listen
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding = ItemCategoryBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val category = list[position]
        holder.binding.tvCategoryTitle.text = category.title

        Glide.with(context)
            .load(R.drawable.img_playlist_example)
            .placeholder(R.drawable.img_playlist_example)
            .into(holder.binding.mainImg)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    inner class ViewHolder(val binding: ItemCategoryBinding) : RecyclerView.ViewHolder(binding.root)

    object CategoryDiffCallback : DiffUtil.ItemCallback<Collection>() {
        override fun areItemsTheSame(
            oldItem: Collection,
            newItem: Collection
        ): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: Collection,
            newItem: Collection
        ): Boolean {
            return oldItem == newItem
        }
    }
}