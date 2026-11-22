package com.example.musicplayerapp.listfragments

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.musicplayerapp.AlbumCatalog
import com.example.musicplayerapp.ArtistCatalog
import com.example.musicplayerapp.Songs
import com.example.musicplayerapp.database.MusicRepository
import kotlinx.coroutines.launch

class ArtistAlbumListViewModel(application: Application) : AndroidViewModel(application) {

// *************************************************************************************************
// *                                        Variables                                              *
// *************************************************************************************************

    // Initialize the repository
    private val musicRepository = MusicRepository

    // Variables to hold the number of songs and number of albums
    var numberOfSongs = 0
    var numberOfAlbums = 0

    // List to hold the album catalog
    var albumCatalog: List<AlbumCatalog> = emptyList()

    // Live date to hold the ArtistCatalog list
    private var _artistCatalog = MutableLiveData<List<ArtistCatalog>>()
    val artistCatalog: LiveData<List<ArtistCatalog>> = _artistCatalog

// *************************************************************************************************
// *                                        Functions                                              *
// *************************************************************************************************

    // Function to output the track number
    fun setTrackNumber(position: Int): String {
        return (position + 1).toString()
    }

    fun concatenateString(number: Int, type: Boolean): String {
        val label = if (type) "albums" else "songs"
        return "$number $label"
    }

    fun loadFileInfo(artistName: String) {
        viewModelScope.launch {
            // Load all music files from cache
            musicRepository.loadAllMusicFiles()

            // Get all the songs by the selected artist
            val artistCatalog = musicRepository.getArtistCatalog(artistName)

            // Get the number of songs and albums
            numberOfSongs = artistCatalog.size
            numberOfAlbums = artistCatalog.groupBy { it.albumId }.count()

            // Group album tracks by their MediaStore album ID, not by folder or name.
            val albumSongs = artistCatalog.groupBy { it.albumId }
            albumCatalog = albumSongs.mapNotNull { (albumId, songsInAlbum) ->
                val firstSong = songsInAlbum.firstOrNull() ?: return@mapNotNull null
                AlbumCatalog(
                    albumId = albumId,
                    albumName = firstSong.albumName,
                    numberOfSongs = songsInAlbum.size,
                    filePath = firstSong.filePath
                )
            }

            // Map the list of songs to the MusicRepository.currentPlayList
            musicRepository.currentPlayList = artistCatalog.map {
                Songs(it.songTitle, it.artistName, it.contentUri)
            }

            // Post the artist catalog to the LiveData
            _artistCatalog.postValue(artistCatalog)
        }
    }
}