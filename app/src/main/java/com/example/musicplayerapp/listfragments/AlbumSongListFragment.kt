package com.example.musicplayerapp.listfragments

import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.musicplayerapp.MusicPlayerViewModel
import com.example.musicplayerapp.R
import com.example.musicplayerapp.Songs
import com.example.musicplayerapp.databinding.FragmentAlbumSongListBinding

class AlbumSongListFragment : Fragment() {

// *************************************************************************************************
// *                                        Variables                                              *
// *************************************************************************************************

    private var _binding: FragmentAlbumSongListBinding? = null

    private val binding get() = _binding!!

    private val viewModel: AlbumSongListViewModel by viewModels()

    // Add global view model
    private val musicPlayerViewModel: MusicPlayerViewModel by activityViewModels()

    // Using SafeArgs
    private val args: AlbumSongListFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAlbumSongListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Load the songs
        viewModel.loadFileInfo(args.albumId)

        // Set up the RecyclerView
        binding.recyclerViewAlbumSongList.layoutManager = LinearLayoutManager(context)
        binding.recyclerViewAlbumSongList.adapter = AlbumSongAdapter(emptyList())

        // Observe album details and tracks.
        viewModel.albumName.observe(viewLifecycleOwner) { albumName ->
            binding.textView.text = albumName
        }
        viewModel.listOfSongs.observe(viewLifecycleOwner) { songs ->
            binding.recyclerViewAlbumSongList.adapter = AlbumSongAdapter(songs)
            binding.textView2.text = songs.firstOrNull()?.artist.orEmpty()
        }

        // Set up listener for Play button. Play the first song in the list
        binding.buttonPlayAlbumList.setOnClickListener {
            viewModel.listOfSongs.value?.firstOrNull()?.let { song ->
                musicPlayerViewModel.launchMusicPlayerBottomSheet(song)
            }
        }

        // Set up listener for Shuffle button. Shuffle the list
        binding.buttonShuffleAlbumList.setOnClickListener {
            // Set the shuffle state in the ViewModel
            musicPlayerViewModel.isShuffleEnabled = !musicPlayerViewModel.isShuffleEnabled

            // Play a random track from this album, if it has any tracks.
            viewModel.listOfSongs.value?.randomOrNull()?.let { song ->
                musicPlayerViewModel.launchMusicPlayerBottomSheet(song)
            }
        }

        // Set the title for the action bar
        activity?.title = ""

        // Change the album icon color based on the Night Mode
//        binding.shapeableImageViewAlbumIconLarge.drawable.setTint(
//            resources.getColor(
//                setIconColor(),
//                null)
//        )
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

// *************************************************************************************************
// *                                        Functions                                              *
// *************************************************************************************************
    // Function to change the color of the icon
    private fun setIconColor(): Int {
        // Determine if Night Mode is active
        val currentNightMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return if (currentNightMode == Configuration.UI_MODE_NIGHT_YES) {
            R.color.white
        } else {
            R.color.sky_blue
        }
    }

    // Create ViewHolder
    private inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // Initialize views
        val songNameTextView: TextView = itemView.findViewById(
            R.id.textViewSongNameAlbumList
        )
        val artistNameTextView: TextView = itemView.findViewById(
            R.id.textViewArtistNameAlbumList
        )
        val trackNumberTextView: TextView = itemView.findViewById(R.id.textViewTrackNumberAlbumList)

        var currentPosition = 0

        // Create onClickListener
        init {
            itemView.setOnClickListener {
                musicPlayerViewModel.launchMusicPlayerBottomSheet(
                    viewModel.listOfSongs.value!![currentPosition]
                )
            }
        }
    }

    // Create adapter for the RecyclerView
    private inner class AlbumSongAdapter(val songs: List<Songs>) :
        RecyclerView.Adapter<ViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = layoutInflater.inflate(
                R.layout.layout_item_album_song,
                parent,
                false
            )
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.songNameTextView.text = songs[position].title
            holder.artistNameTextView.text = songs[position].artist
            holder.trackNumberTextView.text = position.inc().toString()
            holder.currentPosition = position
        }

        override fun getItemCount(): Int {
            return songs.size
        }

    }

}