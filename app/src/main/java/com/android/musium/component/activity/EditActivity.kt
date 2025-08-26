package com.android.musium.component.activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.android.musium.viewModel.MusicViewModel
import com.android.musium.databinding.ActivityEditBinding
import com.android.musium.model.music.Playlist

class EditActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditBinding

    private lateinit var musicViewModel: MusicViewModel

    private var galleryUri: Uri? = null
    private val galleryLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let {
                try {
                    this.contentResolver.takePersistableUriPermission(
                        it, Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                    galleryUri = it
                    binding.imgPlaylist.setImageURI(it)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityEditBinding.inflate(layoutInflater)
        setContentView(binding.root)

        musicViewModel = ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(this.application)
        )[MusicViewModel::class.java]

        binding.btnApply.setOnClickListener {
            val title = binding.etPlaylistTitle.text.toString().trim()
            val description = binding.etPlaylistDescription.text.toString().trim()
            val imageUri = galleryUri?.toString() ?: ""

            when {
                title.isEmpty() || description.isEmpty() -> {
                    Toast.makeText(
                        this,
                        "Vui lòng nhập đầy đủ thông tin!",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                else -> {
                    val playlist =
                        Playlist(title = title, description = description, image = imageUri)
                    musicViewModel.insertPlaylist(playlist)
                    finish()
                }
            }
        }

        binding.btnCancel.setOnClickListener {
            finish()
        }

        binding.btnEditImg.setOnClickListener {
            galleryLauncher.launch(arrayOf("image/*"))
        }
    }
}