package com.example.musicplayerapp.homescreens

import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.musicplayerapp.Album
import com.example.musicplayerapp.FirstFragmentDirections
import com.example.musicplayerapp.R
import com.example.musicplayerapp.databinding.FragmentAlbumsScreenBinding
import com.google.android.material.imageview.ShapeableImageView
import kotlin.jvm.Throws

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

        // Load albums information
        viewModel.loadAlbumsInfo()

        // Set up the RecyclerView
        binding.recyclerViewAlbumList.layoutManager = LinearLayoutManager(context)
        // Create a RecyclerView adapter and set it to the RecyclerView
        binding.recyclerViewAlbumList.adapter = AlbumsScreenAdapter(emptyList())

        // Observe the albums LiveData in the ViewModel
        viewModel.albums.observe(viewLifecycleOwner) { albums ->
            binding.recyclerViewAlbumList.adapter = AlbumsScreenAdapter(albums)
        }
    }

    // Create a ViewHolder for each item in the RecyclerView
    private inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textViewAlbumTitle: TextView = itemView.findViewById(R.id.textViewAlbumTitle)
        val textViewArtistName: TextView = itemView.findViewById(R.id.textViewArtistName)
        val textViewNumberSongs: TextView = itemView.findViewById(R.id.textViewNumberSongs)

        val imageView = itemView.findViewById<ShapeableImageView>(R.id.shapeableImageViewAlbumIcon)

        // Variable to hold index of the current position
        var currentPosition = 0

        // Add a click listener to the item view
        init {
            itemView.setOnClickListener {
                //Navigate to AlbumSongListFragment
                val navController = findNavController()
                val action = FirstFragmentDirections.actionFirstFragmentToAlbumSongListFragment(
                    viewModel.albums.value!![currentPosition].filePath
                )
                navController.navigate(action)
            }
        }
    }

    // Create an adapter for the RecyclerView
    private inner class AlbumsScreenAdapter(val albums: List<Album>) :
        RecyclerView.Adapter<ViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = layoutInflater.inflate(R.layout.layout_album_item, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.textViewAlbumTitle.text = albums[position].albumName
            holder.textViewArtistName.text = albums[position].artistName
            holder.textViewNumberSongs.text = albums[position].numberOfSongs.toString()
            holder.currentPosition = position
//            holder.imageView.drawable.setTint(resources.getColor(setIconColor(), null))
        }

        override fun getItemCount(): Int {
            return albums.size
        }

    }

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