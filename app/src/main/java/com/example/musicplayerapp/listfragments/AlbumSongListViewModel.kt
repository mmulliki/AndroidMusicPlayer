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

    // Live data for the album name and its songs
    private val _albumName = MutableLiveData<String>()
    val albumName: LiveData<String> = _albumName
    private val _listOfSongs = MutableLiveData<List<Songs>>()
    val listOfSongs: LiveData<List<Songs>> = _listOfSongs

// *************************************************************************************************
// *                                        Functions                                              *
// *************************************************************************************************

    fun loadFileInfo(albumId: Long) {
        viewModelScope.launch {
            try {
                musicRepository.loadAllMusicFiles()
                val songs = musicRepository.getSongsInAlbum(albumId)
                _albumName.value = musicRepository.getAlbumName(albumId)
                _listOfSongs.value = songs
                musicRepository.currentPlayList = songs
            } catch (e: Exception) {
                // Handle the exception
                e.printStackTrace()
                _albumName.value = ""
                _listOfSongs.value = emptyList()
                musicRepository.currentPlayList = emptyList()
            }
        }
    }

}
