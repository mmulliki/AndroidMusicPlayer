package com.example.musicplayerapp.homescreens

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.musicplayerapp.Folders
import com.example.musicplayerapp.MusicFolder
import com.example.musicplayerapp.database.MusicRepository
import kotlinx.coroutines.launch

class FoldersScreenViewModel(application: Application) : AndroidViewModel(application) {
    // Initialize the repository
    private val musicRepository = MusicRepository

    // Create a list of folders
    val folders = musicRepository.folders

    private val _folderClass = MutableLiveData<List<MusicFolder>>()
    val folderClass: LiveData<List<MusicFolder>> = _folderClass

    // Function to get the number of songs in a folder and output as string for display
//    fun getNumberOfSongs(): String {
////        return folders.size.toString() + " songs"
//        return folderClass.value?.folders?.size.toString() + " songs"
//    }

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
                musicRepository.loadAllMusicFiles()                // Test getAllFolders()
                val musicFolders = musicRepository.getAllFolders()
                _folderClass.postValue(musicFolders)
//                val folders = musicRepository.getMusicFolders()
//                Log.d("FoldersScreenViewModel", "Folders count: ${folders.size}")
//                Log.d("FoldersScreenViewModel", "Folders name: $folders")
//                val filePaths = musicRepository.getFolderFilePath()
//                Log.d("FoldersScreenViewModel", "File paths count: ${filePaths.size}")
//                Log.d("FoldersScreenViewModel", "File paths name: $filePaths")
//                val folderClass = Folders(folders, filePaths)
//                _folderClass.postValue(folderClass)


            } catch (e: Exception) {
                // Handle the exception
                e.printStackTrace()
            } finally {

            }
        }
    }

}