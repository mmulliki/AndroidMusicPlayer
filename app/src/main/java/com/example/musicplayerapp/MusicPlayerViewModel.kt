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
    // State for the full player bottom sheet
    private val _fullPlayerSheetState = MutableLiveData<FullPlayerSheetState>(FullPlayerSheetState.HIDDEN)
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

}


