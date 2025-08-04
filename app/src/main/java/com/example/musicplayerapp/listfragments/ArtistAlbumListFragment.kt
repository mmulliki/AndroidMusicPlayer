package com.example.musicplayerapp.listfragments

import androidx.fragment.app.viewModels
import android.os.Bundle
import android.util.Log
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

        // Set up recycler view for recyclerViewArtistAlbumItem
        // Make the recycler view horizontal
        binding.recyclerViewArtistAlbumItem.layoutManager = LinearLayoutManager(
            context,
            LinearLayoutManager.HORIZONTAL,
            false
        )
        val adapter2 = ArtistAlbumAdapter2(viewModel.albumNames, viewModel.songNames.size)
        binding.recyclerViewArtistAlbumItem.adapter = adapter2


    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

// *************************************************************************************************
// *                                         Functions                                             *
// *************************************************************************************************

    // Create function that launches MusicPlayerFragment bottom sheet.
    private fun showMusicPlayerBottomSheet(song: Songs) {
        musicPlayerViewModel.setSelectedMusicItem(song)
        musicPlayerViewModel.requestShowFullPlayer()
    }

// *************************************************************************************************
// *                                         Adapters                                              *
// *************************************************************************************************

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
                showMusicPlayerBottomSheet(Songs("Song name", "Artist name", "/Uri"))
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


    // Create ViewHolder and Adapter for recyclerViewArtistAlbumItem
    private inner class ViewHolder2(itemView: View) :
        RecyclerView.ViewHolder(itemView),
        View.OnClickListener {
        // Initialize views
        val songNameTextView: TextView = itemView.findViewById(
            R.id.textViewAlbumNameArtistAlbmuItem
        )
        val artistNameTextView: TextView = itemView.findViewById(
            R.id.textViewNumberSongsArtistAlbumItem
        )

        init {
            itemView.setOnClickListener(this)
        }

        override fun onClick(p0: View?) {
            Log.d("ArtistAlbumListFragment", "onClick() called")
            // Navigate to AlbumSongListFragment
            val action = ArtistAlbumListFragmentDirections
                .actionArtistAlbumListFragmentToAlbumSongListFragment("Selected song")
            findNavController().navigate(action)

        }
    }

    // Create adapter for the recycler view for recyclerViewArtistAlbumItem
    private inner class ArtistAlbumAdapter2(val albums: List<String>, val songCount: Int) :
        RecyclerView.Adapter<ViewHolder2>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder2 {
            val view = layoutInflater.inflate(
                R.layout.layout_artist_album_item,
                parent,
                false
            )
            return ViewHolder2(view)

        }

        override fun onBindViewHolder(holder: ViewHolder2, position: Int) {
            holder.songNameTextView.text = viewModel.getShortenedFilePath(
                albums[position],
                13
            )
            holder.artistNameTextView.text = songCount.toString()
        }

        override fun getItemCount(): Int {
            return albums.size
        }


    }
}