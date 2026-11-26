package com.example.musicplayerapp

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.musicplayerapp.databinding.FragmentSearchFilesBinding

class SearchFilesFragment : Fragment() {

    private val musicPlayerViewModel: MusicPlayerViewModel by activityViewModels()
    private var _binding: FragmentSearchFilesBinding? = null
    private val binding get() = _binding!!

    private lateinit var searchAdapter: SearchFilesAdapter

    private val speechRecognizerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            val spokenText = data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spokenText.isNullOrBlank()) {
                binding.editTextSearchFiles.setText(spokenText)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchFilesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearch()
        observeSearchResults()
    }

    private fun setupRecyclerView() {
        searchAdapter = SearchFilesAdapter()
        binding.recyclerViewSearchFiles.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = searchAdapter
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupSearch() {
        binding.editTextSearchFiles.addTextChangedListener { text ->
            musicPlayerViewModel.searchMusicFiles(text.toString())
        }

        binding.editTextSearchFiles.setOnTouchListener {
            _, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                if (event.rawX >= (binding.editTextSearchFiles.right - binding.editTextSearchFiles.compoundDrawables[2].bounds.width())) {
                    launchVoiceInput()
                    return@setOnTouchListener true
                }
            }
            false
        }
    }

    private fun launchVoiceInput() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to search")
        speechRecognizerLauncher.launch(intent)
    }

    private fun observeSearchResults() {
        musicPlayerViewModel.groupedSearchResults.observe(viewLifecycleOwner) { results ->
            val items = mutableListOf<Any>()

            if (results.songMatches.isNotEmpty()) {
                items.add("Songs")
                items.addAll(results.songMatches)
            }

            if (results.albumMatches.isNotEmpty()) {
                items.add("Albums")
                items.addAll(results.albumMatches)
            }

            if (results.artistMatches.isNotEmpty()) {
                items.add("Artists")
                items.addAll(results.artistMatches)
            }

            searchAdapter.submitList(items)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null

        // Clear the musicPlayerViewModel's search results when the fragment is destroyed
        musicPlayerViewModel.searchMusicFiles("")
    }

    private inner class SearchFilesAdapter(
        private var items: List<Any> = emptyList()
    ) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

        private val VIEW_TYPE_HEADER = 0
        private val VIEW_TYPE_SONG = 1

        private var currentHeader = "Songs"
        private var currentPosition = 0

        fun submitList(newItems: List<Any>) {
            items = newItems
            notifyDataSetChanged() // Consider using DiffUtil for better performance
        }

        override fun getItemViewType(position: Int): Int {
            return when (items[position]) {
                is String -> VIEW_TYPE_HEADER
                is MusicFile -> VIEW_TYPE_SONG
                else -> throw IllegalArgumentException("Invalid type of data at position $position")
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            return if (viewType == VIEW_TYPE_HEADER) {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.layout_item_search_header, parent, false)
                HeaderViewHolder(view)
            } else {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.layout_search_item_general, parent, false)
                SongViewHolder(view)
            }
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            // If the current index position is a header, set the text of the header TextView
            // Otherwise, set the text of the song TextView
            if (holder is HeaderViewHolder) {
                val header = items[position] as String
                holder.headerTextView.text = header
                currentHeader = header
            } else if (holder is SongViewHolder) {
                val musicFile = items[position] as MusicFile
                holder.textViewItemName.text = when (currentHeader) {
                    "Songs" -> musicFile.title
                    "Albums" -> musicFile.album
                    "Artists" -> musicFile.artist
                    else -> musicFile.title
                }
                holder.currentPosition = position
                holder.sectionHeader = currentHeader
            }
        }

        override fun getItemCount(): Int = items.size

        inner class HeaderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val headerTextView: TextView = itemView.findViewById(R.id.textViewSearchHeader)
        }

        inner class SongViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val textViewItemName: TextView = itemView.findViewById(R.id.textViewItemName)

            // Variable to hold the header of the current section
            var sectionHeader = ""

            // Variable to hold the current index position
            var currentPosition = 0


            init {
                // Set up click listener for each item in the RecyclerView
                itemView.setOnClickListener {
                    // Get the current file or header based on the section header
                    val songFile = items[currentPosition] as MusicFile

                    // Navigate to the appropriate fragment based on the section header
                    if (sectionHeader == "Songs") {
                        val song = Songs(
                            title = songFile.title?.takeIf { it.isNotBlank() } ?: "Unknown title",
                            artist = songFile.artist?.takeIf { it.isNotBlank() } ?: "Unknown artist",
                            contentUri = songFile.contentUri.toString()
                        )
                        musicPlayerViewModel.launchMusicPlayerBottomSheet(song)
                    } else {
                        when (sectionHeader) {
                            "Albums" -> {
                                val albumId = songFile.albumId?.takeIf { it != 0L }
                                    ?: return@setOnClickListener
                                val action = SearchFilesFragmentDirections
                                    .actionSearchFilesFragmentToAlbumSongListFragment(albumId)
                                findNavController().navigate(action)
                            }

                            "Artists" -> {
                                val artistName = songFile.artist?.takeIf { it.isNotBlank() }
                                    ?: return@setOnClickListener
                                val action = SearchFilesFragmentDirections
                                    .actionSearchFilesFragmentToArtistAlbumListFragment(artistName)
                                findNavController().navigate(action)
                            }
                        }

                    }
                }
            }
        }
    }
}
