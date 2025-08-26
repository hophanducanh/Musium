package com.android.musium.component.fragment

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.android.musium.adapter.WallpaperAdapter
import com.android.musium.component.activity.WallpaperDetailActivity
import com.android.musium.databinding.FragmentFavoriteWallpaperBinding
import com.android.musium.model.wallpaper.Photo
import com.android.musium.viewModel.WallpaperViewModel

class FavoriteWallpaperFragment : Fragment() {
    private var _binding : FragmentFavoriteWallpaperBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: WallpaperAdapter
    private lateinit var layoutManager: StaggeredGridLayoutManager

    private val wallpaperViewModel: WallpaperViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentFavoriteWallpaperBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUpAdapter()

        var currentList: List<Photo>

        wallpaperViewModel.allFavoriteWallpaper.observe(viewLifecycleOwner) { photos ->
            currentList = photos
            adapter.submitList(currentList.toList())

            if (currentList.isEmpty()) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.nestedScrollView.visibility = View.GONE
            } else {
                binding.tvEmpty.visibility = View.GONE
                binding.nestedScrollView.visibility = View.VISIBLE
            }
        }
    }

    private fun setUpAdapter() {
        adapter = WallpaperAdapter(requireContext())
        layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)

        binding.rvListFavoriteWallpaper.layoutManager = layoutManager
        binding.rvListFavoriteWallpaper.adapter = adapter

        adapter.setOnClickListener { selectedWallpaper ->
            val intent = Intent(requireContext(), WallpaperDetailActivity::class.java)
            intent.putExtra("Photo", selectedWallpaper)
            startActivity(intent)
        }

        adapter.setOnClickBtnFavorite { photo ->
            wallpaperViewModel.onFavoriteClicked(photo)
        }

    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}