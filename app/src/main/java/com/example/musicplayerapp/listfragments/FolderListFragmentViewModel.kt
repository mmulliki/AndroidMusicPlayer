package com.example.musicplayerapp.listfragments

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.musicplayerapp.Songs
import com.example.musicplayerapp.database.MusicRepository
import kotlinx.coroutines.launch

class FolderListFragmentViewModel(application: Application) : AndroidViewModel(application) {
    // Initialize the repository
    private val musicRepository = MusicRepository

    val songNames = musicRepository.songNames

    val albums = musicRepository.albums

    // Variable to hold the list of songs
    private val _listOfSongs = MutableLiveData<List<Songs>>()
    val listOfSongs: LiveData<List<Songs>> = _listOfSongs

    // Function to output the song name
    fun getAdjustedIndex(position: Int): Int {
        // Increase position by 1 to account for 0-based indexing, then calculate modulo. Assign
        // modulo to adjustedPosition variable.
        return position % songNames.size
    }

    // Get the number of files in the folder
    fun getNumberOfSongs(): String {
//        return songNames.size
        val string = _listOfSongs.value?.size.toString() + " songs"
        return string
    }

    // Function that takes the file path, and returns the last part of the path
    fun getAlbumName(filePath: String): String {
        Log.d("FolderListFragmentViewModel", "File path: $filePath")
        val parts = filePath.split("/")
        return parts.last()
    }

    fun loadFileInfo(contentUri: String) {
        viewModelScope.launch {
            try {
                musicRepository.loadAllMusicFiles()
                val songs = musicRepository.getSongsInFolder(contentUri)
                _listOfSongs.value = songs
                Log.d("FolderListFragmentViewModel", "Songs in folder: $songs")
            } catch (e: Exception) {
                // Handle the exception
                e.printStackTrace()
            } finally {

            }
        }
    }
}