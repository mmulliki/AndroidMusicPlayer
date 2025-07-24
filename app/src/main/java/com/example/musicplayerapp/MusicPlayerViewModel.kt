package com.example.musicplayerapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

// Enum to manage the state of the full player sheet
enum class FullPlayerSheetState {
    HIDDEN,
    SHOWN
}

class MusicPlayerViewModel : ViewModel() {
    // List of music files
    private val _musicFiles = MutableLiveData<List<MusicFile>>()
    val musicFiles: LiveData<List<MusicFile>> = _musicFiles

    // Variable to hold selected music item
    private val _selectedMusicItem = MutableLiveData<String>()
    val selectedMusicItem: LiveData<String> = _selectedMusicItem

    // State for the full player bottom sheet
    private val _fullPlayerSheetState =
        MutableLiveData<FullPlayerSheetState>(FullPlayerSheetState.HIDDEN)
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
}


