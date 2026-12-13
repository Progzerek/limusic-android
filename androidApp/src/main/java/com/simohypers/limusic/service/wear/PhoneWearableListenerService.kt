package com.simohypers.limusic.service.wear

import android.util.Log
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService

/**
 * Service running on the handheld (phone) app to listen for messages sent from
 * the connected Wear OS watch app via the Wearable Data Layer API.
 */
class PhoneWearableListenerService : WearableListenerService() {

    override fun onMessageReceived(messageEvent: MessageEvent) {
        super.onMessageReceived(messageEvent)
        if (messageEvent.path == PING_PATH) {
            val payload = String(messageEvent.data, Charsets.UTF_8)
            Log.d(TAG, "[Wear OS Ping Received] Node ID: ${messageEvent.sourceNodeId} | Message: '$payload'")
        }
    }

    companion object {
        private const val TAG = "PhoneWearableListener"
        const val PING_PATH = "/ping"
    }
}
