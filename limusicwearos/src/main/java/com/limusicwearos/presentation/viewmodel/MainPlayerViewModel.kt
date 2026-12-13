package com.limusicwearos.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.limusicwearos.data.WearDataLayerClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class Song(
    val title: String,
    val artist: String,
    val artworkUri: String = "",
)

class MainPlayerViewModel(application: Application) : AndroidViewModel(application) {
    private val dataLayerClient = WearDataLayerClient(application)

    val testQueue = listOf(
        Song("Hot TopiCC", "KKevin"),
        Song("Criminal", "Eminem"),
        Song("Let the word burn", "Chris Grey"),
        Song("Starboy", "The Weeknd"),
        Song("Blinding Lights", "The Weeknd"),
        Song("Levitating", "Dua Lipa"),
        Song("Shape of You", "Ed Sheeran")
    )

    private val _currentSongIndex = MutableStateFlow(1)
    val currentSongIndex: StateFlow<Int> = _currentSongIndex.asStateFlow()

    private val _currentSong = MutableStateFlow(testQueue[1])
    val currentSong: StateFlow<Song> = _currentSong.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    init {
        viewModelScope.launch {
            dataLayerClient.observePlaybackState().collect { state ->
                if (state.title.isNotEmpty()) {
                    _currentSong.value = Song(state.title, state.artist, state.artworkUri)
                    _isPlaying.value = state.isPlaying
                }
            }
        }
    }

    fun selectQueueItem(index: Int) {
        if (index in testQueue.indices) {
            _currentSongIndex.value = index
            _currentSong.value = testQueue[index]
        }
    }

    fun onPlayPause() {
        viewModelScope.launch {
            dataLayerClient.sendPlayPause()
        }
    }

    fun onSkipNext() {
        viewModelScope.launch {
            dataLayerClient.sendSkipNext()
        }
    }

    fun onSkipPrevious() {
        viewModelScope.launch {
            dataLayerClient.sendSkipPrevious()
        }
    }
}
