package com.example.musicplayerapp.listfragments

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
        viewModel.loadFileInfo(args.albumString)

        // Set up the RecyclerView
        binding.recyclerViewAlbumSongList.layoutManager = LinearLayoutManager(context)
        binding.recyclerViewAlbumSongList.adapter = AlbumSongAdapter(emptyList())

        // Get the SafeArgs string, and set it to the TextView
        binding.textView.text = viewModel.getAlbumName(args.albumString)

        // Observe the LiveData
        viewModel.listOfSongs.observe(viewLifecycleOwner) {
            binding.recyclerViewAlbumSongList.adapter = AlbumSongAdapter(it)
            binding.textView2.text = it[0].artist
        }

        // Set up listener for Play button. Play the first song in the list
        binding.buttonPlayAlbumList.setOnClickListener {
            showMusicPlayerBottomSheet(viewModel.listOfSongs.value!![0])
        }

        // Set up listener for Shuffle button. Shuffle the list
        binding.buttonShuffleAlbumList.setOnClickListener {
            // Set the shuffle state in the ViewModel
            musicPlayerViewModel.isShuffleEnabled = !musicPlayerViewModel.isShuffleEnabled

            // Generate a random number
            val randomNumber = (0 until viewModel.listOfSongs.value!!.size).random()

            // Play the selected song
            showMusicPlayerBottomSheet(viewModel.listOfSongs.value!![randomNumber])
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

// *************************************************************************************************
// *                                        Functions                                              *
// *************************************************************************************************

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
                // Eventually will play song
                showMusicPlayerBottomSheet(viewModel.listOfSongs.value!![currentPosition])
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
            holder.trackNumberTextView.text = position.toString()
        }

        override fun getItemCount(): Int {
            return songs.size
        }

    }

    // Create function that launches MusicPlayerFragment bottom sheet.
    private fun showMusicPlayerBottomSheet(song: Songs) {

        // Set the playlist with songs from the current fragment
        musicPlayerViewModel.setPlaylistArray()

        // Play the selected song
        musicPlayerViewModel.setSelectedMusicItem(song)

        // Show the MusicPlayer
        musicPlayerViewModel.requestShowFullPlayer()
    }

}