package com.example.musicplayerapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

// Enum to represent desired bottom sheet states more clearly
enum class PlayerSystemState {
    EXPANDED,
    COLLAPSED,
    HIDDEN
}

class MusicPlayerViewModel : ViewModel() {
    private val _playerSystemState = MutableLiveData<PlayerSystemState>(PlayerSystemState.HIDDEN)
    val playerSystemState: LiveData<PlayerSystemState> = _playerSystemState

    fun showMiniPlayer() {
        _playerSystemState.value = PlayerSystemState.COLLAPSED
    }

    fun expandFullPlayer() {
        if (_playerSystemState.value == PlayerSystemState.COLLAPSED) {
            _playerSystemState.value = PlayerSystemState.EXPANDED
        }
    }

    fun collapseToMiniPlayer() {
        if (_playerSystemState.value == PlayerSystemState.EXPANDED) {
            _playerSystemState.value = PlayerSystemState.COLLAPSED
        }
    }

    fun hidePlayer() {
        _playerSystemState.value = PlayerSystemState.HIDDEN
    }

    // Called by MainActivity when sheet is dragged by user
    fun userChangedSheetState(newStateFromDrag: PlayerSystemState) {
        if (_playerSystemState.value != newStateFromDrag) {
            _playerSystemState.value = newStateFromDrag
        }
    }
}


