package com.example.musicplayerapp.homescreens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.musicplayerapp.Artist
import com.example.musicplayerapp.database.MusicRepository
import kotlinx.coroutines.launch

class ArtistsScreenViewModel(application: Application) : AndroidViewModel(application) {
    // Initialize the repository
    private val musicRepository = MusicRepository

    // Create a list of artists
//    val artists = listOf("Alice in Chains", "Def Leppard", "Metallica", "Scorpions")
//    val artists = musicRepository.artists

    // Create a list of albums
//    val albums = listOf("Dirt", "Hysteria", "Master of Puppets", "Sting in the Tail")
    val albums = musicRepository.albums

    // Live date to hold the list of artists
    private val _artists = MutableLiveData<List<Artist>>()
    val artists: LiveData<List<Artist>> = _artists

//     Function to get the number of songs in a folder and output as string for display
//    fun getNumberOfSongs(): String {
//        return artists.size.toString() + " songs"
//    }

    fun concatenateString(number: Int, type: Boolean): String {
        val label = if (type) "albums" else "songs"
        return "$number $label"
    }

    // Function to load the file information
    fun loadFileInfo() {
        viewModelScope.launch {
            try {
                _artists.postValue(musicRepository.getAllArtists())
            } catch (e: Exception) {
                // Handle the exception
                e.printStackTrace()
            }
        }
    }
}