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

    private val _queue = MutableStateFlow<List<Song>>(emptyList())
    val queue: StateFlow<List<Song>> = _queue.asStateFlow()

    private val _currentSongIndex = MutableStateFlow(0)
    val currentSongIndex: StateFlow<Int> = _currentSongIndex.asStateFlow()

    private val _currentSong = MutableStateFlow(Song("No Song Playing", "Connect to Phone"))
    val currentSong: StateFlow<Song> = _currentSong.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _isLiked = MutableStateFlow(false)
    val isLiked: StateFlow<Boolean> = _isLiked.asStateFlow()

    init {
        viewModelScope.launch {
            dataLayerClient.observePlaybackState().collect { state ->
                if (state.title.isNotEmpty()) {
                    _currentSong.value = Song(state.title, state.artist, state.artworkUri)
                    _isPlaying.value = state.isPlaying
                    _isLiked.value = state.isLiked
                }
            }
        }

        viewModelScope.launch {
            dataLayerClient.observeQueueState().collect { queueState ->
                val songs = queueState.queue.map { Song(it.title, it.artist, it.artworkUri) }
                _queue.value = songs
                _currentSongIndex.value = queueState.currentIndex
                if (songs.isNotEmpty() && queueState.currentIndex in songs.indices) {
                    _currentSong.value = songs[queueState.currentIndex]
                }
            }
        }
    }

    fun selectQueueItem(index: Int) {
        viewModelScope.launch {
            if (index in _queue.value.indices) {
                _currentSongIndex.value = index
                _currentSong.value = _queue.value[index]
                dataLayerClient.playQueueIndex(index)
            }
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

    fun onToggleLike() {
        viewModelScope.launch {
            dataLayerClient.sendToggleLike()
        }
    }
}
