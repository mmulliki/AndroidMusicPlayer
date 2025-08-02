package com.example.musicplayerapp.homescreens

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.musicplayerapp.Folders
import com.example.musicplayerapp.database.MusicRepository
import kotlinx.coroutines.launch

class FoldersScreenViewModel(application: Application) : AndroidViewModel(application) {
    // Initialize the repository
    private val musicRepository = MusicRepository

    // Create a list of folders
    val folders = musicRepository.folders
    private val _musicFolders = MutableLiveData<List<String>>()
    val musicFolders: LiveData<List<String>> = _musicFolders

    // Create a list of file paths
    val filePaths = musicRepository.filePaths
//    private val _filePaths = MutableLiveData<List<String>>()
//    val filePaths: LiveData<List<String>> = _filePaths

    private val _folderClass = MutableLiveData<Folders>()
    val folderClass: LiveData<Folders> = _folderClass

    // Function to get the number of songs in a folder and output as string for display
    fun getNumberOfSongs(): String {
//        return folders.size.toString() + " songs"
        return folderClass.value?.folders?.size.toString() + " songs"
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

    fun loadFileInfo() {
        viewModelScope.launch {
            try {
                musicRepository.loadAllMusicFiles()
                val folders = musicRepository.getMusicFolders()
                Log.d("FoldersScreenViewModel", "Folders count: ${folders.size}")
                Log.d("FoldersScreenViewModel", "Folders name: $folders")
                val filePaths = musicRepository.getFolderFilePath()
                Log.d("FoldersScreenViewModel", "File paths count: ${filePaths.size}")
                Log.d("FoldersScreenViewModel", "File paths name: $filePaths")
                val folderClass = Folders(folders, filePaths)
                _folderClass.postValue(folderClass)

            } catch (e: Exception) {
                // Handle the exception
                e.printStackTrace()
            } finally {

            }
        }
    }

}