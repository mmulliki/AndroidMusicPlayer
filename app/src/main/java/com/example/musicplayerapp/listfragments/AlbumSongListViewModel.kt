package com.example.musicplayerapp.listfragments

import androidx.lifecycle.ViewModel
import com.example.musicplayerapp.database.MusicRepository

class AlbumSongListViewModel : ViewModel() {
    // Get an instance of MusicRepository
    private val musicRepository = MusicRepository()

    // Create list of song names
    val songNames = musicRepository.songNames

    // Create a list of artists
    val artistNames = musicRepository.artistNames

    // Function to output the track number
    fun setTrackNumber(position: Int): String {
        return (position + 1).toString()
    }

    // Function to output the song name
    fun getAdjustedIndex(position: Int): Int {
        // Increase position by 1 to account for 0-based indexing, then calculate modulo. Assign
        // modulo to adjustedPosition variable.
        return position % songNames.size
    }
}
