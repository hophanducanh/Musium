package com.android.musium.component.activity

import android.Manifest
import android.annotation.SuppressLint
import android.app.WallpaperManager
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.PopupMenu
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.android.musium.R
import com.android.musium.databinding.ActivityWallpaperDetailBinding
import com.android.musium.model.wallpaper.Photo
import com.android.musium.viewModel.WallpaperViewModel
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class WallpaperDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityWallpaperDetailBinding
    private var wallpaperSource: String? = null

    private lateinit var wallpaper: Photo

    private val wallpaperViewModel: WallpaperViewModel by viewModels()

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                Toast.makeText(this, "Permission granted", Toast.LENGTH_SHORT)
                    .show()
                wallpaperViewModel.wallpaperBitmap.value?.let { downloadWallpaper(it) }
            } else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT)
                    .show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityWallpaperDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        wallpaper = intent.getSerializableExtra("Photo") as? Photo ?: run {
            Toast.makeText(applicationContext, "Invalid wallpaper data", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        wallpaperSource = wallpaper.src.original
        loadWallpaperBitmap()
        wallpaperViewModel.wallpaperBitmap.observe(this) { bitmap ->
            if (bitmap != null) {
                binding.imgWallpaper.setImageBitmap(bitmap)
                actionButtonState(true)
            } else {
                actionButtonState(false)
            }
        }

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnSetWallpaper.setOnClickListener {
            wallpaperViewModel.wallpaperBitmap.value?.let { bitmap ->
                setWallpaperPhoto(bitmap)
            }
        }

        binding.btnDownload.setOnClickListener {
            wallpaperViewModel.wallpaperBitmap.value?.let { bitmap ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    downloadWallpaper(bitmap)
                } else {
                    requestPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                }
            }
        }

        wallpaperViewModel.allFavoriteWallpaper.observe(this) { favoritePhotos ->
            val isFavorite = favoritePhotos.any { it.id == wallpaper.id }
            binding.btnFavorite.isSelected = isFavorite
        }

        binding.btnFavorite.setOnClickListener {
            wallpaperViewModel.onFavoriteClicked(wallpaper)
        }

        binding.btnShare.setOnClickListener {
            wallpaperViewModel.wallpaperBitmap.value?.let { bitmap ->
                shareImage(bitmap)
            }
        }

        binding.btnQuality.setOnClickListener {
            val popupMenu = PopupMenu(this, binding.btnQuality)
            popupMenu.apply {
                menuInflater.inflate(R.menu.image_quality_menu, popupMenu.menu)
                setOnMenuItemClickListener { item ->
                    val newUrl = when (item.itemId) {
                        R.id.original -> wallpaper.src.original
                        R.id.large2x -> wallpaper.src.large2x
                        R.id.large -> wallpaper.src.large
                        R.id.medium -> wallpaper.src.medium
                        R.id.small -> wallpaper.src.small
                        R.id.portrait -> wallpaper.src.portrait
                        R.id.landscape -> wallpaper.src.landscape
                        else -> wallpaper.src.tiny
                    }
                    wallpaperSource = newUrl
                    actionButtonState(false)
                    loadWallpaperBitmap()
                    true
                }
                show()
            }
        }
    }

    fun setWallpaperPhoto(bitmap: Bitmap) {
        Toast.makeText(applicationContext, "Loading image...", Toast.LENGTH_SHORT)
            .show()
        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    WallpaperManager.getInstance(applicationContext).setBitmap(
                        bitmap,
                        null,
                        true,
                        WallpaperManager.FLAG_SYSTEM
                    )
                }

                Toast.makeText(
                    applicationContext,
                    "Wallpaper set successfully!",
                    Toast.LENGTH_SHORT
                ).show()

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        applicationContext,
                        "Failed to set wallpaper: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun downloadWallpaper(bitmap: Bitmap) {
        Toast.makeText(this, "Downloading...", Toast.LENGTH_SHORT).show()

        lifecycleScope.launch(Dispatchers.IO) {
            val contentValues = ContentValues().apply {
                put(
                    MediaStore.MediaColumns.DISPLAY_NAME,
                    "wallpaper_${System.currentTimeMillis()}.jpg"
                )
                put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
            }

            val resolver = contentResolver
            val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            } else {
                resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            }

            if (uri != null) {
                try {
                    resolver.openOutputStream(uri)?.use { stream ->
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream)
                    }
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            this@WallpaperDetailActivity,
                            "Image saved to Downloads",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } catch (e: IOException) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            this@WallpaperDetailActivity,
                            "Failed to save image",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    private fun shareImage(bitmap: Bitmap) {
        lifecycleScope.launch(Dispatchers.IO) {
            val imageFolder = File(cacheDir, "images")
            imageFolder.mkdirs()
            val file = File(imageFolder, "${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream)
            }
            val uri = FileProvider.getUriForFile(
                this@WallpaperDetailActivity,
                "${this@WallpaperDetailActivity.packageName}",
                file
            )

            withContext(Dispatchers.Main) {
                val shareIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_STREAM, uri)
                    type = "image/jpeg"
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startActivity(Intent.createChooser(shareIntent, "Share Wallpaper via"))
            }
        }
    }

    @SuppressLint("CheckResult")
    private fun loadWallpaperBitmap() {
        Glide.with(this)
            .asBitmap()
            .load(wallpaperSource)
            .listener(object : RequestListener<Bitmap> {
                override fun onLoadFailed(
                    e: GlideException?,
                    model: Any?,
                    target: Target<Bitmap?>,
                    isFirstResource: Boolean
                ): Boolean {
                    Toast.makeText(
                        this@WallpaperDetailActivity,
                        "Failed to load image",
                        Toast.LENGTH_SHORT
                    ).show()
                    return false
                }

                override fun onResourceReady(
                    resource: Bitmap,
                    model: Any,
                    target: Target<Bitmap?>?,
                    dataSource: DataSource,
                    isFirstResource: Boolean
                ): Boolean {
                    wallpaperViewModel.setWallpaperBitmap(resource)
                    return false
                }

            })
            .into(binding.imgWallpaper)
    }

    private fun actionButtonState(isEnable: Boolean) {
        binding.btnSetWallpaper.isEnabled = isEnable
        binding.btnDownload.isEnabled = isEnable
        binding.btnShare.isEnabled = isEnable
    }
}
