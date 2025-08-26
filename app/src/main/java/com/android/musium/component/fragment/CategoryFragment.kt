package com.android.musium.component.fragment

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.GridLayoutManager
import com.android.musium.adapter.CategoryAdapter
import com.android.musium.api.ApiClient
import com.android.musium.databinding.FragmentCategoryBinding
import com.android.musium.model.wallpaper.CollectionResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CategoryFragment : Fragment() {
    private var _binding: FragmentCategoryBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: CategoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentCategoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUpAdapter()
        fetchCategory()
    }

    private fun setUpAdapter() {
        adapter = CategoryAdapter(requireContext(), mutableListOf())
        val layoutManager = GridLayoutManager(context, 2)

        binding.rvCategory.layoutManager = layoutManager
        binding.rvCategory.adapter = adapter
    }

    private fun fetchCategory(page: Int? = null, perPage: Int? = null) {

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}