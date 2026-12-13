package com.limusicwearos.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.compose.ui.tooling.preview.WearPreviewDevices
import androidx.wear.compose.ui.tooling.preview.WearPreviewFontScales
import com.simohypers.limusic.ui.icon.LimusicIcons
import com.simohypers.limusic.ui.icon.SkipNext
import com.simohypers.limusic.ui.icon.SkipPrevious
import com.simohypers.limusic.ui.icon.Smartphone
import com.limusicwearos.presentation.theme.LimusicwearosTheme
import com.limusicwearos.presentation.viewmodel.MainPlayerViewModel
import com.limusicwearos.presentation.viewmodel.Song

@Composable
fun MainPlayer(
    vm: MainPlayerViewModel,
    modifier: Modifier = Modifier,
) {
    val currentSong by vm.currentSong.collectAsState()
    val pingStatus by vm.pingStatus.collectAsState()

    MainPlayerContent(
        currentSong = currentSong,
        pingStatus = pingStatus,
        onSendPing = vm::sendPing,
        modifier = modifier,
    )
}

@Composable
fun MainPlayerContent(
    currentSong: Song,
    pingStatus: String?,
    onSendPing: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LimusicwearosTheme {
        AppScaffold {
            ScreenScaffold { contentPadding ->
                val coverSize =
                    if (LocalConfiguration.current.screenWidthDp >= 225) 100.dp else 76.dp

                Box(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(contentPadding),
                ) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(coverSize)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("")
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = currentSong.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 21.dp).basicMarquee(),
                        )
                        Text(
                            text = currentSong.artist,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 21.dp).basicMarquee(),
                        )

                        if (pingStatus != null) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = pingStatus,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                maxLines = 1,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onSendPing() }
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .align(Alignment.Center),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = LimusicIcons.SkipPrevious,
                            contentDescription = "Previous",
                        )
                        Icon(
                            imageVector = LimusicIcons.SkipNext,
                            contentDescription = "Next",
                        )
                    }

                    Icon(
                        imageVector = LimusicIcons.Smartphone,
                        contentDescription = "Ping Phone",
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .clip(CircleShape)
                            .clickable { onSendPing() }
                            .padding(4.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@WearPreviewDevices
@WearPreviewFontScales
@Composable
fun MainPlayerPreview() {
    MainPlayerContent(
        currentSong = Song("Hot TopiCC", "KKevin"),
        pingStatus = "Pinged 1 phone(s)",
        onSendPing = {},
    )
}
