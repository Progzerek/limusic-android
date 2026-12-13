package com.limusicwearos.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.limusicwearos.data.WearDataLayerClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class Song(val title: String, val artist: String)

class MainPlayerViewModel(application: Application) : AndroidViewModel(application) {
    private val dataLayerClient = WearDataLayerClient(application)

    private val testData = listOf(
        Song("Hot TopiCC", "KKevin"),
        Song("Criminal", "Eminem"),
        Song("Let the word burn", "Chris Grey")
    )
    private val _currentSong = MutableStateFlow(testData[0])
    val currentSong: StateFlow<Song> = _currentSong.asStateFlow()

    private val _pingStatus = MutableStateFlow<String?>(null)
    val pingStatus: StateFlow<String?> = _pingStatus.asStateFlow()

    init {
        sendPing()
    }

    fun sendPing() {
        viewModelScope.launch {
            _pingStatus.value = "Sending ping..."
            val result = dataLayerClient.sendPing()
            result.fold(
                onSuccess = { count ->
                    _pingStatus.value = if (count > 0) "Pinged $count phone(s)" else "No phone connected"
                },
                onFailure = { error ->
                    _pingStatus.value = "Ping error: ${error.localizedMessage}"
                }
            )
        }
    }
}
