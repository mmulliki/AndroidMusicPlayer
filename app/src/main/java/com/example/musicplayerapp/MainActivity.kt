package com.example.musicplayerapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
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

        // Observe the selected music item in the ViewModel and update the miniplayer
        musicPlayerViewModel.selectedMusicItem.observe(this) { selectedSong ->
            binding.miniPlayerView.text = selectedSong.title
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
            val existingSheet =
                supportFragmentManager.findFragmentByTag(MusicPlayerBottomSheetFragment.TAG)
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
}