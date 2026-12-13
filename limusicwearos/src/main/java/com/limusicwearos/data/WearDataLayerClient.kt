package com.limusicwearos.data

import android.content.Context
import android.util.Log
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.tasks.await

/**
 * Client for communicating with connected devices (e.g., handheld phone)
 * using the Google Play Services Wearable Data Layer API.
 */
class WearDataLayerClient(context: Context) {
    private val appContext = context.applicationContext
    private val nodeClient by lazy { Wearable.getNodeClient(appContext) }
    private val messageClient by lazy { Wearable.getMessageClient(appContext) }

    /**
     * Sends a ping message to all connected Wear OS nodes (handheld phone).
     * Returns a [Result] containing the number of nodes the message was delivered to.
     */
    suspend fun sendPing(): Result<Int> = runCatching {
        val nodes = nodeClient.connectedNodes.await()
        if (nodes.isEmpty()) {
            Log.w(TAG, "No connected nodes found to send ping.")
            return Result.success(0)
        }

        var sentCount = 0
        val payload = "Ping from Watch at ${System.currentTimeMillis()}".toByteArray(Charsets.UTF_8)
        for (node in nodes) {
            messageClient.sendMessage(node.id, PING_PATH, payload).await()
            Log.d(TAG, "Successfully sent ping to node: ${node.displayName} (${node.id})")
            sentCount++
        }
        sentCount
    }.onFailure { error ->
        Log.e(TAG, "Error sending ping to phone", error)
    }

    companion object {
        private const val TAG = "WearDataLayerClient"
        const val PING_PATH = "/ping"
    }
}
