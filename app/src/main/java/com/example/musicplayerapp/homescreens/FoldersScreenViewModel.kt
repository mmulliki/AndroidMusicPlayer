package com.example.musicplayerapp.homescreens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.musicplayerapp.database.MusicRepository

class FoldersScreenViewModel(application: Application) : AndroidViewModel(application) {
    // Initialize the repository
    private val musicRepository = MusicRepository(application)

    // Create a list of folders
    val folders = musicRepository.folders

    // Create a list of file paths
    val filePaths = musicRepository.filePaths

    // Function to get the number of songs in a folder and output as string for display
    fun getNumberOfSongs(): String {
        return folders.size.toString() + " songs"
    }

    // Create a function that shortens the file path string to a maximum number of characters,
    // using ellipsis to indicate that the string has been shortened
    fun getShortenedFilePath(filePath: String, maxLength: Int): String {
        return if (filePath.length > maxLength) {
            filePath.substring(0, maxLength - 3) + "..."
        } else {
            filePath
        }
    }

}