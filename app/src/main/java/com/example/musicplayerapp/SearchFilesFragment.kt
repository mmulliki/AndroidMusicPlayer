package com.example.musicplayerapp

import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.musicplayerapp.databinding.FragmentSearchFilesBinding

class SearchFilesFragment : Fragment() {

// *************************************************************************************************
// *                                        Variables                                              *
// *************************************************************************************************


    companion object {
        fun newInstance() = SearchFilesFragment()
    }

    private val viewModel: SearchFilesViewModel by viewModels()

    private val musicPlayerViewModel: MusicPlayerViewModel by activityViewModels()

    private var _binding: FragmentSearchFilesBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentSearchFilesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set up the search functionality
        binding.editTextSearchFiles.addTextChangedListener { text ->
            musicPlayerViewModel.searchMusicFiles(text.toString())
        }


        // Set up the RecyclerView
        binding.recyclerViewSearchFiles.layoutManager = LinearLayoutManager(context)
        binding.recyclerViewSearchFiles.adapter = SearchFilesAdapter(emptyList())


        // Set observer for searchedMusicFiles
        musicPlayerViewModel.searchedMusicFiles.observe(viewLifecycleOwner) { musicFiles ->
            binding.recyclerViewSearchFiles.adapter = SearchFilesAdapter(musicFiles)
        }
    }

// *************************************************************************************************
// *                                        Functions                                              *
// *************************************************************************************************

    // View holder and adapter for the RecyclerView
    private inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textViewSongNameAlbumList = itemView.findViewById<TextView>(
            R.id.textViewSongNameAlbumList
        )!!
        val textViewArtistNameAlbumList = itemView.findViewById<TextView>(
            R.id.textViewArtistNameAlbumList
        )!!
        var currentPosition = 0
    }

    // Adapter for the RecyclerView
    private inner class SearchFilesAdapter(val musicFiles: List<MusicFile>) :
        RecyclerView.Adapter<ViewHolder>() {
        override fun onCreateViewHolder(
            parent: ViewGroup,
            viewType: Int
        ): ViewHolder {
            val view = layoutInflater.inflate(
                R.layout.layout_item_album_song,
                parent,
                false
            )
            return ViewHolder(view)
        }

        override fun onBindViewHolder(
            holder: ViewHolder,
            position: Int
        ) {
            holder.textViewSongNameAlbumList.text = musicFiles[position].title
            holder.textViewArtistNameAlbumList.text = musicFiles[position].artist
            holder.currentPosition = position
        }

        override fun getItemCount(): Int {
            return musicFiles.size
        }

    }
}