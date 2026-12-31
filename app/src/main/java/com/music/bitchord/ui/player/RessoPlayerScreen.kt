package com.music.bitchord.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.util.lerp
import kotlin.math.absoluteValue
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import coil3.compose.AsyncImage
import com.music.bitchord.data.lyrics.LyricLine
import com.music.bitchord.data.model.LikeStatus
import com.music.bitchord.data.model.Song
import com.music.bitchord.playback.PlaybackPosition
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Resso-style vertical swipeable feed player for BitChord.
 *
 * Renders the active queue as a full-screen [VerticalPager] with full-bleed
 * artwork, inline synced lyrics, a right-side action rail, and a bottom
 * scrubber bar wired to BitChord's existing playback controls.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RessoPlayerScreen(
    song: Song,
    isPlaying: Boolean,
    isLoading: Boolean,
    position: PlaybackPosition,
    durationMs: Long,
    queue: List<Song>,
    queueIndex: Int,
    repeatMode: Int,
    shuffleEnabled: Boolean,
    likeStatus: LikeStatus,
    lyrics: List<LyricLine>?,
    onPlayPause: () -> Unit,
    onJumpTo: (Int) -> Unit,
    onSeek: (Long) -> Unit,
    onSeekFraction: (Float) -> Unit,
    onToggleLike: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenArtist: (browseId: String?, name: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val feedSongs = remember(queue, song) {
        if (queue.isNotEmpty()) queue else listOf(song)
    }
    val safeIndex = queueIndex.coerceIn(0, (feedSongs.size - 1).coerceAtLeast(0))
    val currentSafeIndex by rememberUpdatedState(safeIndex)
    val pagerState = rememberPagerState(
        initialPage = safeIndex,
        pageCount = { feedSongs.size },
    )
    var showQueueSheet by remember { mutableStateOf(false) }

    // Keep pager aligned when the active track changes from playback or queue jumps.
    LaunchedEffect(safeIndex) {
        if (pagerState.currentPage != safeIndex) {
            pagerState.animateScrollToPage(safeIndex)
        }
    }

    // Trigger track switch when the user finishes swiping to another card.
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { settled ->
                if (settled != currentSafeIndex && settled in feedSongs.indices) {
                    onJumpTo(settled)
                }
            }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        VerticalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier.fillMaxSize(),
            key = { index -> "${feedSongs[index].videoId}_$index" },
        ) { page ->
            val pageSong = feedSongs[page]
            val isCurrent = page == safeIndex
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val pageOffset = pagerState.getOffsetDistanceInPages(page).absoluteValue.coerceIn(0f, 1f)
                        val scale = lerp(1f, 0.94f, pageOffset)
                        scaleX = scale
                        scaleY = scale
                        alpha = lerp(1f, 0.65f, pageOffset)
                    },
            ) {
                RessoFeedCard(
                    song = if (isCurrent) song else pageSong,
                    isCurrent = isCurrent,
                    isPlaying = isCurrent && isPlaying,
                    isLoading = isCurrent && isLoading,
                    position = position,
                    durationMs = if (isCurrent) durationMs else 0L,
                    repeatMode = repeatMode,
                    shuffleEnabled = shuffleEnabled,
                    likeStatus = if (isCurrent) likeStatus else LikeStatus.INDIFFERENT,
                    lyrics = if (isCurrent) lyrics else null,
                    onPlayPause = onPlayPause,
                    onSeek = onSeek,
                    onSeekFraction = onSeekFraction,
                    onToggleLike = onToggleLike,
                    onToggleShuffle = onToggleShuffle,
                    onCycleRepeat = onCycleRepeat,
                    onOpenQueue = { showQueueSheet = true },
                    onOpenMenu = onOpenMenu,
                    onOpenArtist = onOpenArtist,
                )
            }
        }

        // Top overlay bar: minimize button, source badge, and menu button.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Close player",
                    tint = Color.White,
                    modifier = Modifier.size(30.dp),
                )
            }

            Surface(
                color = Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(999.dp),
            ) {
                Text(
                    text = song.playbackSource?.takeIf { it.isNotBlank() } ?: "For You",
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }

            IconButton(onClick = onOpenMenu) {
                Icon(
                    imageVector = Icons.Rounded.MoreHoriz,
                    contentDescription = "More options",
                    tint = Color.White,
                )
            }
        }
    }

    if (showQueueSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showQueueSheet = false },
            sheetState = sheetState,
            containerColor = Color(0xFF141418),
            contentColor = Color.White,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "Up Next (${feedSongs.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp),
                ) {
                    itemsIndexed(feedSongs) { index, item ->
                        val active = index == safeIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (active) Color.White.copy(alpha = 0.12f) else Color.Transparent,
                                )
                                .clickable {
                                    showQueueSheet = false
                                    onJumpTo(index)
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AsyncImage(
                                model = item.thumbnailUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    color = if (active) Color(0xFF4ADE80) else Color.White,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = item.artist,
                                    color = Color.White.copy(alpha = 0.68f),
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RessoFeedCard(
    song: Song,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isLoading: Boolean,
    position: PlaybackPosition,
    durationMs: Long,
    repeatMode: Int,
    shuffleEnabled: Boolean,
    likeStatus: LikeStatus,
    lyrics: List<LyricLine>?,
    onPlayPause: () -> Unit,
    onSeek: (Long) -> Unit,
    onSeekFraction: (Float) -> Unit,
    onToggleLike: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenArtist: (browseId: String?, name: String) -> Unit,
) {
    val tapInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = tapInteraction,
                indication = null,
                onClick = onPlayPause,
            ),
    ) {
        // Full-bleed artwork background.
        AsyncImage(
            model = song.thumbnailUrl,
            contentDescription = song.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Resso-style dark gradient scrim for lyrics & bottom metadata legibility.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Black.copy(alpha = 0.45f),
                            0.35f to Color.Black.copy(alpha = 0.20f),
                            0.70f to Color.Black.copy(alpha = 0.55f),
                            1.0f to Color.Black.copy(alpha = 0.90f),
                        ),
                    ),
                ),
        )

        // Center pause/loading indicator.
        AnimatedVisibility(
            visible = isCurrent && (!isPlaying || isLoading),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.48f),
                shape = CircleShape,
                modifier = Modifier.size(72.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(32.dp),
                        )
                    } else {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(40.dp),
                        )
                    }
                }
            }
        }

        // Bottom overlay: inline lyrics, track info, right action rail, and scrubber.
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 12.dp, bottom = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
            ) {
                // Left column: inline lyrics + song title + artist.
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp),
                ) {
                    if (isCurrent && !lyrics.isNullOrEmpty()) {
                        RessoInlineLyrics(
                            lyrics = lyrics,
                            position = position,
                            onSeek = onSeek,
                            modifier = Modifier.padding(bottom = 18.dp),
                        )
                    }

                    Text(
                        text = song.title,
                        color = Color.White,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = song.artist,
                        color = Color.White.copy(alpha = 0.80f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable {
                            onOpenArtist(song.artistId, song.artist)
                        },
                    )
                }

                // Right vertical action rail (Like, Shuffle, Repeat, Queue, More).
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(bottom = 4.dp),
                ) {
                    RessoRailButton(
                        icon = if (likeStatus == LikeStatus.LIKE) {
                            Icons.Rounded.Favorite
                        } else {
                            Icons.Rounded.FavoriteBorder
                        },
                        tint = if (likeStatus == LikeStatus.LIKE) Color(0xFFFF4D6D) else Color.White,
                        label = "Like",
                        onClick = onToggleLike,
                    )
                    RessoRailButton(
                        icon = Icons.Rounded.Shuffle,
                        tint = if (shuffleEnabled) Color(0xFF4ADE80) else Color.White,
                        label = "Shuffle",
                        onClick = onToggleShuffle,
                    )
                    RessoRailButton(
                        icon = if (repeatMode == Player.REPEAT_MODE_ONE) {
                            Icons.Rounded.RepeatOne
                        } else {
                            Icons.Rounded.Repeat
                        },
                        tint = if (repeatMode != Player.REPEAT_MODE_OFF) Color(0xFF4ADE80) else Color.White,
                        label = "Repeat",
                        onClick = onCycleRepeat,
                    )
                    RessoRailButton(
                        icon = Icons.AutoMirrored.Rounded.QueueMusic,
                        tint = Color.White,
                        label = "Queue",
                        onClick = onOpenQueue,
                    )
                    RessoRailButton(
                        icon = Icons.Rounded.MoreHoriz,
                        tint = Color.White,
                        label = "More",
                        onClick = onOpenMenu,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            if (isCurrent) {
                RessoProgressBar(
                    position = position,
                    durationMs = durationMs,
                    onSeekFraction = onSeekFraction,
                )
            }
        }
    }
}

