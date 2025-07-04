package com.example.musicplayerapp.homescreens

import androidx.lifecycle.ViewModel

class ArtistsScreenViewModel : ViewModel() {
    // Create a list of artists
    val artists = listOf("Alice in Chains", "Def Leppard", "Metallica", "Scorpions")

    // Create a list of albums
    val albums = listOf("Dirt", "Hysteria", "Master of Puppets", "Sting in the Tail")


    // Function to get the number of songs in a folder and output as string for display
    fun getNumberOfSongs(): String {
        return artists.size.toString() + " songs"
    }

    fun getNumberOfAlbums(): String {
        return albums.size.toString() + " albums"
    }
}