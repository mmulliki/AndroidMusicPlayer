package com.example.musicplayerapp.database

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.example.musicplayerapp.MusicFile
import com.example.musicplayerapp.MusicFolder
import com.example.musicplayerapp.Songs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.collections.sorted

object MusicRepository {
    // Variable to hold musicFolders
    val _musicFolders = MutableLiveData<List<String>>()
//    val musicFolders: LiveData<List<MusicFolder>> = _musicFolders
    val _musicArtists = MutableLiveData<List<String>>()
    val _musicAlbums = MutableLiveData<List<String>>()

    // Internal cache for all music files
    private var allMusicFilesCache: List<MusicFile>? = null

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
            MediaStore.Audio.Media.ALBUM_ID
        )

        // Filter for actual music files (not ringtones, notifications etc.)
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        // You can add more selection criteria here, e.g., filter by minimum duration

        val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC" // Or by date added, etc.

        val query = applicationContext.contentResolver.query(
            collectionUri,
            projection,
            selection,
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

            Log.d("HomeTesting", "Cursor count: ${cursor.count}")

            while (cursor.moveToNext()) {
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
    suspend fun getMusicFolders(): List<String> {
        // ... (implementation uses getAllMusicFiles())
        val allFiles = getAllMusicFiles()
        val folderPaths = allFiles
            .mapNotNull { musicFile ->
                if (musicFile.contentUri.path!!.isNotEmpty()) {
                    File(musicFile.data.toString()).parentFile?.name
                } else {
                    null
                }
            }
//            .distinct()
            .sorted()
        Log.d("MusicRepository", "Derived ${folderPaths.size} folders.")
        return folderPaths
    }

    // Function to get folder filepath and folder name
    suspend fun getFolderFilePath(): List<String> {
        // ... (implementation uses getAllMusicFiles())
        val allFiles = getAllMusicFiles()
        val folderFile = allFiles
            .mapNotNull { musicFile ->
            if (musicFile.contentUri.path!!.isNotEmpty()) {
                File(musicFile.data.toString()).parentFile?.toString()
                } else {
                null
            }
        }
            .sorted()
        return folderFile
    }

    // Function to get all the folders
// Make sure you have the Folder data class defined
    data class Folder(val path: String, val name: String) // Assuming this structure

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
                Log.w("MusicRepository", "Parent folder path $folderPath does not exist or is not a directory. Skipping.")
                null // Skip if the derived folder path isn't valid for some reason
            }
        }.sortedBy { it.folderName } // Optionally sort by folder name

        Log.d("MusicRepository", "Derived ${musicFolders.size} folders with song counts.")
        musicFolders.forEach {
            Log.d("MusicRepository", "Folder: ${it.folderName}, Path: ${it.filePath}, Songs: ${it.folderSize}")
        }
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

    suspend fun getArtists(): List<String> {
        // ... (implementation uses getAllMusicFiles())
        val allFiles = getAllMusicFiles()
        val artistNames = allFiles
            .mapNotNull { it.artist }
            .filter { it.isNotBlank() && it != MediaStore.UNKNOWN_STRING }
            .distinct()
            .sorted()
        Log.d("MusicRepository", "Derived ${artistNames.size} artists.")
        return artistNames
    }

    suspend fun getAlbums(): List<String> {
        // ... (implementation uses getAllMusicFiles())
        val allFiles = getAllMusicFiles()
        val albumTitles = allFiles
            .mapNotNull { it.album }
            .filter { it.isNotBlank() && it != MediaStore.UNKNOWN_STRING }
            .distinct()
            .sorted()
        Log.d("MusicRepository", "Derived ${albumTitles.size} albums.")
        return albumTitles
    }

    // Create a list of artists
    val artists = listOf("Alice in Chains", "Def Leppard", "Metallica", "Scorpions")

    // Create a list of albums
    val albums = listOf("Dirt", "Hysteria", "Master of Puppets", "Sting in the Tail")

    // Create a list of folders
    val folders = listOf("Alice in Chains/All", "Def Leppard/All", "Metallica/All", "Scorpions/All")

    // Create a list of file paths
    val filePaths = listOf(
        "/storage/emulated/0/Music/Alice in Chains",
        "/storage/emulated/0/Music/Def Leppard",
        "/storage/emulated/0/Music/Metallica",
        "/storage/emulated/0/Music/Scorpions"
    )

    // Create list of song names
    val songNames = listOf("Song 1", "Song 2", "Song 3", "Song 4")

}