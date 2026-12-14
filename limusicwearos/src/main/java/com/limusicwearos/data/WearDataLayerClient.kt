package com.limusicwearos.data

import android.content.Context
import android.net.Uri
import android.util.Log
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.Wearable
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

data class WearPlaybackState(
    val title: String = "",
    val artist: String = "",
    val artworkUri: String = "",
    val isPlaying: Boolean = false,
    val isLiked: Boolean = false,
)

data class WearQueueItem(
    val title: String = "",
    val artist: String = "",
    val artworkUri: String = "",
)

data class WearQueueState(
    val queue: List<WearQueueItem> = emptyList(),
    val currentIndex: Int = 0,
)

/**
 * Client for communicating with connected devices (e.g., handheld phone)
 * using the Google Play Services Wearable Data Layer API.
 */
class WearDataLayerClient(context: Context) {
    private val appContext = context.applicationContext
    private val nodeClient by lazy { Wearable.getNodeClient(appContext) }
    private val messageClient by lazy { Wearable.getMessageClient(appContext) }
    private val dataClient by lazy { Wearable.getDataClient(appContext) }

    /**
     * Observes current playing track and playback state sent from the phone app via DataClient.
     */
    fun observePlaybackState(): Flow<WearPlaybackState> = callbackFlow {
        val listener = DataClient.OnDataChangedListener { dataEvents ->
            for (event in dataEvents) {
                if (event.type == DataEvent.TYPE_CHANGED && event.dataItem.uri.path == NOW_PLAYING_PATH) {
                    val dataMap = DataMapItem.fromDataItem(event.dataItem).dataMap
                    val title = dataMap.getString("title", "")
                    val artist = dataMap.getString("artist", "")
                    val artworkUri = dataMap.getString("artworkUri", "")
                    val isPlaying = dataMap.getBoolean("isPlaying", false)
                    val isLiked = dataMap.getBoolean("isLiked", false)
                    trySend(WearPlaybackState(title, artist, artworkUri, isPlaying, isLiked))
                }
            }
        }

        dataClient.addListener(listener)

        // Query initial value immediately upon subscription
        nodeClient.connectedNodes.addOnSuccessListener { nodes ->
            if (nodes.isNotEmpty()) {
                dataClient.getDataItems(Uri.parse("wear://*$NOW_PLAYING_PATH")).addOnSuccessListener { buffer ->
                    buffer.use { items ->
                        for (item in items) {
                            if (item.uri.path == NOW_PLAYING_PATH) {
                                val dataMap = DataMapItem.fromDataItem(item).dataMap
                                val title = dataMap.getString("title", "")
                                val artist = dataMap.getString("artist", "")
                                val artworkUri = dataMap.getString("artworkUri", "")
                                val isPlaying = dataMap.getBoolean("isPlaying", false)
                                val isLiked = dataMap.getBoolean("isLiked", false)
                                trySend(WearPlaybackState(title, artist, artworkUri, isPlaying, isLiked))
                            }
                        }
                    }
                }
            }
        }

        awaitClose {
            dataClient.removeListener(listener)
        }
    }

    /**
     * Observes the phone's actual queue data sent from the phone app via DataClient.
     */
    fun observeQueueState(): Flow<WearQueueState> = callbackFlow {
        val listener = DataClient.OnDataChangedListener { dataEvents ->
            for (event in dataEvents) {
                if (event.type == DataEvent.TYPE_CHANGED && event.dataItem.uri.path == QUEUE_DATA_PATH) {
                    val dataMap = DataMapItem.fromDataItem(event.dataItem).dataMap
                    val json = dataMap.getString("queue_json", "[]")
                    val currentIndex = dataMap.getInt("current_index", 0)
                    val type = object : TypeToken<List<WearQueueItem>>() {}.type
                    val items: List<WearQueueItem> = Gson().fromJson(json, type) ?: emptyList()
                    trySend(WearQueueState(items, currentIndex))
                }
            }
        }

        dataClient.addListener(listener)

        nodeClient.connectedNodes.addOnSuccessListener { nodes ->
            if (nodes.isNotEmpty()) {
                dataClient.getDataItems(Uri.parse("wear://*$QUEUE_DATA_PATH")).addOnSuccessListener { buffer ->
                    buffer.use { items ->
                        for (item in items) {
                            if (item.uri.path == QUEUE_DATA_PATH) {
                                val dataMap = DataMapItem.fromDataItem(item).dataMap
                                val json = dataMap.getString("queue_json", "[]")
                                val currentIndex = dataMap.getInt("current_index", 0)
                                val type = object : TypeToken<List<WearQueueItem>>() {}.type
                                val itemsList: List<WearQueueItem> = Gson().fromJson(json, type) ?: emptyList()
                                trySend(WearQueueState(itemsList, currentIndex))
                            }
                        }
                    }
                }
            }
        }

        awaitClose {
            dataClient.removeListener(listener)
        }
    }

    /**
     * Sends a media command ("play_pause", "next", "previous", "toggle_like", "play_queue_index:i") to all connected nodes.
     */
    private suspend fun sendMediaCommand(command: String): Result<Int> = runCatching {
        val nodes = nodeClient.connectedNodes.await()
        if (nodes.isEmpty()) {
            Log.w(TAG, "No connected nodes found to send command: $command")
            return Result.success(0)
        }

        var sentCount = 0
        val payload = command.toByteArray(Charsets.UTF_8)
        for (node in nodes) {
            messageClient.sendMessage(node.id, MEDIA_COMMAND_PATH, payload).await()
            Log.d(TAG, "Sent media command '$command' to node ${node.displayName}")
            sentCount++
        }
        sentCount
    }.onFailure { error ->
        Log.e(TAG, "Failed to send media command '$command'", error)
    }

    suspend fun sendPlayPause(): Result<Int> = sendMediaCommand("play_pause")
    suspend fun sendSkipNext(): Result<Int> = sendMediaCommand("next")
    suspend fun sendSkipPrevious(): Result<Int> = sendMediaCommand("previous")
    suspend fun sendToggleLike(): Result<Int> = sendMediaCommand("toggle_like")
    suspend fun playQueueIndex(index: Int): Result<Int> = sendMediaCommand("play_queue_index:$index")

    companion object {
        private const val TAG = "WearDataLayerClient"
        const val MEDIA_COMMAND_PATH = "/media_command"
        const val NOW_PLAYING_PATH = "/now_playing"
        const val QUEUE_DATA_PATH = "/queue_data"
    }
}
