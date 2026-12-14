package com.limusicwearos.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.itemsIndexed
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.IconButton
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import androidx.wear.compose.ui.tooling.preview.WearPreviewDevices
import com.simohypers.limusic.ui.icon.Close
import com.simohypers.limusic.ui.icon.GraphicEq
import com.simohypers.limusic.ui.icon.LimusicIcons
import com.limusicwearos.presentation.theme.LimusicwearosTheme
import com.limusicwearos.presentation.viewmodel.MainPlayerViewModel
import com.limusicwearos.presentation.viewmodel.Song

@Composable
fun QueueScreen(
    vm: MainPlayerViewModel,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val queue by vm.queue.collectAsState()
    val currentSong by vm.currentSong.collectAsState()
    val currentIndex by vm.currentSongIndex.collectAsState()

    QueueScreenContent(
        queue = queue,
        currentSong = currentSong,
        currentIndex = currentIndex,
        onSelectItem = { index: Int ->
            vm.selectQueueItem(index)
            onClose()
        },
        onClose = onClose,
        modifier = modifier,
    )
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
    val columnState = rememberTransformingLazyColumnState()
    val transformationSpec = rememberTransformationSpec()

    LimusicwearosTheme {
        AppScaffold {
            ScreenScaffold(scrollState = columnState) { contentPadding ->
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

                        TransformingLazyColumn(
                            state = columnState,
                            contentPadding = contentPadding,
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            itemsIndexed(queue) { index, song ->
                                val isCurrent = index == currentIndex || song.title.equals(currentSong.title, ignoreCase = true)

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

                                Card(
                                    onClick = { onSelectItem(index) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .transformedHeight(this, transformationSpec),
                                    transformation = SurfaceTransformation(transformationSpec),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isCurrent) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainer
                                        }
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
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
        onClose = {},
    )
}
