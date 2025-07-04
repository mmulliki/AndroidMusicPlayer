package com.example.musicplayerapp.homescreens

import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.musicplayerapp.R
import com.example.musicplayerapp.databinding.FragmentFoldersScreenBinding

class FoldersScreen : Fragment() {

    private var _binding: FragmentFoldersScreenBinding? = null
    private val binding get() = _binding!!

    private val viewModel: FoldersScreenViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFoldersScreenBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Set up the RecyclerView
        binding.recyclerViewFolderList.layoutManager = LinearLayoutManager(context)
        // Create a RecyclerView adapter and set it to the RecyclerView
        val adapter = FoldersScreenAdapter(viewModel.folders, viewModel.filePaths)
       binding.recyclerViewFolderList.adapter = adapter
    }


    // Create a ViewHolder for each item in the RecyclerView
    private inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textViewFolderName: TextView = itemView.findViewById(R.id.textViewNameOfArtist)
        val textViewNumOfSongs: TextView = itemView.findViewById(R.id.textViewNumberOfAlbums)
        val textViewFilePath: TextView = itemView.findViewById(R.id.textViewNumberOfSongs)
    }
    private inner class FoldersScreenAdapter(val folders: List<String>, val filePaths: List<String>) :
        RecyclerView.Adapter<ViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = layoutInflater.inflate(R.layout.layout_folder_item, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.textViewFolderName.text = folders[position]
            holder.textViewNumOfSongs.text = viewModel.getNumberOfSongs()
            holder.textViewFilePath.text = viewModel.getShortenedFilePath(
                filePaths[position],
                20
            )
        }

        override fun getItemCount(): Int {
            return folders.size
        }

    }


}