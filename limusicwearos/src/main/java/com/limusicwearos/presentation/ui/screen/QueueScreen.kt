package com.limusicwearos.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.compose.ui.tooling.preview.WearPreviewDevices
import com.simohypers.limusic.ui.icon.GraphicEq
import com.simohypers.limusic.ui.icon.LimusicIcons
import com.limusicwearos.presentation.theme.LimusicwearosTheme
import com.limusicwearos.presentation.viewmodel.MainPlayerViewModel
import com.limusicwearos.presentation.viewmodel.Song

@Composable
fun QueueScreen(
    vm: MainPlayerViewModel,
    modifier: Modifier = Modifier,
) {
    val queue by vm.queue.collectAsState()
    val currentSong by vm.currentSong.collectAsState()
    val currentIndex by vm.currentSongIndex.collectAsState()

    QueueScreenContent(
        queue = queue,
        currentSong = currentSong,
        currentIndex = currentIndex,
        onSelectItem = vm::selectQueueItem,
        modifier = modifier,
    )
}

@Composable
fun QueueScreenContent(
    queue: List<Song>,
    currentSong: Song,
    currentIndex: Int,
    onSelectItem: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    LimusicwearosTheme {
        AppScaffold {
            ScreenScaffold { contentPadding ->
                Column(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(contentPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Queue",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 6.dp),
                    )

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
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
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(containerColor)
                                    .clickable { onSelectItem(index) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = song.title,
                                        style = MaterialTheme.typography.bodyMedium,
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
                                    Spacer(Modifier.width(6.dp))
                                    Icon(
                                        imageVector = LimusicIcons.GraphicEq,
                                        contentDescription = "Currently Playing",
                                        tint = titleColor,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@WearPreviewDevices
@Composable
fun QueueScreenPreview() {
    QueueScreenContent(
        queue = listOf(
            Song("Hot TopiCC", "KKevin"),
            Song("Criminal", "Eminem"),
            Song("Let the word burn", "Chris Grey"),
        ),
        currentSong = Song("Criminal", "Eminem"),
        currentIndex = 1,
        onSelectItem = {},
    )
}
