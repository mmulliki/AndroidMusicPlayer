package com.example.musicplayerapp.listfragments

import androidx.lifecycle.ViewModel

class FolderListFragmentViewModel : ViewModel() {
    // Create list of song names
    val songNames = listOf("Song 1", "Song 2", "Song 3", "Song 4")

    // Create a list of album names
    private val albumNames = listOf("Album 1", "Album 2", "Album 3")

    // Create a list of folders
    val folders = listOf("Alice in Chains/All", "Def Leppard/All", "Metallica/All", "Scorpions/All")

    // Create a list of artists
    val artistNames = listOf("Alice in Chains", "Def Leppard", "Metallica", "Scorpions")

    // Create a list of albums
    val albums = listOf("Dirt", "Hysteria", "Master of Puppets", "Sting in the Tail")

    // Function to output the song name
    fun getAdjustedIndex(position: Int): Int {
        // Increase position by 1 to account for 0-based indexing, then calculate modulo. Assign
        // modulo to adjustedPosition variable.
        return position % songNames.size
    }
}