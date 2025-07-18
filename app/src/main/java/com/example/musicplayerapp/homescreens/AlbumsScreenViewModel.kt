package com.example.musicplayerapp.homescreens

import androidx.lifecycle.ViewModel
import com.example.musicplayerapp.database.MusicRepository

class AlbumsScreenViewModel : ViewModel() {
    // Get an instance of MusicRepository
    private val musicRepository = MusicRepository()

    // Create a list of artists
    val artists = musicRepository.artists

    // Create a list of albums
    val albums = musicRepository.albums

    // Function to get the number of songs in a folder and output as string for display
    fun getNumberOfSongs(): String {
        return albums.size.toString() + " songs"
    }
}