package com.example.musicplayerapp

import android.app.Application
import com.example.musicplayerapp.database.MusicRepository

class MusicPlayerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        MusicRepository.initialize(this)
    }
}