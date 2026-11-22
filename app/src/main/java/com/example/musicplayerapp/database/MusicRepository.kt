package com.example.musicplayerapp.database

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import com.example.musicplayerapp.Album
import com.example.musicplayerapp.Artist
import com.example.musicplayerapp.ArtistCatalog
import com.example.musicplayerapp.MusicFile
import com.example.musicplayerapp.MusicFolder
import com.example.musicplayerapp.Songs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object MusicRepository {

    // Internal cache for all music files
    private var allMusicFilesCache: List<MusicFile>? = null

    // Cache for current play list
    var currentPlayList: List<Songs>? = null

    private lateinit var applicationContext: Context

    // Function to initialize the repository
    fun initialize(context: Context) {
        applicationContext = context.applicationContext
    }


    suspend fun loadAllMusicFiles(forceRefresh: Boolean = false) {
        if (forceRefresh) {
            allMusicFilesCache = null
        }
        getAllMusicFiles()
    }

    private suspend fun getAllMusicFiles(): List<MusicFile> {
        if (!::applicationContext.isInitialized) {
            throw IllegalStateException("MusicRepository must be initialized with context before use.")
        }
        if (allMusicFilesCache == null) {
            Log.d("MusicRepository", "Cache empty, querying MediaStore for all files...")
            allMusicFilesCache = queryMusicFiles()
        } else {
            Log.d("MusicRepository", "Returning all files from cache.")
        }
        return allMusicFilesCache ?: emptyList()
    }

    // Inside YourMusicListFragment or a ViewModel/Repository
    suspend fun queryMusicFiles(): List<MusicFile> = withContext(Dispatchers.IO) {
        val musicList = mutableListOf<MusicFile>()
        val collectionUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA, // File path
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.IS_MUSIC
        )

        val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"

        val query = applicationContext.contentResolver.query(
            collectionUri,
            projection,
            null,
            null,
            sortOrder
        )

        query?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val isMusicColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.IS_MUSIC)

            Log.d("HomeTesting", "Cursor count: ${cursor.count}")

            while (cursor.moveToNext()) {
                if (!cursor.isNull(isMusicColumn) && cursor.getInt(isMusicColumn) == 0) {
                    continue
                }

                val id = cursor.getLong(idColumn)
                val title = cursor.getString(titleColumn)
                val artist = cursor.getString(artistColumn)
                val album = cursor.getString(albumColumn)
                val duration = cursor.getLong(durationColumn)
                val data = cursor.getString(dataColumn)
                val albumId = cursor.getLong(albumIdColumn)
                val contentUri: Uri = ContentUris.withAppendedId(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    id
                )

                Log.d(
                    "HomeTesting",
                    "Found: Title: $title, Artist: $artist, Path: $data, Uri: $contentUri"
                )

                musicList.add(
                    MusicFile(
                        id = id,
                        title = title,
                        artist = artist,
                        album = album,
                        duration = duration,
                        data = data,
                        albumId = albumId,
                        contentUri = contentUri
                    )
                )
            }
        }
        return@withContext musicList
    }

// *************************************************************************************************
// *                                       Folders                                                 *
// *************************************************************************************************

    // Function to get music folders
    // ... inside MusicRepository object ...

    suspend fun getAllFolders(): List<MusicFolder> {
        val allMusicFiles = getAllMusicFiles() // Get all files (hopefully cached)

        // Group music files by their parent folder path
        val filesByFolderPath: Map<String, List<MusicFile>> = allMusicFiles
            .filter { musicFile ->
                // Ensure the data path is not null or blank before trying to get its parent
                !musicFile.data.isNullOrBlank() && File(musicFile.data).parentFile != null
            }
            .groupBy { musicFile ->
                File(musicFile.data!!).parent!! // Group by the parent folder path (String)
            }

        // Transform the grouped map into a list of MusicFolder objects
        val musicFolders = filesByFolderPath.mapNotNull { (folderPath, filesInFolder) ->
            // folderPath is the key (String), filesInFolder is the value (List<MusicFile>)
            val parentFolderFile = File(folderPath)
            if (parentFolderFile.exists() && parentFolderFile.isDirectory) {
                MusicFolder(
                    folderName = parentFolderFile.name,
                    filePath = parentFolderFile.path,
                    folderSize = filesInFolder.size.toString() // The size of the list is the number of songs
                )
            } else {
                null // Skip if the derived folder path isn't valid for some reason
            }
        }.sortedBy { it.folderName } // Optionally sort by folder name

        return musicFolders
    }

    // Functions to get songs in folder
    suspend fun getSongsInFolder(folderPath: String): List<Songs> {
        val allMusicFiles = getAllMusicFiles() // Make sure the cache is loaded

        // Filter the cached music files by the folder path
        // Then map them to the Songs data class
        val songsInFolder = allMusicFiles
            .filter { musicFile ->
                // Ensure musicFile.data is not null and represents a valid path
                // Check if the parent directory of the music file matches the given folderPath
                val parentDir = File(musicFile.data!!).parent
                parentDir != null && parentDir == folderPath
            }
            .map { musicFile ->
                Songs(
                    title = musicFile.title!!,
                    artist = musicFile.artist!!,
                    contentUri = musicFile.contentUri.toString()
                )
            }

        Log.d("MusicRepository", "$songsInFolder")
        return songsInFolder
    }

    // Return tracks by MediaStore album ID so albums spanning folders stay together.
    suspend fun getSongsInAlbum(albumId: Long): List<Songs> {
        return getAllMusicFiles()
            .filter { it.albumId == albumId }
            .map { musicFile ->
                Songs(
                    title = musicFile.title.orEmpty(),
                    artist = musicFile.artist.orEmpty(),
                    contentUri = musicFile.contentUri.toString()
                )
            }
    }

    suspend fun getAlbumName(albumId: Long): String {
        return getAllMusicFiles()
            .firstOrNull { it.albumId == albumId }
            ?.album
            .orEmpty()
    }

