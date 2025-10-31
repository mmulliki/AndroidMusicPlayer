package com.example.musicplayerapp

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.musicplayerapp.databinding.FragmentFirstBinding
import com.example.musicplayerapp.homescreens.AlbumsScreenFragment
import com.example.musicplayerapp.homescreens.ArtistsScreenFragment
import com.example.musicplayerapp.homescreens.FoldersScreen
import com.google.android.material.tabs.TabLayoutMediator

// Create a constant for the number of tabs
private const val NUM_TABS = 3

// Create a constant as a key for the shared preference file
private const val SHARED_PREFS = "sharedPrefs"

class FirstFragment : Fragment() {
    private var _binding: FragmentFirstBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    // Variable that holds the
    private var restoredStatePosition = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentFirstBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Restore the state if it exists
        if (savedInstanceState != null) {
            restoredStatePosition = savedInstanceState.getInt(SHARED_PREFS, 0)
        }

        // Set up the ViewPager2
        val viewPager = binding.viewPagerHomeFragment
        val tabLayout = binding.tabLayoutHomeFragment
        viewPager.adapter = ViewPagerAdapter(this)

        // Link the TabLayout with the ViewPager2
        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            when (position) {
                0 -> tab.text = "Folders"
                1 -> tab.text = "Artists"
                2 -> tab.text = "Albums"
            }
        }.attach()

        // Restore the selected tab position
        if (viewPager.currentItem != restoredStatePosition) {
            viewPager.setCurrentItem(restoredStatePosition, false)
        }

        // Set the title for the action bar
        activity?.title = "Music Player"
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        // Save the current tab position
        outState.putInt(SHARED_PREFS, binding.viewPagerHomeFragment.currentItem)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private inner class ViewPagerAdapter(firstFragment: FirstFragment) :
        FragmentStateAdapter(firstFragment) {
        override fun getItemCount(): Int {
            return NUM_TABS
        }

        override fun createFragment(position: Int): Fragment {
            // Return a new fragment based on the position
            return when (position) {
                0 -> FoldersScreen()
                1 -> ArtistsScreenFragment()
                2 -> AlbumsScreenFragment()
                else -> throw IllegalArgumentException("Invalid position: $position")
            }
        }
    }

}