package com.example.musicplayerapp.listfragments

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.musicplayerapp.database.MusicRepository

class AlbumSongListViewModel(application: Application) : AndroidViewModel(application) {
    // Initialize the repository
    private val musicRepository = MusicRepository(application)

    // Create list of song names
    val songNames = musicRepository.songNames

    // Create a list of artists
    val artistNames = musicRepository.artists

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
