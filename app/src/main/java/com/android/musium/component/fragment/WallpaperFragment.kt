package com.android.musium.component.fragment

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.android.musium.R
import com.android.musium.adapter.WallpaperAdapter
import com.android.musium.component.activity.WallpaperDetailActivity
import com.android.musium.databinding.FragmentWallpaperBinding
import com.android.musium.viewModel.WallpaperViewModel

class WallpaperFragment : Fragment() {
    private var _binding: FragmentWallpaperBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: WallpaperAdapter
    private lateinit var layoutManager: StaggeredGridLayoutManager

    private val wallpaperViewModel: WallpaperViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWallpaperBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUpAdapter()

        wallpaperViewModel.photos.observe(viewLifecycleOwner) { photos ->
            val isLoading = wallpaperViewModel.isLoadingMore.value == true
            val listToSubmit = if (isLoading) photos + null else photos
            adapter.submitList(listToSubmit)
        }

        wallpaperViewModel.isLoadingMore.observe(viewLifecycleOwner) { isLoading ->
            val photos = wallpaperViewModel.photos.value ?: emptyList()
            val listToSubmit = if (isLoading) photos + null else photos
            adapter.submitList(listToSubmit)
        }
    }

    private fun setUpAdapter() {
        adapter = WallpaperAdapter(requireContext())
        layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)

        binding.rvPopularWallpaper.layoutManager = layoutManager
        binding.rvPopularWallpaper.adapter = adapter
        binding.rvPopularWallpaper.setItemViewCacheSize(15)
        binding.rvPopularWallpaper.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val totalItemCount = layoutManager.itemCount
                val lastVisibleItemPositions = layoutManager.findLastVisibleItemPositions(null)
                val lastVisibleItem = getLastVisibleItem(lastVisibleItemPositions)

                val threshold = 5

                if (lastVisibleItem + threshold >= totalItemCount) {
                    wallpaperViewModel.fetchNextPage()
                }
            }
        })

        adapter.setOnClickListener { selectedWallpaper ->
            val intent = Intent(requireContext(), WallpaperDetailActivity::class.java)
            intent.putExtra("Photo", selectedWallpaper)
            startActivity(intent)
        }

        adapter.setOnClickBtnFavorite { photo ->
            wallpaperViewModel.onFavoriteClicked(photo)
        }

    }

    private fun getLastVisibleItem(lastVisibleItemPosition: IntArray): Int {
        var maxSize = 0
        for (i in lastVisibleItemPosition.indices) {
            if (i == 0) {
                maxSize = lastVisibleItemPosition[i]
            } else if (lastVisibleItemPosition[i] > maxSize) {
                maxSize = lastVisibleItemPosition[i]
            }
        }
        return maxSize
    }

    override fun onResume() {
        super.onResume()
        wallpaperViewModel.refreshFavoriteStatus()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
