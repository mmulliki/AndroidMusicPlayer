package com.example.musicplayerapp.homescreens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.musicplayerapp.Album
import com.example.musicplayerapp.database.MusicRepository
import kotlinx.coroutines.launch

class AlbumsScreenViewModel(application: Application) : AndroidViewModel(application) {
    // Initialize the repository
    private val musicRepository = MusicRepository

    // Create a list of artists
    val artists = musicRepository.artists

    // Create a list of albums
//    val albums = musicRepository.albums

    // LiveData to update and observe the list of albums
    private val _albums = MutableLiveData<List<Album>>()
    val albums: LiveData<List<Album>> = _albums


    // Function to get the number of songs in a folder and output as string for display
//    fun getNumberOfSongs(): String {
//        return albums.size.toString() + " songs"
////        return albums.value.toString() + " songs"
//    }

    fun loadAlbumsInfo() {
        viewModelScope.launch {
            musicRepository.loadAllMusicFiles()
            _albums.postValue(musicRepository.getAllAlbums())
        }
    }
}