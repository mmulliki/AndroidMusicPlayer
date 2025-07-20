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
import com.example.musicplayerapp.databinding.FragmentArtistAlbumListBinding

class ArtistAlbumListFragment : Fragment() {

    private var _binding: FragmentArtistAlbumListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ArtistAlbumListViewModel by viewModels()
    private val musicPlayerViewModel: MusicPlayerViewModel by activityViewModels()

    // Using SafeArgs
    private val args: ArtistAlbumListFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentArtistAlbumListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set up RecyclerView
        binding.recyclerViewArtistAlbumList.layoutManager = LinearLayoutManager(context)
        val adapter = ArtistAlbumAdapter(viewModel.songNames, viewModel.artistNames)
        binding.recyclerViewArtistAlbumList.adapter = adapter

        // Get the SafeArgs string, and set it to the TextView
        binding.textViewArtistNameArtistAlbumList.text = args.artistString

        // Set onClickListener for ShapeableImageView
        binding.shapeableImageViewAlbumIconArtistAlbumList.setOnClickListener {
            // Navigate to AlbumSongListFragment
            // For right now, just navigate to AlbumSongListFragment
            // Later, horizontal RecyclerView will navigate to AlbumSongListFragment
            val navController = findNavController()
            val action = ArtistAlbumListFragmentDirections
                .actionArtistAlbumListFragmentToAlbumSongListFragment(
                    binding.textViewArtistNameArtistAlbumList.text.toString()
                )
            navController.navigate(action)
        }
    }

    // Create ViewHolder
    private inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // Initialize views
        val trackNumberTextView: TextView = itemView.findViewById(R.id.textViewTrackNumberAlbumList)

        val songNameTextView: TextView = itemView.findViewById(
            R.id.textViewSongNameAlbumList
        )
        val artistNameTextView: TextView = itemView.findViewById(
            R.id.textViewArtistNameAlbumList
        )

        // Add a click listener to the item view
        init {
            itemView.setOnClickListener {
                showMusicPlayerBottomSheet(songNameTextView.text.toString())
            }
        }

    }

    // Create adapter for the RecyclerView
    private inner class ArtistAlbumAdapter(val songs: List<String>, val artists: List<String>) :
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
            return (songs.size * 4)
        }
    }

    // Create function that launches MusicPlayerFragment bottom sheet.
    private fun showMusicPlayerBottomSheet(song: String) {
        musicPlayerViewModel.setSelectedMusicItem(song)
        musicPlayerViewModel.requestShowFullPlayer()
    }

}