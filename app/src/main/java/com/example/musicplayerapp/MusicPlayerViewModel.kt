package com.example.musicplayerapp

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.musicplayerapp.database.MusicRepository
import kotlinx.coroutines.launch

// Enum to manage the state of the full player sheet
enum class FullPlayerSheetState {
    HIDDEN,
    SHOWN
}

class MusicPlayerViewModel(application: Application) : AndroidViewModel(application) {
    // Initialize the repository
//    private val musicRepository = MusicRepository(application)

    // List of music files
    private val _musicFiles = MutableLiveData<List<MusicFile>>()
    val musicFiles: LiveData<List<MusicFile>> = _musicFiles

    // Variable to hold selected music item
    private val _selectedMusicItem = MutableLiveData<String>()
    val selectedMusicItem: LiveData<String> = _selectedMusicItem

    // State for the full player bottom sheet
    private val _fullPlayerSheetState =
        MutableLiveData(FullPlayerSheetState.HIDDEN)
    val fullPlayerSheetState: LiveData<FullPlayerSheetState> = _fullPlayerSheetState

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
    fun setSelectedMusicItem(item: String) {
        _selectedMusicItem.value = item
    }

    // Update musicFiles
    fun setMusicFiles(files: List<MusicFile>) {
        _musicFiles.value = files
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

}


