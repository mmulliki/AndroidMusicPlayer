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

    // LiveData to update and observe the list of albums
    private val _albums = MutableLiveData<List<Album>>()
    val albums: LiveData<List<Album>> = _albums

    fun loadAlbumsInfo() {
        viewModelScope.launch {
            musicRepository.loadAllMusicFiles()
            _albums.postValue(musicRepository.getAllAlbums())
        }
    }
}