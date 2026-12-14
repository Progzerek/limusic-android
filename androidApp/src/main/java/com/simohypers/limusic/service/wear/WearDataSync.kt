package com.simohypers.limusic.service.wear

import android.content.Context
import com.google.gson.Gson
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import com.simohypers.limusic.domain.mediaservice.handler.MediaPlayerHandler
import com.simohypers.limusic.logger.Logger
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

const val WEAR_NOW_PLAYING_PATH = "/now_playing"
const val WEAR_QUEUE_DATA_PATH = "/queue_data"
const val WEAR_MEDIA_COMMAND_PATH = "/media_command"

data class WearSyncState(
    val title: String,
    val artist: String,
    val artworkUri: String,
    val isPlaying: Boolean,
    val isLiked: Boolean,
)

data class WearQueueItem(
    val title: String,
    val artist: String,
    val artworkUri: String,
)

/**
 * Pushes playback state and queue updates to connected Wear OS devices via the Wearable DataClient.
 */
suspend fun followWearDataLayer(
    context: Context,
    handler: MediaPlayerHandler,
) = coroutineScope {
    val dataClient = Wearable.getDataClient(context)

    // 1. Sync Now Playing State
    launch {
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
            val isLiked = control.isLiked
            WearSyncState(title, artist, artworkUri, isPlaying, isLiked)
        }
            .distinctUntilChanged()
            .collect { state ->
                try {
                    val putDataMapReq = PutDataMapRequest.create(WEAR_NOW_PLAYING_PATH).apply {
                        dataMap.putString("title", state.title)
                        dataMap.putString("artist", state.artist)
                        dataMap.putString("artworkUri", state.artworkUri)
                        dataMap.putBoolean("isPlaying", state.isPlaying)
                        dataMap.putBoolean("isLiked", state.isLiked)
                        dataMap.putLong("timestamp", System.currentTimeMillis())
                    }
                    dataClient.putDataItem(putDataMapReq.asPutDataRequest().setUrgent()).await()
                } catch (e: Exception) {
                    Logger.w("WearDataSync", "Failed to push now_playing to Wear: $e")
                }
            }
    }

    // 2. Sync Queue Data
    launch {
        combine(
            handler.queueData,
            handler.currentSongIndex,
        ) { queueData, currentIndex ->
            val tracks = queueData?.data?.listTracks.orEmpty()
            val items = tracks.map { track ->
                WearQueueItem(
                    title = track.title,
                    artist = track.artists?.joinToString(", ") { it.name } ?: "",
                    artworkUri = track.thumbnails?.lastOrNull()?.url ?: "",
                )
            }
            Pair(items, currentIndex)
        }
            .distinctUntilChanged()
            .collect { (items, currentIndex) ->
                try {
                    val json = Gson().toJson(items)
                    val putDataMapReq = PutDataMapRequest.create(WEAR_QUEUE_DATA_PATH).apply {
                        dataMap.putString("queue_json", json)
                        dataMap.putInt("current_index", currentIndex)
                        dataMap.putLong("timestamp", System.currentTimeMillis())
                    }
                    dataClient.putDataItem(putDataMapReq.asPutDataRequest().setUrgent()).await()
                    Logger.d("WearDataSync", "Pushed queue of ${items.size} items to Wear (currentIndex=$currentIndex)")
                } catch (e: Exception) {
                    Logger.w("WearDataSync", "Failed to push queue to Wear: $e")
                }
            }
    }
}
