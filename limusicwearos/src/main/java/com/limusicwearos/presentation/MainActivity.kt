package com.limusicwearos.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.limusicwearos.presentation.screen.MainPlayer
import com.limusicwearos.presentation.viewmodel.MainPlayerViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MainPlayerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MainPlayer(vm = viewModel)
        }
    }
}
