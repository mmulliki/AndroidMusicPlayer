package com.example.musicplayerapp.listfragments

import androidx.lifecycle.ViewModel
import com.example.musicplayerapp.database.MusicRepository

class FolderListFragmentViewModel : ViewModel() {
    // Get an instance of MusicRepository
    private val musicRepository = MusicRepository()

    // Create list of song names
//    val songNames = listOf("Song 1", "Song 2", "Song 3", "Song 4")
    val songNames = musicRepository.songNames

    // Create a list of artists
//    val artistNames = listOf("Alice in Chains", "Def Leppard", "Metallica", "Scorpions")
    val artistNames = musicRepository.artistNames

    // Create a list of albums
//    val albums = listOf("Dirt", "Hysteria", "Master of Puppets", "Sting in the Tail")
    val albums = musicRepository.albums

    // Function to output the song name
    fun getAdjustedIndex(position: Int): Int {
        // Increase position by 1 to account for 0-based indexing, then calculate modulo. Assign
        // modulo to adjustedPosition variable.
        return position % songNames.size
    }
}