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

        observeViewModel()
        binding.cardViewMiniPlayer.setOnClickListener {
            musicPlayerViewModel.requestShowFullPlayer()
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

//    private fun setupPersistentPlayerSheet() {
//        val sheetContainer = binding.musicPlayerSheetContainer // Use the ID from activity_main.xml
//        playerSheetBehavior = BottomSheetBehavior.from(sheetContainer)
//    }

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

}