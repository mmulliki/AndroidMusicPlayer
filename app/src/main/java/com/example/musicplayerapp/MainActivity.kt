package com.example.musicplayerapp

import android.Manifest
import android.content.ContentUris
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import com.example.musicplayerapp.databinding.ActivityMainBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityMainBinding
    private val musicPlayerViewModel: MusicPlayerViewModel by viewModels()

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                Log.d("HomeTesting", "Storage Permission Granted")
                loadMusicFiles() // Call your function to load music
            } else {
                Log.d("HomeTesting", "Storage Permission Denied")
                // Handle the case where permission is denied
                // (e.g., show a message to the user)
            }
        }



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        val navController = findNavController(R.id.nav_host_fragment_content_main)
        appBarConfiguration = AppBarConfiguration(navController.graph)
        setupActionBarWithNavController(navController, appBarConfiguration)

        observeViewModel()

        // Observe the selected music item in the ViewModel and update the miniplayer
        musicPlayerViewModel.selectedMusicItem.observe(this) { selectedSong ->
            binding.miniPlayerView.text = selectedSong
        }

        binding.cardViewMiniPlayer.setOnClickListener {
            musicPlayerViewModel.requestShowFullPlayer()
        }

        checkAndRequestPermissions()

        // Observe musicFile from the view model
        musicPlayerViewModel.musicFiles.observe(this) { musicList ->
            // Update your RecyclerView adapter with musicList here
            Log.d("HomeTesting", "Music files: $musicList")
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        // Inflate the menu; this adds items to the action bar if it is present.
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        return when (item.itemId) {
            R.id.action_settings -> true
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment_content_main)
        return navController.navigateUp(appBarConfiguration)
                || super.onSupportNavigateUp()
    }

    private fun observeViewModel() {
        musicPlayerViewModel.fullPlayerSheetState.observe(this) { state ->
            val existingSheet = supportFragmentManager.findFragmentByTag(MusicPlayerBottomSheetFragment.TAG)
            if (state == FullPlayerSheetState.SHOWN) {
                if (existingSheet == null) {
                    MusicPlayerBottomSheetFragment.newInstance("String 1", "String 2")
                        .show(supportFragmentManager, MusicPlayerBottomSheetFragment.TAG)
                }
            } else { // HIDDEN
                (existingSheet as? MusicPlayerBottomSheetFragment)?.dismissAllowingStateLoss()
            }
        }
    }
    private fun checkAndRequestPermissions() {
        val permissionToRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // TIRAMISU is API 33 (Android 13)
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        when {
            ContextCompat.checkSelfPermission(
                this,
                permissionToRequest
            ) == PackageManager.PERMISSION_GRANTED -> {
                Log.d("HomeTesting", "Permission already granted")
                loadMusicFiles() // Permission is already granted
            }
            shouldShowRequestPermissionRationale(permissionToRequest) -> {
                // Explain to the user why you need the permission
                // Then request it
                Log.d("HomeTesting", "Showing permission rationale")
                // Show a dialog or SnackBar here explaining, then call:
                // requestPermissionLauncher.launch(permissionToRequest)
                // For simplicity now, just request directly:
                requestPermissionLauncher.launch(permissionToRequest)
            }
            else -> {
                // Directly request the permission
                Log.d("HomeTesting", "Requesting permission")
                requestPermissionLauncher.launch(permissionToRequest)
            }
        }
    }

    private fun loadMusicFiles() {
        // This is where you'll initiate the MediaStore query
        Log.d("HomeTesting", "Permissions granted. Ready to load music files.")
        lifecycleScope.launch { // Use coroutines for background work
            val musicList = queryMusicFiles()
            // Update your RecyclerView adapter with musicList here
            Log.d("HomeTesting", "Found ${musicList.size} music files.")
            // Update your RecyclerView adapter with musicList here
            musicPlayerViewModel.setMusicFiles(musicList)
        }
    }

    // Inside YourMusicListFragment or a ViewModel/Repository
    private suspend fun queryMusicFiles(): List<MusicFile> = withContext(Dispatchers.IO) {
        val musicList = mutableListOf<MusicFile>()
        val collectionUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA, // File path
            MediaStore.Audio.Media.ALBUM_ID
        )

        // Filter for actual music files (not ringtones, notifications etc.)
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        // You can add more selection criteria here, e.g., filter by minimum duration

        val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC" // Or by date added, etc.

        val query = applicationContext.contentResolver.query(
            collectionUri,
            projection,
            selection,
            null,
            sortOrder
        )

        query?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)

            Log.d("HomeTesting", "Cursor count: ${cursor.count}")

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val title = cursor.getString(titleColumn)
                val artist = cursor.getString(artistColumn)
                val album = cursor.getString(albumColumn)
                val duration = cursor.getLong(durationColumn)
                val data = cursor.getString(dataColumn)
                val albumId = cursor.getLong(albumIdColumn)
                val contentUri: Uri = ContentUris.withAppendedId(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    id
                )

                Log.d("HomeTesting", "Found: Title: $title, Artist: $artist, Path: $data, Uri: $contentUri")

                musicList.add(
                    MusicFile(
                        id = id,
                        title = title,
                        artist = artist,
                        album = album,
                        duration = duration,
                        data = data,
                        albumId = albumId,
                        contentUri = contentUri
                    )
                )
            }
        }
        return@withContext musicList
    }

}