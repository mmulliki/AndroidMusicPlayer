package com.example.musicplayerapp.listfragments

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.musicplayerapp.database.MusicRepository

class ArtistAlbumListViewModel(application: Application) : AndroidViewModel(application) {
    // Initialize the repository
    private val musicRepository = MusicRepository(application)

    // Create list of song names
    val songNames = musicRepository.songNames

    // Create a list of artists
    val artistNames = musicRepository.artists

    // List of album names
    val albumNames = musicRepository.albums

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

    // Create a function that shortens the file path string to a maximum number of characters,
    // using ellipsis to indicate that the string has been shortened
    fun getShortenedFilePath(filePath: String, maxLength: Int): String {
        return if (filePath.length > maxLength) {
            filePath.substring(0, maxLength - 3) + "..."
        } else {
            filePath
        }
    }

}