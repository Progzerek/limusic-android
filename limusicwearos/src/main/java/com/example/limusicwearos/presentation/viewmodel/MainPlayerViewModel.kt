package com.example.limusic_wearos.presentation.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class Song(val title: String, val artist: String)

class MainPlayerViewModel : ViewModel() {
    private val testData = listOf(
        Song("Hot TopiCC", "KKevin"),
        Song("Criminal", "Eminem"),
        Song("Let the word burn", "Chris Grey")
    )
    private val _currentSong = MutableStateFlow(testData[0])
    val currentSong: StateFlow<Song> = _currentSong.asStateFlow()
}