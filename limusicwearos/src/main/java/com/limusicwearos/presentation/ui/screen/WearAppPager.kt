package com.limusicwearos.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.limusicwearos.presentation.viewmodel.MainPlayerViewModel

@Composable
fun WearAppPager(
    vm: MainPlayerViewModel,
    modifier: Modifier = Modifier,
) {
    MainPlayer(vm = vm, modifier = modifier)
}
