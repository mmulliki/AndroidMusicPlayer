package com.example.musicplayerapp

data class Album(
    val albumId: Long,
    val albumName: String,
    val artistName: String,
    val numberOfSongs: Int,
    val filePath: String
)
