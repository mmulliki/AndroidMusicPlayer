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

class AlbumSongListViewModel(application: Application) : AndroidViewModel(application) {

// *************************************************************************************************
// *                                        Variables                                              *
// *************************************************************************************************

    // Initialize the repository
    private val musicRepository = MusicRepository

    // Live data for the list of songs
    private val _listOfSongs = MutableLiveData<List<Songs>>()
    val listOfSongs: LiveData<List<Songs>> = _listOfSongs

// *************************************************************************************************
// *                                        Functions                                              *
// *************************************************************************************************

    fun getAlbumName(filePath: String): String {
        val parts = filePath.split("/")
        return parts.last()
    }

    fun loadFileInfo(filePath: String) {
        viewModelScope.launch {
            try {
                musicRepository.loadAllMusicFiles()
                val songs = musicRepository.getSongsInFolder(filePath)
                _listOfSongs.value = songs
                musicRepository.currentPlayList = songs
            } catch (e: Exception) {
                // Handle the exception
                e.printStackTrace()
            }
        }
    }

}
