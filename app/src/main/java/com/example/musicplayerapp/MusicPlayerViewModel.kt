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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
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

    // MediaPlayer instance and its asynchronous preparation state
    private var mediaPlayer: MediaPlayer? = null
    private var isPlayerPrepared = false
    private var playWhenPrepared = false
    private var positionUpdateJob: Job? = null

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

    // Playback uses a snapshot so browsing another screen cannot replace its queue.
    private var playbackPlaylist: List<Songs> = emptyList()

    // Tracks which entries in the active playback queue have played during shuffle.
    private val playlistShuffled = ArrayList<Boolean>()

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

    // Update selectedMusicItem and start preparing its player.
    fun setSelectedMusicItem(item: Songs) {
        releaseMediaPlayer()
        _selectedMusicItem.value = item
        _currentPosition.value = 0
        _duration.value = 0
        _playbackState.value = PlaybackState.STOPPED
        playWhenPrepared = true
        prepareMediaPlayer(item.contentUri)
    }

    private fun prepareMediaPlayer(path: String) {
        val player = MediaPlayer()
        mediaPlayer = player

        try {
            player.setDataSource(getApplication(), Uri.parse(path))
            player.setOnPreparedListener { preparedPlayer ->
                if (mediaPlayer !== preparedPlayer) return@setOnPreparedListener
                isPlayerPrepared = true
                _duration.value = preparedPlayer.duration
                if (playWhenPrepared) {
                    startPlayback(preparedPlayer)
                } else {
                    _playbackState.value = PlaybackState.PAUSED
                }
            }
            player.setOnCompletionListener { completedPlayer ->
                if (mediaPlayer !== completedPlayer) return@setOnCompletionListener
                stopPositionUpdates()
                if (isShuffleEnabled) {
                    playRandomSong()
                } else if (isRepeatEnabled) {
                    repeatCurrentSong()
                } else {
                    playNextSong()
                }
            }
            player.setOnErrorListener { failedPlayer, what, extra ->
                handlePlaybackError(
                    failedPlayer,
                    "MediaPlayer error: what $what, extra $extra"
                )
                true
            }
            player.prepareAsync()
        } catch (e: Exception) {
            handlePlaybackError(player, "Error preparing media source", e)
        }
    }

    private fun handlePlaybackError(
        player: MediaPlayer,
        message: String,
        error: Throwable? = null
    ) {
        if (mediaPlayer !== player) return
        if (error == null) {
            Log.e("MusicPlayerViewModel", message)
        } else {
            Log.e("MusicPlayerViewModel", message, error)
        }
        releaseMediaPlayer()
        playWhenPrepared = false
        _currentPosition.value = 0
        _duration.value = 0
        _playbackState.value = PlaybackState.ERROR
    }

    private fun startPlayback(player: MediaPlayer) {
        if (mediaPlayer !== player || !isPlayerPrepared) return
        try {
            player.start()
            _playbackState.value = PlaybackState.PLAYING
        } catch (e: IllegalStateException) {
            handlePlaybackError(player, "Unable to start playback", e)
        }
    }

    fun playPause() {
        val player = mediaPlayer
        if (player == null) {
            val selectedSong = _selectedMusicItem.value ?: return
            playWhenPrepared = true
            prepareMediaPlayer(selectedSong.contentUri)
            return
        }
        if (!isPlayerPrepared) {
            playWhenPrepared = !playWhenPrepared
            _playbackState.value = if (playWhenPrepared) PlaybackState.STOPPED else PlaybackState.PAUSED
            return
        }

        try {
            if (player.isPlaying) {
                player.pause()
                playWhenPrepared = false
                stopPositionUpdates()
                _playbackState.value = PlaybackState.PAUSED
            } else {
                playWhenPrepared = true
                startPlayback(player)
            }
        } catch (e: IllegalStateException) {
            handlePlaybackError(player, "Unable to toggle playback", e)
        }
    }

    fun stopPlayback() {
        releaseMediaPlayer()
        playWhenPrepared = false
        _playbackState.value = PlaybackState.STOPPED
        _currentPosition.value = 0
        _duration.value = 0
    }

    private fun releaseMediaPlayer() {
        stopPositionUpdates()
        val oldPlayer = mediaPlayer
        mediaPlayer = null
        isPlayerPrepared = false
        if (oldPlayer != null) {
            runCatching {
                oldPlayer.setOnPreparedListener(null)
                oldPlayer.setOnCompletionListener(null)
                oldPlayer.setOnErrorListener(null)
                oldPlayer.release()
            }
        }
    }

    private fun stopPositionUpdates() {
        positionUpdateJob?.cancel()
        positionUpdateJob = null
    }

    fun seekTo(position: Int) {
        val player = mediaPlayer
        if (!isPlayerPrepared || player == null) return
        // Seeking to the exact duration can trigger MediaPlayer completion immediately.
        val lastSeekablePosition = (player.duration - 1).coerceAtLeast(0)
        val safePosition = position.coerceIn(0, lastSeekablePosition)
        try {
            player.seekTo(safePosition)
            _currentPosition.value = safePosition
        } catch (e: IllegalStateException) {
            handlePlaybackError(player, "Unable to seek", e)
        }
    }

    // Keep a single progress polling job for the active player.
    fun updateCurrentPosition() {
        val player = mediaPlayer ?: return
        if (!isPlayerPrepared) return
        try {
            if (!player.isPlaying) return
        } catch (e: IllegalStateException) {
            handlePlaybackError(player, "Unable to check playback state", e)
            return
        }
        if (positionUpdateJob?.isActive == true) return
        positionUpdateJob = viewModelScope.launch {
            try {
                while (isActive && mediaPlayer === player && player.isPlaying) {
                    _currentPosition.value = player.currentPosition
                    delay(1000)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IllegalStateException) {
                handlePlaybackError(player, "Unable to update playback position", e)
            }
        }
    }

    // Gets the current song index, or -1 if the song is not in the active playlist.
    fun getCurrentSong(): Int {
        val currentSong = _selectedMusicItem.value ?: return -1
        return playbackPlaylist.indexOf(currentSong)
    }

    // Plays the next song in the active playlist, if one exists.
    fun playNextSong() {
        val playlist = playbackPlaylist
        if (playlist.isEmpty()) {
            _playbackState.value = PlaybackState.STOPPED
            return
        }
        val nextIndex = getCurrentSong() + 1
        if (nextIndex in playlist.indices) {
            setSelectedMusicItem(playlist[nextIndex])
        } else {
            stopPlayback()
        }
    }

    // Plays the previous song in the active playlist, if one exists.
    fun playPreviousSong() {
        val playlist = playbackPlaylist
        val previousIndex = getCurrentSong() - 1
        if (previousIndex in playlist.indices) {
            setSelectedMusicItem(playlist[previousIndex])
        }
    }

    // Plays an unplayed random entry without relying on an unbounded retry loop.
    fun playRandomSong() {
        val playlist = playbackPlaylist
        val currentSongIndex = getCurrentSong()
        if (playlist.isEmpty() || currentSongIndex !in playlist.indices) return

        if (playlistShuffled.size != playlist.size) {
            setPlaylistArray()
        }
        playlistShuffled[currentSongIndex] = true
        val candidates = playlist.indices.filter { index ->
            index != currentSongIndex && !playlistShuffled[index]
        }
        val nextSongIndex = candidates.randomOrNull()
        if (nextSongIndex == null) {
            Toast.makeText(
                getApplication(),
                "All songs have been played.",
                Toast.LENGTH_SHORT
            ).show()
            stopPlayback()
            return
        }
        setSelectedMusicItem(playlist[nextSongIndex])
    }

    // Repeat the selected song without depending on its playlist index.
    fun repeatCurrentSong() {
        _selectedMusicItem.value?.let(::setSelectedMusicItem)
    }

    // Reset shuffle history to match the active playlist.
    fun setPlaylistArray() {
        playlistShuffled.clear()
        repeat(playbackPlaylist.size) {
            playlistShuffled.add(false)
        }
    }

    // Launch MusicPlayerBottomSheet
    fun launchMusicPlayerBottomSheet(song: Songs) {

        // Snapshot the queue associated with this selection. If the selected song
        // is not in the repository's current queue (for example, a search result),
        // use a single-song queue instead of an unrelated stale playlist.
        val currentQueue = musicRepository.currentPlayList.orEmpty().toList()
        playbackPlaylist = if (song in currentQueue) currentQueue else listOf(song)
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
        releaseMediaPlayer()
        super.onCleared()
    }
}