@Composable
private fun RessoRailButton(
    icon: ImageVector,
    tint: Color,
    label: String,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(28.dp),
        )
    }
}

@Composable
private fun RessoInlineLyrics(
    lyrics: List<LyricLine>,
    position: PlaybackPosition,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeIndex by remember(lyrics) {
        derivedStateOf {
            val pos = position.positionMs
            var idx = -1
            for (i in lyrics.indices) {
                if (lyrics[i].timeMs <= pos) idx = i else break
            }
            idx
        }
    }

    val visibleIndices = remember(activeIndex, lyrics.size) {
        val start = if (activeIndex < 0) 0 else activeIndex
        (start..(start + 2)).filter { it in lyrics.indices }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        for (idx in visibleIndices) {
            val line = lyrics[idx]
            if (line.text.isBlank()) continue
            val isActive = idx == activeIndex
            Text(
                text = line.text,
                color = if (isActive) Color.White else Color.White.copy(alpha = 0.55f),
                fontSize = if (isActive) 18.sp else 15.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clickable { onSeek(line.timeMs) },
            )
        }
    }
}

@Composable
private fun RessoProgressBar(
    position: PlaybackPosition,
    durationMs: Long,
    onSeekFraction: (Float) -> Unit,
) {
    var dragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

    val liveFraction by remember(durationMs) {
        derivedStateOf {
            if (durationMs > 0L) {
                (position.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
        }
    }
    val shownFraction = if (dragging) dragFraction else liveFraction
    val shownMs = if (durationMs > 0L) (shownFraction * durationMs).toLong() else 0L

    Column(modifier = Modifier.fillMaxWidth()) {
        Slider(
            value = shownFraction,
            onValueChange = {
                dragging = true
                dragFraction = it
            },
            onValueChangeFinished = {
                dragging = false
                onSeekFraction(dragFraction)
            },
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color.White,
                inactiveTrackColor = Color.White.copy(alpha = 0.28f),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = formatTimeMs(shownMs),
                color = Color.White.copy(alpha = 0.75f),
                style = MaterialTheme.typography.labelSmall,
            )
            Text(
                text = formatTimeMs(durationMs),
                color = Color.White.copy(alpha = 0.75f),
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

private fun formatTimeMs(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "%d:%02d".format(minutes, seconds)
}
