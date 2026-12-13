package com.limusicwearos.presentation.screen

import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.limusicwearos.presentation.viewmodel.MainPlayerViewModel

@Composable
fun WearAppPager(
    vm: MainPlayerViewModel,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState(pageCount = { 2 })

    VerticalPager(
        state = pagerState,
        modifier = modifier,
    ) { page ->
        when (page) {
            0 -> MainPlayer(vm = vm)
            1 -> QueueScreen(vm = vm)
        }
    }
}
