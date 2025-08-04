package com.example.musicplayerapp.listfragments

import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.musicplayerapp.MusicPlayerViewModel
import com.example.musicplayerapp.R
import com.example.musicplayerapp.Songs
import com.example.musicplayerapp.databinding.FragmentAlbumSongListBinding

class AlbumSongListFragment : Fragment() {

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

        // Set up the RecyclerView
        binding.recyclerViewAlbumSongList.layoutManager = LinearLayoutManager(context)
        val adapter = AlbumSongAdapter(viewModel.songNames, viewModel.artistNames)
        binding.recyclerViewAlbumSongList.adapter = adapter

        // Get the SafeArgs string, and set it to the TextView
        binding.textView.text = args.albumString
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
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

        // Create onClickListener
        init {
            itemView.setOnClickListener {
                // Eventually will play song
                showMusicPlayerBottomSheet(Songs("Song Name", "Artist Name", "/uri"))
            }
        }
    }

    // Create adapter for the RecyclerView
    private inner class AlbumSongAdapter(val songs: List<String>, val artists: List<String>) :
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
            holder.songNameTextView.text = songs[viewModel.getAdjustedIndex(position)]
            holder.artistNameTextView.text = artists[viewModel.getAdjustedIndex(position)]
            holder.trackNumberTextView.text = viewModel.setTrackNumber(position)
        }

        override fun getItemCount(): Int {
            return (songs.size * 3)
        }

    }

    // Create function that launches MusicPlayerFragment bottom sheet.
    private fun showMusicPlayerBottomSheet(song: Songs) {
        musicPlayerViewModel.setSelectedMusicItem(song)
        musicPlayerViewModel.requestShowFullPlayer()
    }

}