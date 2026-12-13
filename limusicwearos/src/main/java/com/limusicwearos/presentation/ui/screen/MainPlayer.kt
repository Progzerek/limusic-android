package com.limusicwearos.presentation.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.IconButton
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.compose.ui.tooling.preview.WearPreviewDevices
import androidx.wear.compose.ui.tooling.preview.WearPreviewFontScales
import coil3.compose.AsyncImage
import com.simohypers.limusic.ui.icon.Close
import com.simohypers.limusic.ui.icon.GraphicEq
import com.simohypers.limusic.ui.icon.LimusicIcons
import com.simohypers.limusic.ui.icon.Pause
import com.simohypers.limusic.ui.icon.PlayArrow
import com.simohypers.limusic.ui.icon.QueueMusic
import com.simohypers.limusic.ui.icon.SkipNext
import com.simohypers.limusic.ui.icon.SkipPrevious
import com.limusicwearos.presentation.theme.LimusicwearosTheme
import com.limusicwearos.presentation.viewmodel.MainPlayerViewModel
import com.limusicwearos.presentation.viewmodel.Song

@Composable
fun MainPlayer(
    vm: MainPlayerViewModel,
    modifier: Modifier = Modifier,
) {
    val currentSong by vm.currentSong.collectAsState()
    val isPlaying by vm.isPlaying.collectAsState()
    val queue = vm.testQueue
    val currentIndex by vm.currentSongIndex.collectAsState()

    var showQueue by remember { mutableStateOf(false) }

    LimusicwearosTheme {
        AppScaffold {
            ScreenScaffold { contentPadding ->
                Box(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(contentPadding),
                ) {
                    // Main Player Screen Content
                    MainPlayerContent(
                        currentSong = currentSong,
                        isPlaying = isPlaying,
                        onPlayPause = vm::onPlayPause,
                        onSkipNext = vm::onSkipNext,
                        onSkipPrevious = vm::onSkipPrevious,
                        onOpenQueue = { showQueue = true },
                    )

                    // Animated Queue Overlay sliding downwards
                    AnimatedVisibility(
                        visible = showQueue,
                        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                    ) {
                        QueueScreenContent(
                            queue = queue,
                            currentSong = currentSong,
                            currentIndex = currentIndex,
                            onSelectItem = { index ->
                                vm.selectQueueItem(index)
                                showQueue = false
                            },
                            onClose = { showQueue = false },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MainPlayerContent(
    currentSong: Song,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val coverSize = if (LocalConfiguration.current.screenWidthDp >= 225) 100.dp else 76.dp

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(coverSize)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable { onPlayPause() },
                contentAlignment = Alignment.Center,
            ) {
                if (currentSong.artworkUri.isNotEmpty()) {
                    AsyncImage(
                        model = currentSong.artworkUri,
                        contentDescription = "Album Cover",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isPlaying) LimusicIcons.Pause else LimusicIcons.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            modifier = Modifier.size(36.dp),
                            tint = Color.White,
                        )
                    }
                } else {
                    Icon(
                        imageVector = if (isPlaying) LimusicIcons.Pause else LimusicIcons.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        modifier = Modifier.size(36.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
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
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onSkipPrevious() }
                    .padding(8.dp),
            )
            Icon(
                imageVector = LimusicIcons.SkipNext,
                contentDescription = "Next",
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onSkipNext() }
                    .padding(8.dp),
            )
        }

        // Queue button at top center with QueueMusic icon from Android app
        Icon(
            imageVector = LimusicIcons.QueueMusic,
            contentDescription = "Open Queue",
            modifier = Modifier
                .align(Alignment.TopCenter)
                .clip(CircleShape)
                .clickable { onOpenQueue() }
                .padding(6.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
fun QueueScreenContent(
    queue: List<Song>,
    currentSong: Song,
    currentIndex: Int,
    onSelectItem: (Int) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Queue",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(28.dp),
                ) {
                    Icon(
                        imageVector = LimusicIcons.Close,
                        contentDescription = "Close Queue",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                itemsIndexed(queue) { index, song ->
                    val isCurrent = index == currentIndex || song.title.equals(currentSong.title, ignoreCase = true)

                    val containerColor = if (isCurrent) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    }

                    val titleColor = if (isCurrent) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }

                    val artistColor = if (isCurrent) {
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(containerColor)
                            .clickable { onSelectItem(index) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = song.title,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                color = titleColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = song.artist,
                                style = MaterialTheme.typography.labelSmall,
                                color = artistColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        if (isCurrent) {
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = LimusicIcons.GraphicEq,
                                contentDescription = "Currently Playing",
                                tint = titleColor,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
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
        isPlaying = true,
        onPlayPause = {},
        onSkipNext = {},
        onSkipPrevious = {},
        onOpenQueue = {},
    )
}
