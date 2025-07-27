package com.example.musicplayerapp.homescreens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.musicplayerapp.database.MusicRepository

class AlbumsScreenViewModel(application: Application) : AndroidViewModel(application) {
    // Initialize the repository
    private val musicRepository = MusicRepository(application)

    // Create a list of artists
    val artists = musicRepository.artists

    // Create a list of albums
    val albums = musicRepository.albums

    // Function to get the number of songs in a folder and output as string for display
    fun getNumberOfSongs(): String {
        return albums.size.toString() + " songs"
    }
}