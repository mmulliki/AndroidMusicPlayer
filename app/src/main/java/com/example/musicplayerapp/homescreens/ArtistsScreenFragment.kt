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
import com.example.musicplayerapp.databinding.FragmentArtistsScreenBinding

class ArtistsScreenFragment : Fragment() {

    private var _binding: FragmentArtistsScreenBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ArtistsScreenViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentArtistsScreenBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Set up the RecyclerView
        binding.recyclerViewArtistList.layoutManager = LinearLayoutManager(context)
        // Create a RecyclerView adapter and set it to the RecyclerView
        val adapter = ArtistsScreenAdapter(viewModel.artists, viewModel.albums)
        binding.recyclerViewArtistList.adapter = adapter
    }

    // Create a ViewHolder for each item in the RecyclerView
    private inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textViewNameOfArtist: TextView = itemView.findViewById(R.id.textViewNameOfArtist)
        val textViewNumberOfAlbums: TextView = itemView.findViewById(R.id.textViewNumberOfAlbums)
        val textViewNumberOfSongs: TextView = itemView.findViewById(R.id.textViewNumberOfSongs)

        // Variable to hold index of the current position
        var currentPosition = 0

        // Add a click listener to the item view
        init {
            itemView.setOnClickListener {
                // Navigate to SecondFragment
                val navController = findNavController()
                val action = FirstFragmentDirections.actionFirstFragmentToArtistAlbumListFragment(
                    viewModel.artists[currentPosition]
                )
                navController.navigate(action)
            }
        }
    }

    private inner class ArtistsScreenAdapter(val artists: List<String>, var albums: List<String>) :
        RecyclerView.Adapter<ViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            // Inflate the layout for each item in the RecyclerView
            val view = layoutInflater.inflate(R.layout.layout_artist_item, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            // Bind the data to the ViewHolder
            holder.textViewNameOfArtist.text = artists[position]
            holder.textViewNumberOfAlbums.text = viewModel.getNumberOfAlbums()
            holder.textViewNumberOfSongs.text = viewModel.getNumberOfSongs()
            holder.currentPosition = position
        }

        override fun getItemCount(): Int {
            // Get number of items
            return artists.size
        }

    }

}