package com.example.musicplayerapp.listfragments

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.musicplayerapp.ArtistCatalog
import com.example.musicplayerapp.database.MusicRepository
import kotlinx.coroutines.launch

class ArtistAlbumListViewModel(application: Application) : AndroidViewModel(application) {
    // Initialize the repository
    private val musicRepository = MusicRepository

    // Create list of song names
    val songNames = musicRepository.songNames

    // Create a list of artists
    val artistNames = musicRepository.artists

    // List of album names
    val albumNames = musicRepository.albums

    // Variables to hold the number of songs and number of albums
    var numberOfSongs = 0
    var numberOfAlbums = 0

    // Live date to hold the ArtistCatalog list
    private var _artistCatalog = MutableLiveData<List<ArtistCatalog>>()
    val artistCatalog: LiveData<List<ArtistCatalog>> = _artistCatalog

    // Function to output the track number
    fun setTrackNumber(position: Int): String {
        return (position + 1).toString()
    }

    fun concatenateString(number: Int, type: Boolean): String {
        val label = if (type) "albums" else "songs"
        return "$number $label"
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
    fun loadFileInfo(artistName: String) {
        viewModelScope.launch {
            musicRepository.loadAllMusicFiles()
            val artistCatalog = musicRepository.getArtistCatalog(artistName)
            Log.d("ArtistAlbumListViewModel", "Artist Catalog: $artistCatalog")

            numberOfSongs = artistCatalog.size
            numberOfAlbums = artistCatalog.groupBy { it.albumName }.count()
            _artistCatalog.value = artistCatalog

            Log.d("ArtistAlbumListViewModel", "Number of songs: $numberOfSongs, Number of albums: $numberOfAlbums")
        }
    }
}