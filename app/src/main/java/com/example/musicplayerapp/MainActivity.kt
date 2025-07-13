package com.example.musicplayerapp

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import com.example.musicplayerapp.databinding.ActivityMainBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior

class MainActivity : AppCompatActivity() {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityMainBinding
    private lateinit var playerSheetBehavior: BottomSheetBehavior<FrameLayout>
    private val musicPlayerViewModel: MusicPlayerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        val navController = findNavController(R.id.nav_host_fragment_content_main)
        appBarConfiguration = AppBarConfiguration(navController.graph)
        setupActionBarWithNavController(navController, appBarConfiguration)

        setupPersistentPlayerSheet()
        observeViewModelForSheetState()

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.music_player_sheet_container, MusicPlayerFragment.newInstance(1))
                .commitNow()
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

    private fun setupPersistentPlayerSheet() {
        val sheetContainer = binding.musicPlayerSheetContainer // Use the ID from activity_main.xml
        playerSheetBehavior = BottomSheetBehavior.from(sheetContainer)

        // Initial state from ViewModel or default
        val initialState = musicPlayerViewModel.playerSystemState.value ?: PlayerSystemState.HIDDEN
        updateSheetStateFromPlayerSystemState(initialState)


        playerSheetBehavior.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                val currentVmState = musicPlayerViewModel.playerSystemState.value
                when (newState) {
                    BottomSheetBehavior.STATE_EXPANDED -> {
                        if (currentVmState != PlayerSystemState.EXPANDED) {
                            musicPlayerViewModel.userChangedSheetState(PlayerSystemState.EXPANDED)
                        }
                        // Ensure full height when expanded
                        val layoutParams = bottomSheet.layoutParams
                        if (layoutParams.height != ViewGroup.LayoutParams.MATCH_PARENT) {
                            layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
                            bottomSheet.layoutParams = layoutParams
                        }
                    }
                    BottomSheetBehavior.STATE_COLLAPSED -> {
                        if (currentVmState != PlayerSystemState.COLLAPSED) {
                            musicPlayerViewModel.userChangedSheetState(PlayerSystemState.COLLAPSED)
                        }
                        // Restore peek height if it was changed for expansion
                        val layoutParams = bottomSheet.layoutParams
                        if (layoutParams.height == ViewGroup.LayoutParams.MATCH_PARENT) {
                            // This might need refinement depending on how you want to manage peek height
                            // For simplicity, we assume peekHeight is defined in XML and the content
                            // inside MusicPlayerHostFragment for mini-player respects this.
                            layoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT // Or your defined peekHeight
                            bottomSheet.layoutParams = layoutParams
                        }
                    }
                    BottomSheetBehavior.STATE_HIDDEN -> {
                        if (currentVmState != PlayerSystemState.HIDDEN) {
                            musicPlayerViewModel.userChangedSheetState(PlayerSystemState.HIDDEN)
                        }
                    }
                    // STATE_DRAGGING, STATE_SETTLING can also be handled
                }
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
                // You can use slideOffset for animations (e.g., fade in/out elements)
                // slideOffset: -1 (hidden) to 0 (collapsed) to 1 (expanded)
            }
        })
    }

    private fun observeViewModelForSheetState() {
        musicPlayerViewModel.playerSystemState.observe(this) { systemState ->
            updateSheetStateFromPlayerSystemState(systemState)
        }
    }

    private fun updateSheetStateFromPlayerSystemState(systemState: PlayerSystemState) {
        // Only change behavior state if it's different, to avoid loops with the callback
        when (systemState) {
            PlayerSystemState.EXPANDED -> {
                binding.musicPlayerSheetContainer.visibility = View.VISIBLE
                if (playerSheetBehavior.state != BottomSheetBehavior.STATE_EXPANDED) {
                    playerSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED
                }
            }
            PlayerSystemState.COLLAPSED -> {
                binding.musicPlayerSheetContainer.visibility = View.VISIBLE
                if (playerSheetBehavior.state != BottomSheetBehavior.STATE_COLLAPSED) {
                    if (playerSheetBehavior.peekHeight > 0) { // Can only collapse if peekHeight is set
                        playerSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
                    } else { // Fallback to hidden if no peekHeight to collapse to
                        playerSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
                    }
                }
            }
            PlayerSystemState.HIDDEN -> {
                if (playerSheetBehavior.state != BottomSheetBehavior.STATE_HIDDEN) {
                    playerSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
                }
                // Optionally make container GONE after animation if STATE_HIDDEN still occupies space
                // For hideable sheets, STATE_HIDDEN usually also makes it GONE.
                if (playerSheetBehavior.state == BottomSheetBehavior.STATE_HIDDEN) {
                    binding.musicPlayerSheetContainer.visibility = View.GONE
                }
            }
        }
    }

}