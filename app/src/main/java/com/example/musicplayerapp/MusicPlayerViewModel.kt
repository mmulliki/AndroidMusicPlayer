package com.example.musicplayerapp

import android.app.Application
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.musicplayerapp.database.MusicRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Enum to manage the state of the full player sheet
enum class FullPlayerSheetState {
    HIDDEN,
    SHOWN
}

// Enum to manage playback state
enum class PlaybackState {
    PLAYING,
    PAUSED,
    STOPPED,
    ERROR
}

// Data class to hold grouped search results.
data class GroupedSearchResults(
    val songMatches: List<MusicFile>,
    val albumMatches: List<MusicFile>,
    val artistMatches: List<MusicFile>
)

class MusicPlayerViewModel(application: Application) : AndroidViewModel(application) {

// *************************************************************************************************
// *                                        Variables                                              *
// *************************************************************************************************

    // Initialize the repository
    private val musicRepository = MusicRepository

    // MediaPlayer instance
    private var mediaPlayer: MediaPlayer? = null

    // List of music files
    private val _musicFiles = MutableLiveData<List<MusicFile>>()
    val musicFiles: LiveData<List<MusicFile>> = _musicFiles

    // LiveData to hold the grouped results of a music search.
    private val _groupedSearchResults = MutableLiveData<GroupedSearchResults>()
    val groupedSearchResults: LiveData<GroupedSearchResults> = _groupedSearchResults

    // Variable to hold selected music item
    private val _selectedMusicItem = MutableLiveData<Songs>()
    val selectedMusicItem: LiveData<Songs> = _selectedMusicItem

    // State for the full player bottom sheet
    private val _fullPlayerSheetState =
        MutableLiveData(FullPlayerSheetState.HIDDEN)
    val fullPlayerSheetState: LiveData<FullPlayerSheetState> = _fullPlayerSheetState

    // LiveData for playback state
    private val _playbackState = MutableLiveData<PlaybackState>()
    val playbackState: LiveData<PlaybackState> = _playbackState

    // LiveData for current playback position
    private val _currentPosition = MutableLiveData<Int>()
    val currentPosition: LiveData<Int> = _currentPosition

    // LiveData for song duration
    private val _duration = MutableLiveData<Int>()
    val duration: LiveData<Int> = _duration

    // Boolean to set shuffle playback
    var isShuffleEnabled = false

    // Boolean to set repeat playback
    var isRepeatEnabled = false

    // ArrayList to hold list of played songs
    val playlistShuffled = ArrayList<Boolean>()

// *************************************************************************************************
// *                                        Functions                                              *
// *************************************************************************************************

    // Called from MiniPlayerFragment to launch the full sheet
    fun requestShowFullPlayer() {
        _fullPlayerSheetState.value = FullPlayerSheetState.SHOWN
    }

    // Called from FullPlayerSheetFragment when it's dismissed (e.g., by dragging)
    // or by a close button within it.
    fun fullPlayerDismissed() {
        _fullPlayerSheetState.value = FullPlayerSheetState.HIDDEN
    }

    // Update selectedMusicItem
    fun setSelectedMusicItem(item: Songs) {
        // Stop any currently playing music and prepare the new song
        _selectedMusicItem.value = item
        stopPlayback()
        prepareMediaPlayer(item.contentUri)
    }

    private fun prepareMediaPlayer(path: String) {
        mediaPlayer?.release() // Release any existing MediaPlayer
        mediaPlayer = MediaPlayer().apply {
            try {
                setDataSource(getApplication(), Uri.parse(path))
                setOnPreparedListener {
                    _duration.postValue(it.duration)
                    // Start playback immediately
                    playPause()
                }
                setOnCompletionListener {
                    if (isShuffleEnabled) {
                        playRandomSong()
                    } else {
                        if (isRepeatEnabled) {
                            repeatCurrentSong()
                        } else {
                            playNextSong()
                        }
                    }
                }
                setOnErrorListener { mp, what, extra ->
                    Log.e("MusicPlayerViewModel", "MediaPlayer error: what $what, extra $extra")
                    _playbackState.postValue(PlaybackState.ERROR)
                    true // True if the error has been handled
                }
                prepareAsync()
            } catch (e: Exception) {
                Log.e("MusicPlayerViewModel", "Error setting data source", e)
                _playbackState.postValue(PlaybackState.ERROR)
            }
        }
    }

