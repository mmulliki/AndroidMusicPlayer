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
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.musicplayerapp.AlbumCatalog
import com.example.musicplayerapp.ArtistCatalog
import com.example.musicplayerapp.MusicPlayerViewModel
import com.example.musicplayerapp.R
import com.example.musicplayerapp.Songs
import com.example.musicplayerapp.databinding.FragmentArtistAlbumListBinding
import com.google.android.material.imageview.ShapeableImageView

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
        // Load files
        viewModel.loadFileInfo(args.artistString)

        // Set up RecyclerView
        binding.recyclerViewArtistAlbumList.layoutManager = LinearLayoutManager(context)
        binding.recyclerViewArtistAlbumList.adapter = ArtistCatalogAdapter(emptyList())

        // Get the SafeArgs string, and set it to the TextView
        binding.textViewArtistNameArtistAlbumList.text = args.artistString

        // Set up recycler view for recyclerViewArtistAlbumItem
        // Make the recycler view horizontal
        binding.recyclerViewArtistAlbumItem.layoutManager = LinearLayoutManager(
            context,
            LinearLayoutManager.HORIZONTAL,
            false
        )
        binding.recyclerViewArtistAlbumItem.adapter = AlbumCatalogAdapter(emptyList())

        // Observe the artistCatalog LiveData
        viewModel.artistCatalog.observe(viewLifecycleOwner) { artistCatalog ->
            binding.recyclerViewArtistAlbumList.adapter = ArtistCatalogAdapter(artistCatalog)
            binding.recyclerViewArtistAlbumItem.adapter = AlbumCatalogAdapter(
                viewModel.albumCatalog
            )

            binding.textViewNumOfAlbumsArtistAlbumList.text = viewModel.concatenateString(
                viewModel.numberOfAlbums,
                true
            )
            binding.textViewTotalSongsArtistAlbumList.text = viewModel.concatenateString(
                viewModel.numberOfSongs,
                false
            )
        }

        // Play button on click listener
        binding.buttonPlayArtistAlbumList.setOnClickListener {

            // Create a Songs object from the first artist catalog item
            val song = Songs(
                viewModel.artistCatalog.value!![0].songTitle,
                viewModel.artistCatalog.value!![0].artistName,
                viewModel.artistCatalog.value!![0].contentUri
            )

            // Show the music player bottom sheet
            musicPlayerViewModel.launchMusicPlayerBottomSheet(song)
        }

        // Shuffle button on click listener
        binding.buttonShuffleArtistAlbumList.setOnClickListener {

            // Toggle the shuffle state
            musicPlayerViewModel.isShuffleEnabled = !musicPlayerViewModel.isShuffleEnabled

            // Generate a random number within the bounds of the playlist
            val randomIndex = (0 until viewModel.artistCatalog.value!!.size).random()

            // Create a Songs object from the random song in the catalog
            val song = Songs(
                viewModel.artistCatalog.value!![randomIndex].songTitle,
                viewModel.artistCatalog.value!![randomIndex].artistName,
                viewModel.artistCatalog.value!![randomIndex].contentUri
            )

            // Play the random song
            musicPlayerViewModel.launchMusicPlayerBottomSheet(song)
        }

        // Set the title for the action bar
        activity?.title = ""

        // Change the color of the icon, depending on the Night Mode
//        binding.shapeableImageViewArtistIconArtistAlbumList.drawable.setTint(
//            resources.getColor(
//                setIconColor(),
//                null
//            )
//        )
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

    private fun setIconColor(): Int {
        // Determine if Night Mode is active
        val currentNightMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return if (currentNightMode == Configuration.UI_MODE_NIGHT_YES) {
            R.color.white
        } else {
            R.color.sky_blue
        }

    }

// *************************************************************************************************
// *                                         Adapters                                              *
// *************************************************************************************************

    // Create ViewHolder and adapter for the Artist catalog RecyclerView
    private inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // Initialize views
        val trackNumberTextView: TextView = itemView.findViewById(
            R.id.textViewTrackNumberAlbumList
        )

        val songNameTextView: TextView = itemView.findViewById(
            R.id.textViewSongNameAlbumList
        )
        val artistNameTextView: TextView = itemView.findViewById(
            R.id.textViewArtistNameAlbumList
        )

        var currentPosition = 0

        // Add a click listener to the item view
        init {
            itemView.setOnClickListener {
                val song = Songs(
                    viewModel.artistCatalog.value!![currentPosition].songTitle,
                    viewModel.artistCatalog.value!![currentPosition].artistName,
                    viewModel.artistCatalog.value!![currentPosition].contentUri
                )
                musicPlayerViewModel.launchMusicPlayerBottomSheet(song)
            }
        }
    }

    // Create adapter for the Artist catalog RecyclerView
    private inner class ArtistCatalogAdapter(val artistCatalog: List<ArtistCatalog>) :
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
            holder.songNameTextView.text = artistCatalog[position].songTitle
            holder.artistNameTextView.text = artistCatalog[position].artistName
            holder.trackNumberTextView.text = viewModel.setTrackNumber(position)
            holder.currentPosition = position
        }

        override fun getItemCount(): Int {
            return (artistCatalog.size)
        }
    }


    // Create ViewHolder and Adapter for Album catalog RecyclerView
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

        val imageView = itemView.findViewById<ShapeableImageView>(
            R.id.shapeableImageViewArtistAlbumItem
        )

        var currentPosition = 0

        init {
            itemView.setOnClickListener(this)
        }

        override fun onClick(p0: View?) {
            // Navigate to AlbumSongListFragment
            val action = ArtistAlbumListFragmentDirections
                .actionArtistAlbumListFragmentToAlbumSongListFragment(
                    viewModel.albumCatalog[currentPosition].filePath
                )
            findNavController().navigate(action)

        }
    }

    // Create adapter for the recycler view for Album catalog RecyclerView
    private inner class AlbumCatalogAdapter(val albumCatalog: List<AlbumCatalog>) :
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
            holder.songNameTextView.text = albumCatalog[position].albumName
            holder.artistNameTextView.text = viewModel.concatenateString(
                albumCatalog[position].numberOfSongs,
                false
            )
            holder.currentPosition = position
//            holder.imageView.drawable.setTint(resources.getColor(setIconColor(), null))

        }

        override fun getItemCount(): Int {
            return albumCatalog.size
        }


    }
}