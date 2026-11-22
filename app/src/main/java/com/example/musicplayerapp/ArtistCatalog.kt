package com.example.musicplayerapp

data class ArtistCatalog(
    val artistName: String,
    val songTitle: String,
    val albumName: String,
    val albumId: Long,
    val contentUri: String,
    val filePath: String
)