    fun playPause() {
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
            _playbackState.value = PlaybackState.PAUSED
        } else {
            mediaPlayer?.start()
            _playbackState.value = PlaybackState.PLAYING
        }
    }

    fun stopPlayback() {
        mediaPlayer?.stop()
        mediaPlayer?.reset() // Reset for future use
        _playbackState.value = PlaybackState.STOPPED
        _currentPosition.value = 0
    }

    fun seekTo(position: Int) {
        mediaPlayer?.seekTo(position)
        _currentPosition.value = position
    }

    // Call this method to update current position regularly for the UI
    fun updateCurrentPosition() {
        viewModelScope.launch {
            while (mediaPlayer?.isPlaying == true) {
                _currentPosition.postValue(mediaPlayer?.currentPosition ?: 0)
                kotlinx.coroutines.delay(1000) // Update every second
            }
        }
    }

    // Gets the current song
    fun getCurrentSong(): Int {
        val currentSong: Songs = _selectedMusicItem.value!!

        // Find the current song index in the playlist & increment it
        val currentSongIndex: Int = musicRepository.currentPlayList!!
            .indexOf(currentSong)
        return currentSongIndex
    }

    // Plays the next song in the play list
    fun playNextSong() {
        var currentSongIndex: Int = getCurrentSong()
        ++currentSongIndex

        // If the index is not out of bounds, play the next song
        if (currentSongIndex < musicRepository.currentPlayList!!.size) {
            setSelectedMusicItem(musicRepository.currentPlayList!![currentSongIndex])
        } else {
            _playbackState.postValue(PlaybackState.STOPPED)
        }
    }

    // Plays the previous song
    fun playPreviousSong() {
        var currentSongIndex: Int = getCurrentSong()
        --currentSongIndex

        // If the index is not out of bounds, play the next song
        if (currentSongIndex >= 0) {
            setSelectedMusicItem(musicRepository.currentPlayList!![currentSongIndex])
        }
    }

    // Plays a random song from the playlist
    fun playRandomSong() {
        // Get the current song index
        val currentSongIndex = getCurrentSong()
        var isNextSong = false
        var nextSongIndex = 0

        // Mark the current song as played
        playlistShuffled[currentSongIndex] = true

        // Check to see if all songs have been played
        if (!playlistShuffled.all { it }) {

            // Get a random number that is not equal to the current song
            while (!isNextSong) {
                // Generate a random number between 0 and the total number of songs
                nextSongIndex = (0 until musicRepository.currentPlayList!!.size).random()

                // If the random index is not the current song, and it hasn't been played before, set it as the next song
                if (nextSongIndex != currentSongIndex && !playlistShuffled[nextSongIndex]) {
                    isNextSong = true
                }
            }

            // Play next song
            setSelectedMusicItem(musicRepository.currentPlayList?.get(nextSongIndex)!!)
        } else {
            Toast.makeText(
                getApplication(),
                "All songs have been played.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Repeat the current song
    fun repeatCurrentSong() {
        val currentSongIndex = getCurrentSong()
        setSelectedMusicItem(musicRepository.currentPlayList!![currentSongIndex])
    }

    // Set the playlist array to keep track of which songs have been played
    fun setPlaylistArray() {
        val playList = MusicRepository.currentPlayList
        for (i in 0 until playList!!.size) {
            playlistShuffled.add(false)
        }
    }

    // Launch MusicPlayerBottomSheet
    fun launchMusicPlayerBottomSheet(song: Songs) {

        // Set the playlist with songs from the current fragment
        setPlaylistArray()

        // Play the selected song
        setSelectedMusicItem(song)

        // Show the Music Player
        requestShowFullPlayer()

    }


    // Load music files
    fun loadMusicFiles() {
        if (_musicFiles.value.isNullOrEmpty()) { // Optional: Load only if not already loaded
//            _isLoading.value = true
            Log.d("MusicPlayerViewModel", "Starting to load music files...")
            viewModelScope.launch {
                try {
                    val loadedFiles = MusicRepository.queryMusicFiles()
                    _musicFiles.postValue(loadedFiles) // Use postValue if calling from a background thread, though viewModelScope is main-safe
                    Log.d(
                        "MusicPlayerViewModel",
                        "Successfully loaded ${loadedFiles.size} music files."
                    )
                } catch (e: Exception) {
                    Log.e("MusicPlayerViewModel", "Error loading music files", e)
                    _musicFiles.postValue(emptyList()) // Post empty list or handle error state
                } finally {
//                    _isLoading.postValue(false)
                }
            }
        } else {
            Log.d("MusicPlayerViewModel", "Music files already loaded or loading. Skipping.")
        }
    }

    // Function that searches _musicFiles for a file that contains a title, artist, song, or album
    // that matches the received string.
    fun searchMusicFiles(searchString: String) {
        viewModelScope.launch(Dispatchers.Default) { // Use a background dispatcher for filtering
            val cleanedSearchString = searchString.trim()
            if (cleanedSearchString.isEmpty()) {
                _groupedSearchResults.postValue(GroupedSearchResults(emptyList(), emptyList(), emptyList()))
                return@launch
            }

            val allFiles = _musicFiles.value ?: emptyList()

            val songMatches = mutableListOf<MusicFile>()
            val albumMatches = mutableListOf<MusicFile>()
            val artistMatches = mutableListOf<MusicFile>()

            allFiles.forEach { file ->
                val titleMatch = file.title?.contains(cleanedSearchString, ignoreCase = true) == true
                val albumMatch = file.album?.contains(cleanedSearchString, ignoreCase = true) == true
                val artistMatch = file.artist?.contains(cleanedSearchString, ignoreCase = true) == true

                if (titleMatch) {
                    songMatches.add(file)
                } else if (albumMatch) {
                    // Add the file to the albumMatches list, only if it's not already in there
                    if (!albumMatches.contains(file)) {
                        albumMatches.add(file)
                    }
                } else if (artistMatch) {
                    // Add the file to the artistMatches list, only if it's not already in there
                    if (!artistMatches.contains(file)) {
                        artistMatches.add(file)
                    }
                }
            }

            // Filter out duplicates and assign to LiveData
            val results = GroupedSearchResults(
                songMatches = songMatches,
                albumMatches = albumMatches.distinctBy { it.albumId },
                artistMatches = artistMatches.distinctBy { it.artist }
            )
            _groupedSearchResults.postValue(results)
        }
    }

    override fun onCleared() {
        super.onCleared()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
