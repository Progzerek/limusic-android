package com.simohypers.limusic.service.wear

import android.util.Log
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import com.simohypers.limusic.domain.mediaservice.handler.MediaPlayerHandler
import com.simohypers.limusic.domain.mediaservice.handler.PlayerEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Service running on the handheld (phone) app to listen for messages sent from
 * the connected Wear OS watch app via the Wearable Data Layer API.
 */
class PhoneWearableListenerService : WearableListenerService(), KoinComponent {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val mediaPlayerHandler: MediaPlayerHandler by inject()

    override fun onMessageReceived(messageEvent: MessageEvent) {
        super.onMessageReceived(messageEvent)
        when (messageEvent.path) {
            PING_PATH -> {
                val payload = String(messageEvent.data, Charsets.UTF_8)
                Log.d(TAG, "[Wear OS Ping Received] Node ID: ${messageEvent.sourceNodeId} | Message: '$payload'")
            }
            WEAR_MEDIA_COMMAND_PATH -> {
                val command = String(messageEvent.data, Charsets.UTF_8)
                Log.d(TAG, "[Wear OS Media Command] Command: '$command' from node: ${messageEvent.sourceNodeId}")
                scope.launch {
                    when {
                        command == "play_pause" -> mediaPlayerHandler.onPlayerEvent(PlayerEvent.PlayPause)
                        command == "next" -> mediaPlayerHandler.onPlayerEvent(PlayerEvent.Next)
                        command == "previous" -> mediaPlayerHandler.onPlayerEvent(PlayerEvent.Previous)
                        command == "toggle_like" -> mediaPlayerHandler.onPlayerEvent(PlayerEvent.ToggleLike)
                        command.startsWith("play_queue_index:") -> {
                            val index = command.removePrefix("play_queue_index:").toIntOrNull()
                            if (index != null) {
                                mediaPlayerHandler.playMediaItemInMediaSource(index)
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "PhoneWearableListener"
        const val PING_PATH = "/ping"
    }
}
