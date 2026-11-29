package com.example.myapplication.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.myapplication.data.AudioDownloadManager
import com.example.myapplication.viewmodel.BookViewModel
import kotlinx.coroutines.delay
import java.io.File

// Convert Digits to Persian Numbers
fun toPersianDigits(input: String): String {
    val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    return input.map { ch ->
        if (ch in '0'..'9') persianDigits[ch - '0'] else ch
    }.joinToString("")
}

// Format Ms to MM:SS
fun formatMs(ms: Long): String {
    val totalSeconds = (ms / 1000).toInt()
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%d:%02d", minutes, seconds)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderPlayerScreen(
    bookId: String,
    chapterId: String,
    onBackClick: () -> Unit,
    onChapterSelect: (String, String) -> Unit = { _, _ -> },
    viewModel: BookViewModel = viewModel()
) {
    val book = viewModel.getBook(bookId) ?: viewModel.books.first()
    val chapterIndex = book.chapters.indexOfFirst { it.id == chapterId }.let { if (it >= 0) it else 0 }
    val chapter = book.chapters[chapterIndex]

    val context = LocalContext.current
    val downloadManager = remember { AudioDownloadManager(context) }

    // Dynamic lesson details from per-lesson JSON file
    val lessonDetails = remember(chapter.id) {
        downloadManager.getChapterDetails(chapter.id, chapter.assetAudioPath)
    }

    val displayTitlePersian = lessonDetails?.titlePersian ?: chapter.titlePersian
    val displayContent = lessonDetails?.content ?: chapter.content
    val displayContentPersian = lessonDetails?.contentPersian ?: chapter.contentPersian

    // Download & File State
    var downloadedFile by remember { mutableStateOf<File?>(downloadManager.getLocalAudioFile(chapter.id)) }
    val hasLocalFile = downloadedFile != null
    val hasAssetFile = chapter.assetAudioPath != null

    // Resolve Audio Uri
    val audioUri: Uri = remember(chapter.id, downloadedFile) {
        when {
            hasLocalFile -> Uri.fromFile(downloadedFile)
            hasAssetFile -> Uri.parse("asset:///${chapter.assetAudioPath}")
            else -> Uri.parse(chapter.audioUrl)
        }
    }

    // Audio Player State
    var isPlaying by remember { mutableStateOf(false) }
    var currentPositionMs by remember { mutableLongStateOf(0L) }
    var totalDurationMs by remember { mutableLongStateOf(1L) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var volumeLevel by remember { mutableFloatStateOf(1.0f) }
    var isRepeatEnabled by remember { mutableStateOf(false) }
    var isPersianTranslationVisible by remember { mutableStateOf(false) }
    var isSpeedMenuOpen by remember { mutableStateOf(false) }

    // ExoPlayer Initialization
    val exoPlayer = remember(audioUri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(audioUri))
            prepare()
            volume = volumeLevel
            repeatMode = if (isRepeatEnabled) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
            addListener(object : Player.Listener {
                override fun onIsPlayingChanged(playing: Boolean) {
                    isPlaying = playing
                }
                override fun onPlaybackStateChanged(state: Int) {
                    if (state == Player.STATE_ENDED) {
                        isPlaying = false
                        currentPositionMs = totalDurationMs
                    }
                }
                override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                    isPlaying = false
                    Toast.makeText(context, "در حال استفاده از صوت آفلاین...", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer.release()
        }
    }

    // Position Tracking Loop
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            currentPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            totalDurationMs = exoPlayer.duration.coerceAtLeast(1L)
            delay(150)
        }
    }

    // Sentences splitting
    val sentences = remember(displayContent) {
        displayContent.split(Regex("(?<=[.!?])\\s+")).filter { it.isNotBlank() }
    }

    val currentSentenceIndex = remember(currentPositionMs, totalDurationMs, sentences) {
        if (sentences.isEmpty() || totalDurationMs <= 0) 0
        else {
            val progress = currentPositionMs.toFloat() / totalDurationMs.toFloat()
            (progress * sentences.size).toInt().coerceIn(0, sentences.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(
                            text = toPersianDigits("${chapterIndex + 1} - $displayTitlePersian"),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { isSpeedMenuOpen = !isSpeedMenuOpen }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "منو",
                            tint = Color(0xFF475569)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "بستن",
                            tint = Color(0xFF475569)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        bottomBar = {
            // Clean Bottom Minimalist Player Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
            ) {
                // Divider Line
                HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)

                Spacer(modifier = Modifier.height(8.dp))

                // Time & Slider Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = toPersianDigits(formatMs(currentPositionMs)),
                        fontSize = 12.sp,
                        color = Color(0xFF475569),
                        fontWeight = FontWeight.Medium
                    )

                    Slider(
                        value = currentPositionMs.toFloat(),
                        onValueChange = { pos ->
                            exoPlayer.seekTo(pos.toLong())
                            currentPositionMs = pos.toLong()
                        },
                        valueRange = 0f..totalDurationMs.toFloat().coerceAtLeast(1f),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp),
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFF1E293B),
                            activeTrackColor = Color(0xFF334155),
                            inactiveTrackColor = Color(0xFFE2E8F0)
                        )
                    )

                    Text(
                        text = toPersianDigits(formatMs(totalDurationMs)),
                        fontSize = 12.sp,
                        color = Color(0xFF475569),
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Action Controls Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Translation / Lyrics Toggle
                    IconButton(onClick = { isPersianTranslationVisible = !isPersianTranslationVisible }) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = "ترجمه",
                            tint = if (isPersianTranslationVisible) Color(0xFF2563EB) else Color(0xFF64748B),
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    // Replay 10 Seconds
                    IconButton(onClick = {
                        val newPos = (currentPositionMs - 10000).coerceAtLeast(0L)
                        exoPlayer.seekTo(newPos)
                        currentPositionMs = newPos
                    }) {
                        Icon(
                            imageVector = Icons.Default.Replay10,
                            contentDescription = "-10s",
                            tint = Color(0xFF1E293B),
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    // Main Play / Pause Button
                    IconButton(
                        onClick = {
                            if (isPlaying) exoPlayer.pause() else exoPlayer.play()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "پخش",
                            tint = Color(0xFF0F172A),
                            modifier = Modifier.size(38.dp)
                        )
                    }

                    // Forward 10 Seconds
                    IconButton(onClick = {
                        val newPos = (currentPositionMs + 10000).coerceAtMost(totalDurationMs)
                        exoPlayer.seekTo(newPos)
                        currentPositionMs = newPos
                    }) {
                        Icon(
                            imageVector = Icons.Default.Forward10,
                            contentDescription = "+10s",
                            tint = Color(0xFF1E293B),
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    // Repeat Button
                    IconButton(onClick = {
                        isRepeatEnabled = !isRepeatEnabled
                        exoPlayer.repeatMode = if (isRepeatEnabled) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
                    }) {
                        Icon(
                            imageVector = Icons.Default.Repeat,
                            contentDescription = "تکرار",
                            tint = if (isRepeatEnabled) Color(0xFF2563EB) else Color(0xFF64748B),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        },
        containerColor = Color.White
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.White)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Speed Options Row (if menu open)
            AnimatedVisibility(visible = isSpeedMenuOpen) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF1F5F9),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("سرعت پخش:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF334155))
                        listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { speed ->
                            FilterChip(
                                selected = playbackSpeed == speed,
                                onClick = {
                                    playbackSpeed = speed
                                    exoPlayer.playbackParameters = PlaybackParameters(speed)
                                },
                                label = { Text("${speed}x", fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }

            // Optional Persian Translation Section
            AnimatedVisibility(visible = isPersianTranslationVisible && displayContentPersian.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFEFF6FF),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "ترجمه روان فارسی:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1D4ED8)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = displayContentPersian,
                            fontSize = 14.sp,
                            color = Color(0xFF1E293B),
                            lineHeight = 24.sp
                        )
                    }
                }
            }

            // Pure Minimal Reader Text Area (Clean Lines, Bold Active Sentence)
            sentences.forEachIndexed { index, sentence ->
                val isHighlighted = index == currentSentenceIndex
                Text(
                    text = sentence,
                    fontSize = 17.sp,
                    fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal,
                    color = if (isHighlighted) Color(0xFF0F172A) else Color(0xFF475569),
                    lineHeight = 28.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clickable {
                            if (sentences.isNotEmpty()) {
                                val targetPos = ((index.toFloat() / sentences.size) * totalDurationMs).toLong()
                                exoPlayer.seekTo(targetPos)
                                currentPositionMs = targetPos
                                if (!isPlaying) exoPlayer.play()
                            }
                        }
                )
            }

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}
