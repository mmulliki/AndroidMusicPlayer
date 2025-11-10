package com.example.musicplayerapp.listfragments

import android.content.res.Configuration
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.musicplayerapp.MusicPlayerViewModel
import com.example.musicplayerapp.R
import com.example.musicplayerapp.Songs
import com.example.musicplayerapp.databinding.FragmentFolderListBinding
import com.google.android.material.imageview.ShapeableImageView

class FolderListFragment : Fragment() {
// *************************************************************************************************
// *                                        Variables                                              *
// *************************************************************************************************

    private var _binding: FragmentFolderListBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    private val viewModel: FolderListFragmentViewModel by viewModels()
    private val musicPlayerViewModel: MusicPlayerViewModel by activityViewModels()

    // Using SafeArgs
    private val args: FolderListFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentFolderListBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Test loadFileInfo()
        viewModel.loadFileInfo(args.folderString)

        // Set up the RecyclerView
        binding.recyclerViewFolderList.layoutManager = LinearLayoutManager(context)
        val adapter = SongAdapter(emptyList())
        binding.recyclerViewFolderList.adapter = adapter

        // Get the SafeArgs string, and set it to the TextView
        binding.textViewSongName.text = viewModel.getAlbumName(args.folderString)

        // Get the number of songs in the folder, and assign it to the TextView
        binding.textViewNumberOfAlbumSongs.text = viewModel.getNumberOfSongs()

        // Observe the LiveData
        viewModel.listOfSongs.observe(viewLifecycleOwner) {
            binding.recyclerViewFolderList.adapter = SongAdapter(it)
        }

        // Set Listener for Shuffle button
        binding.buttonShuffle.setOnClickListener {
            // Set the shuffle state in the ViewModel
            musicPlayerViewModel.isShuffleEnabled = !musicPlayerViewModel.isShuffleEnabled

            // Generate a random number
            val randomNumber = (0 until viewModel.listOfSongs.value!!.size).random()

            // Play the selected song
            musicPlayerViewModel.launchMusicPlayerBottomSheet(viewModel.listOfSongs.value!![randomNumber])
        }

        // Set Listener for Play button
        binding.buttonPlay.setOnClickListener {
            // Play the first song on the list
            musicPlayerViewModel.launchMusicPlayerBottomSheet(viewModel.listOfSongs.value!![0])
        }

        // Set the title for the action bar
        activity?.title = ""
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

// *************************************************************************************************
// *                                        Classes                                               *
// *************************************************************************************************

    // Create ViewHolder
    private inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // Initialize views
        val songNameTextView: TextView = itemView.findViewById(
            R.id.textViewSongNameFolder
        )
        val artistNameTextView: TextView = itemView.findViewById(
            R.id.textViewArtistNameFolder
        )
        val imageView = itemView.findViewById<ShapeableImageView>(
            R.id.shapeableImageViewAlbumIconFolderItem
        )


        var songName = ""
        var currentPosition = 0

        // Create onClick listener
        init {
            itemView.setOnClickListener {
                // Handle click event
                musicPlayerViewModel.launchMusicPlayerBottomSheet(viewModel.listOfSongs.value!![currentPosition])
            }
        }
    }

    // Replace SongAdapter with your actual adapter class
    private inner class SongAdapter(val songs: List<Songs>) :
        RecyclerView.Adapter<ViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = layoutInflater.inflate(
                R.layout.layout_item_folder_song,
                parent,
                false
            )
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.songNameTextView.text = songs[position].title
            holder.artistNameTextView.text = songs[position].artist
            holder.songName = songs[position].contentUri
            holder.currentPosition = position
            holder.imageView.drawable.setTint(resources.getColor(setIconColor(), null))
        }

        override fun getItemCount(): Int {
            return songs.size
        }
    }

// *************************************************************************************************
// *                                        Functions                                              *
// *************************************************************************************************
    // Function to set the color of the Icon
    private fun setIconColor(): Int {
        // Determine if Night Mode is active
        val currentNightMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return if (currentNightMode == Configuration.UI_MODE_NIGHT_YES) {
            R.color.white
        } else {
            R.color.sky_blue
        }
    }
}