package com.example.musicplayerapp.homescreens

import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.musicplayerapp.FirstFragmentDirections
import com.example.musicplayerapp.R
import com.example.musicplayerapp.databinding.FragmentAlbumsScreenBinding

class AlbumsScreenFragment : Fragment() {
    private var _binding: FragmentAlbumsScreenBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AlbumsScreenViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAlbumsScreenBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set up the RecyclerView
        binding.recyclerViewAlbumList.layoutManager = LinearLayoutManager(context)
        // Create a RecyclerView adapter and set it to the RecyclerView
        val adapter = AlbumsScreenAdapter(viewModel.albums)
        binding.recyclerViewAlbumList.adapter = adapter

    }

    // Create a ViewHolder for each item in the RecyclerView
    private inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textViewAlbumTitle: TextView = itemView.findViewById(R.id.textViewAlbumTitle)
        val textViewArtistName: TextView = itemView.findViewById(R.id.textViewArtistName)
        val textViewNumberSongs: TextView = itemView.findViewById(R.id.textViewNumberSongs)

        // Variable to hold index of the current position
        var currentPosition = 0

        // Add a click listener to the item view
        init {
            itemView.setOnClickListener {
                //Navigate to AlbumSongListFragment
                val navController = findNavController()
                val action = FirstFragmentDirections.actionFirstFragmentToAlbumSongListFragment(
                    viewModel.albums[currentPosition]
                )
                navController.navigate(action)
            }
        }
    }

    // Create an adapter for the RecyclerView
    private inner class AlbumsScreenAdapter(val albums: List<String>) :
        RecyclerView.Adapter<ViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = layoutInflater.inflate(R.layout.layout_album_item, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.textViewAlbumTitle.text = albums[position]
            holder.textViewArtistName.text = viewModel.artists[position]
            holder.textViewNumberSongs.text = viewModel.getNumberOfSongs()
            holder.currentPosition = position
        }

        override fun getItemCount(): Int {
            return albums.size
        }

    }
}