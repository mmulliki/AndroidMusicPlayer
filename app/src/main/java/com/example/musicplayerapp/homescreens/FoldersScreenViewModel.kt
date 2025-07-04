package com.example.musicplayerapp.homescreens

import androidx.lifecycle.ViewModel

class FoldersScreenViewModel : ViewModel() {
    // Create a list of folders
    val folders = listOf("Alice in Chains/All", "Def Leppard/All", "Metallica/All", "Scorpions/All")



    // Create a list of file paths
    val filePaths = listOf("/storage/emulated/0/Music/Alice in Chains",
        "/storage/emulated/0/Music/Def Leppard",
        "/storage/emulated/0/Music/Metallica",
        "/storage/emulated/0/Music/Scorpions"
    )

    // Function to get the number of songs in a folder and output as string for display
    fun getNumberOfSongs(): String {
        return folders.size.toString() + " songs"
    }
}