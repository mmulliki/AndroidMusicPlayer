package com.example.musicplayerapp.homescreens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.musicplayerapp.database.MusicRepository

class ArtistsScreenViewModel(application: Application) : AndroidViewModel(application) {
    // Initialize the repository
    private val musicRepository = MusicRepository(application)

    // Create a list of artists
//    val artists = listOf("Alice in Chains", "Def Leppard", "Metallica", "Scorpions")
    val artists = musicRepository.artists

    // Create a list of albums
//    val albums = listOf("Dirt", "Hysteria", "Master of Puppets", "Sting in the Tail")
    val albums = musicRepository.albums

    // Function to get the number of songs in a folder and output as string for display
    fun getNumberOfSongs(): String {
        return artists.size.toString() + " songs"
    }

    fun getNumberOfAlbums(): String {
        return albums.size.toString() + " albums"
    }
}