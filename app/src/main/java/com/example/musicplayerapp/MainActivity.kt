package com.example.musicplayerapp

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import com.example.musicplayerapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityMainBinding
    private val musicPlayerViewModel: MusicPlayerViewModel by viewModels()

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                Log.d("HomeTesting", "Storage Permission Granted")
                musicPlayerViewModel.loadMusicFiles() // Call your function to load music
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
        setupMiniPlayerControls() // New function to group mini-player setup

        checkAndRequestPermissions()

        // Observe musicFile from the view model - This seems fine if used elsewhere
        musicPlayerViewModel.musicFiles.observe(this) { musicList ->
            // Update your RecyclerView adapter with musicList here
            Log.d("HomeTesting", "Music files: $musicList")

            // Test the search function
            musicPlayerViewModel.searchMusicFiles("Music")
        }

        changeMiniPlayerButtonColor()
    }

    private fun setupMiniPlayerControls() {
        // Observe the selected music item in the ViewModel and update the miniplayer
        musicPlayerViewModel.selectedMusicItem.observe(this) { selectedSong ->
            if (selectedSong != null) {
                binding.cardViewMiniPlayer.visibility = View.VISIBLE
                // Assuming your mini-player TextView ID is miniPlayerTitle
                // If it's miniPlayerView, use that.
                binding.miniPlayerView.text = selectedSong.title // Update this ID if different
                // You could also set artist here if you have a TextView for it
            } else {
                binding.cardViewMiniPlayer.visibility = View.GONE
            }
        }

        musicPlayerViewModel.playbackState.observe(this) { state ->
            when (state) {
                PlaybackState.PLAYING -> {
                    // Assuming your play/pause button ID is miniPlayerPlayPauseButton
                    // Set pause icon
                    binding.buttonMiniPlayPause.setImageResource(R.drawable.baseline_pause_24)
                }

                PlaybackState.PAUSED, PlaybackState.STOPPED, PlaybackState.ERROR -> {
                    // Set play icon
                    binding.buttonMiniPlayPause.setImageResource(R.drawable.baseline_play_arrow_24)
                }

                null -> {
                    binding.buttonMiniPlayPause.setImageResource(R.drawable.baseline_play_arrow_24)
                }
            }
        }

        binding.cardViewMiniPlayer.setOnClickListener {
            musicPlayerViewModel.requestShowFullPlayer()
        }

        // Set OnClickListener for the mini-player's play/pause button
        // Assuming your play/pause button ID is miniPlayerPlayPauseButton
        binding.buttonMiniPlayPause.setOnClickListener {
            if (musicPlayerViewModel.selectedMusicItem.value != null) {
                musicPlayerViewModel.playPause()
            }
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
            val existingSheet =
                supportFragmentManager.findFragmentByTag(MusicPlayerBottomSheetFragment.TAG)
            if (state == FullPlayerSheetState.SHOWN) {
                if (existingSheet == null) {
                    MusicPlayerBottomSheetFragment.newInstance(
                        "",
                        ""
                    ) // Removed unnecessary arguments
                        .show(supportFragmentManager, MusicPlayerBottomSheetFragment.TAG)
                }
            } else { // HIDDEN
                (existingSheet as? MusicPlayerBottomSheetFragment)?.dismissAllowingStateLoss()
            }
        }
    }

    private fun checkAndRequestPermissions() {
        val permissionToRequest =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // TIRAMISU is API 33 (Android 13)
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
                musicPlayerViewModel.loadMusicFiles() // Call your function to load music
            }

            shouldShowRequestPermissionRationale(permissionToRequest) -> {
                Log.d("HomeTesting", "Showing permission rationale")
                requestPermissionLauncher.launch(permissionToRequest)
            }

            else -> {
                Log.d("HomeTesting", "Requesting permission")
                requestPermissionLauncher.launch(permissionToRequest)
            }
        }
    }

    // Create function that detects if night mode is in use
    private fun changeMiniPlayerButtonColor() {
        if (isNightModeEnabled()) {
            binding.buttonMiniPlayPause.setColorFilter(ContextCompat
                .getColor(this, R.color.white)
            )
        }
    }

    private fun isNightModeEnabled(): Boolean {
        val currentNightMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return currentNightMode == Configuration.UI_MODE_NIGHT_YES
    }
}
