package com.limusicwearos.data

import android.content.Context
import android.util.Log
import com.google.android.gms.wearable.Wearable

public class WearDataLayerClient(context: Context){
    private val appContext = context.applicationContext

    fun getNodeClients(){
        Wearable.getNodeClient(appContext)
            .connectedNodes
            .addOnSuccessListener { nodes ->
                Log.d("Wearos test", "nodes: $nodes")
            }
            .addOnFailureListener { error ->
                Log.d("Wearos error", "$error")
            }
    }
}