// *************************************************************************************************
// *                                        Albums                                                 *
// *************************************************************************************************

    suspend fun getArtistCatalog(selectedArtist: String): List<ArtistCatalog> {
        val allMusicFiles = getAllMusicFiles() // Ensure cache is loaded

        if (allMusicFiles.isEmpty()) {
            return emptyList()
        }

        // 1. Filter the files to get only those by the selectedArtist
        val songsBySelectedArtist = allMusicFiles.filter { musicFile ->
            // Case-insensitive comparison is often a good idea for artist names
            musicFile.artist.equals(selectedArtist, ignoreCase = true)
        }

        if (songsBySelectedArtist.isEmpty()) {
            return emptyList()
        }

        // 2. Map the filtered list of MusicFile objects to ArtistCatalog objects
        val artistCatalogList = songsBySelectedArtist.map { musicFile ->
            ArtistCatalog(
                artistName = musicFile.artist!!, // Or selectedArtist, but musicFile.artist is more direct from the source
                songTitle = musicFile.title!!,
                albumName = musicFile.album!!,
                albumId = musicFile.albumId ?: 0L,
                contentUri = musicFile.contentUri.toString(), // Convert Uri to String
                filePath = File(musicFile.data!!).parent!! // File path as String
            )
        }

        return artistCatalogList
    }

    suspend fun getAllArtists(): List<Artist> {
        val allMusicFiles = getAllMusicFiles() // Ensure cache is loaded

        if (allMusicFiles.isEmpty()) {
            Log.d("MusicRepository", "No music files in cache to derive artists from.")
            return emptyList()
        }

        // Group music files by artist name.
        // Filter out files with null or blank artist names first.
        val songsByArtist: Map<String, List<MusicFile>> = allMusicFiles
//            .filter { !it.artist.isNullOrBlank() && it.artist != MediaStore.UNKNOWN_STRING }
            .groupBy { it.artist!! } // Group by non-null artist name

        // Now, transform this map into a List<Artist>
        val artistsList = songsByArtist.map { (artistName, songsList) ->
            // For each artist, count their songs
            val numberOfSongs = songsList.size

            // For each artist, count their distinct albums
            // We use a Set of albumIds to ensure distinctness
            val numberOfAlbums = songsList
                .map { it.albumId } // Get all album IDs for this artist's songs
                .distinct()         // Keep only unique album IDs
                .count()            // Count how many unique album IDs there are

            Artist(
                artistName = artistName,
                numberOfAlbums = numberOfAlbums,
                numberOfSongs = numberOfSongs
            )
        }.sortedBy { it.artistName.lowercase() } // Optionally sort by artist name

        return artistsList
    }

    suspend fun getAllAlbums(): List<Album> {
        val cachedFiles = getAllMusicFiles()

        if (cachedFiles.isEmpty()) {
            Log.d("MusicRepository", "No cached music files to derive albums from.")
            return emptyList()
        }

        val albumsMap = cachedFiles
            .filter { it.albumId != 0L && !it.album.isNullOrBlank() && it.album != MediaStore.UNKNOWN_STRING && !it.data.isNullOrBlank() }
            .groupBy { it.albumId }

        val albumList = albumsMap.mapNotNull { (albumId, songsInAlbum) ->
            val firstSong = songsInAlbum.firstOrNull()
            if (firstSong?.data == null) { // Ensure firstSong and its data path exist
                Log.w("MusicRepository", "Album ID $albumId has songs with no data path, skipping.")
                return@mapNotNull null
            }

            val albumName = firstSong.album
            val artistName = firstSong.artist

            // Derive the album folder path from the first song's file path
            val albumDirectoryPath: String? = try {
                File(firstSong.data).parent // Get the parent directory path
            } catch (e: Exception) {
                Log.e("MusicRepository", "Error getting parent path for ${firstSong.data}", e)
                null // Could not determine parent path
            }

            if (albumDirectoryPath == null) {
                Log.w(
                    "MusicRepository",
                    "Could not determine directory for Album ID $albumId, album name: $albumName. Skipping."
                )
                return@mapNotNull null
            }

            Album(
                albumId = albumId!!,
                albumName = albumName!!,
                artistName = artistName!!,
                numberOfSongs = songsInAlbum.size,
                filePath = albumDirectoryPath // Store the derived folder path
            )
        }.sortedBy { it.albumName.lowercase() }

        Log.d("MusicRepository", "Albums: $albumList")
        return albumList
    }
}