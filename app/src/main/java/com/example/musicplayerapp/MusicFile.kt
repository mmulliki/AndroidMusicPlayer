package com.example.musicplayerapp

import android.net.Uri

data class MusicFile(
    val id: Long,
    val title: String?,
    val artist: String?,
    val album: String?,
    val duration: Long, // Duration in milliseconds
    val data: String?,   // File path
    val albumId: Long?, // To fetch album art
    val contentUri: Uri // Uri to access the file
)
