package com.simohypers.limusic.service.wear

import android.content.Context
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import com.simohypers.limusic.domain.mediaservice.handler.MediaPlayerHandler
import com.simohypers.limusic.logger.Logger
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.tasks.await

const val WEAR_NOW_PLAYING_PATH = "/now_playing"
const val WEAR_MEDIA_COMMAND_PATH = "/media_command"

data class WearSyncState(
    val title: String,
    val artist: String,
    val artworkUri: String,
    val isPlaying: Boolean,
)

/**
 * Pushes playback state updates to connected Wear OS devices via the Wearable DataClient.
 */
suspend fun followWearDataLayer(
    context: Context,
    handler: MediaPlayerHandler,
) = coroutineScope {
    val dataClient = Wearable.getDataClient(context)

    combine(
        handler.nowPlayingState,
        handler.controlState,
    ) { nowPlaying, control ->
        val title = nowPlaying.mediaItem.metadata.title?.takeIf { it.isNotBlank() }
            ?: nowPlaying.track?.title
            ?: "Not Playing"
        val artist = nowPlaying.mediaItem.metadata.artist
            ?: nowPlaying.track?.artists?.joinToString(", ") { it.name }
            ?: ""
        val artworkUri = nowPlaying.songEntity?.thumbnails
            ?: nowPlaying.mediaItem.metadata.artworkUri
            ?: nowPlaying.track?.thumbnails?.lastOrNull()?.url
            ?: ""
        val isPlaying = control.isPlaying
        WearSyncState(title, artist, artworkUri, isPlaying)
    }
        .distinctUntilChanged()
        .collect { state ->
            try {
                val putDataMapReq = PutDataMapRequest.create(WEAR_NOW_PLAYING_PATH).apply {
                    dataMap.putString("title", state.title)
                    dataMap.putString("artist", state.artist)
                    dataMap.putString("artworkUri", state.artworkUri)
                    dataMap.putBoolean("isPlaying", state.isPlaying)
                    dataMap.putLong("timestamp", System.currentTimeMillis())
                }
                val request = putDataMapReq.asPutDataRequest().setUrgent()
                dataClient.putDataItem(request).await()
                Logger.d("WearDataSync", "Pushed now_playing to Wear: '${state.title}' by '${state.artist}' (artworkUri=${state.artworkUri}, isPlaying=${state.isPlaying})")
            } catch (e: Exception) {
                Logger.w("WearDataSync", "Failed to push now_playing to Wear Data Layer: $e")
            }
        }
}
