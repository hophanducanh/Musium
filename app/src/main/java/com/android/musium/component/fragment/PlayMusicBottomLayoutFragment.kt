package com.android.musium.component.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.lifecycle.ViewModelProvider
import com.android.musium.viewModel.MusicViewModel
import com.android.musium.databinding.FragmentPlayMusicBinding
import com.android.musium.model.music.Song
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class PlayMusicBottomLayoutFragment(private val song: Song) : BottomSheetDialogFragment() {
    private lateinit var binding: FragmentPlayMusicBinding
    private lateinit var musicViewModel: MusicViewModel

    private fun getWindowHeight() = resources.displayMetrics.heightPixels
    override fun onStart() {
        super.onStart()
        val view: FrameLayout = dialog?.findViewById(com.google.android.material.R.id.design_bottom_sheet)!!
        view.layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
        val behavior = BottomSheetBehavior.from(view)
        behavior.peekHeight = getWindowHeight()
        behavior.state = BottomSheetBehavior.STATE_EXPANDED

        behavior.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback(){
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                if(newState==BottomSheetBehavior.STATE_COLLAPSED){
                    dismiss()
                }
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {}

        })
    }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentPlayMusicBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnDown.setOnClickListener {
            dismiss()
        }
        musicViewModel = ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(requireActivity().application)
        )[MusicViewModel::class.java]

        binding.tvSongName.text = song.name
        binding.tvSongName.isSelected = true
        binding.tvSingerName.text = song.singer
    }
}