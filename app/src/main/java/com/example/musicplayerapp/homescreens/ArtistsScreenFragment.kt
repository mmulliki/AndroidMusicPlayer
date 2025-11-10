package com.example.musicplayerapp.homescreens

import android.content.res.Configuration
import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.musicplayerapp.Artist
import com.example.musicplayerapp.FirstFragmentDirections
import com.example.musicplayerapp.R
import com.example.musicplayerapp.databinding.FragmentArtistsScreenBinding
import com.google.android.material.imageview.ShapeableImageView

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
        // Load artist information
        viewModel.loadFileInfo()

        // Set up the RecyclerView
        binding.recyclerViewArtistList.layoutManager = LinearLayoutManager(context)
        // Create a RecyclerView adapter and set it to the RecyclerView
        val adapter = ArtistsScreenAdapter(emptyList())
        binding.recyclerViewArtistList.adapter = adapter

        // Observe the artists LiveData in the ViewModel
        viewModel.artists.observe(viewLifecycleOwner) { artists ->
            binding.recyclerViewArtistList.adapter = ArtistsScreenAdapter(artists)
        }

    }

    // Create a ViewHolder for each item in the RecyclerView
    private inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textViewNameOfArtist: TextView = itemView.findViewById(R.id.textViewNameOfArtist)
        val textViewNumberOfAlbums: TextView = itemView.findViewById(R.id.textViewNumberOfAlbums)
        val textViewNumberOfSongs: TextView = itemView.findViewById(R.id.textViewNumberOfSongs)
        val imageView = itemView.findViewById<ShapeableImageView>(
            R.id.shapeableImageViewArtistIcon
        )


        // Variable to hold index of the current position
        var currentPosition = 0

        // Add a click listener to the item view
        init {
            itemView.setOnClickListener {
                // Navigate to SecondFragment
                val navController = findNavController()
                val action = FirstFragmentDirections.actionFirstFragmentToArtistAlbumListFragment(
                    viewModel.artists.value!![currentPosition].artistName
                )
                navController.navigate(action)
            }
        }
    }

    private inner class ArtistsScreenAdapter(val artists: List<Artist>) :
        RecyclerView.Adapter<ViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            // Inflate the layout for each item in the RecyclerView
            val view = layoutInflater.inflate(R.layout.layout_artist_item, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            // Bind the data to the ViewHolder
            holder.textViewNameOfArtist.text = artists[position].artistName
            holder.textViewNumberOfAlbums.text = viewModel.concatenateString(
                artists[position].numberOfAlbums,
                true
            )
            holder.textViewNumberOfSongs.text = viewModel.concatenateString(
                artists[position].numberOfSongs,
                false
            )
            holder.currentPosition = position
//            holder.imageView.drawable.setTint(resources.getColor(setIconColor(), null))
        }

        override fun getItemCount(): Int {
            // Get number of items
            return artists.size
        }
    }

    // Function to set color of Icon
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