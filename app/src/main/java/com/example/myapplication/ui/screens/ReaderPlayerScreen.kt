package com.example.myapplication.ui.screens

import android.net.Uri
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeMute
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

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

    val previousChapter = if (chapterIndex > 0) book.chapters[chapterIndex - 1] else null
    val nextChapter = if (chapterIndex < book.chapters.size - 1) book.chapters[chapterIndex + 1] else null

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val downloadManager = remember { AudioDownloadManager(context) }

    // Dynamic lesson details from per-lesson JSON file
    val lessonDetails = remember(chapter.id) {
        downloadManager.getChapterDetails(chapter.id, chapter.assetAudioPath)
    }

    val displayTitle = lessonDetails?.title ?: chapter.title
    val displayTitlePersian = lessonDetails?.titlePersian ?: chapter.titlePersian
    val displayContent = lessonDetails?.content ?: chapter.content
    val displayContentPersian = lessonDetails?.contentPersian ?: chapter.contentPersian

    // Download & File State
    var downloadedFile by remember { mutableStateOf<File?>(downloadManager.getLocalAudioFile(chapter.id)) }
    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }

    val hasLocalFile = downloadedFile != null
    val hasAssetFile = chapter.assetAudioPath != null
    val isOfflineAvailable = hasLocalFile || hasAssetFile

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
    var volumeLevel by remember { mutableFloatStateOf(1.0f) } // 0.0f to 2.0f (Volume Boost)
    var isVolumeSliderVisible by remember { mutableStateOf(false) }
    var isPersianTranslationVisible by remember { mutableStateOf(true) }

    // Sentences splitting for interactive synchronization
    val sentences = remember(displayContent) {
        displayContent.split(Regex("(?<=[.?!])\\s+")).filter { it.isNotBlank() }
    }

    // Active sentence index based on progress
    val progressFraction = if (totalDurationMs > 0) {
        (currentPositionMs.toFloat() / totalDurationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val activeSentenceIndex = if (isPlaying || currentPositionMs > 0L) {
        (progressFraction * sentences.size).toInt().coerceIn(0, sentences.size - 1)
    } else -1

    // ExoPlayer Setup
    var exoPlayer by remember { mutableStateOf<ExoPlayer?>(null) }
    // TTS Setup (Fallback if no audio stream/file)
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(chapter.id, downloadedFile) {
        isPlaying = false
        currentPositionMs = 0L

        val player = ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(audioUri))
            prepare()
            setPlaybackSpeed(playbackSpeed)
            volume = volumeLevel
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
                    Toast.makeText(context, "امکان ارتباط آنلاین وجود ندارد. استفاده از سیستم آفلاین...", Toast.LENGTH_SHORT).show()
                }
            })
        }
        exoPlayer = player

        onDispose {
            exoPlayer?.release()
            exoPlayer = null
            tts?.stop()
            tts?.shutdown()
            tts = null
        }
    }

    // Synchronize position loop
    LaunchedEffect(isPlaying, exoPlayer) {
        if (exoPlayer != null) {
            while (isPlaying) {
                exoPlayer?.let { p ->
                    currentPositionMs = p.currentPosition.coerceAtLeast(0L)
                    val dur = p.duration
                    if (dur > 0L) {
                        totalDurationMs = dur
                    }
                }
                delay(150)
            }
        }
    }

    // Update volume when volumeLevel changes
    LaunchedEffect(volumeLevel) {
        exoPlayer?.volume = volumeLevel
    }

    // Helper functions
    fun formatTime(ms: Long): String {
        val totalSecs = (ms / 1000).toInt()
        val m = totalSecs / 60
        val s = totalSecs % 60
        return String.format(Locale.getDefault(), "%02d:%02d", m, s)
    }

    fun seekToFraction(fraction: Float) {
        val targetMs = (fraction * totalDurationMs).toLong()
        currentPositionMs = targetMs
        exoPlayer?.seekTo(targetMs)
    }

    fun togglePlayPause() {
        exoPlayer?.let { p ->
            if (p.isPlaying) {
                p.pause()
            } else {
                if (p.playbackState == Player.STATE_ENDED) {
                    p.seekTo(0L)
                }
                p.play()
            }
        }
    }

    fun stopAudio() {
        exoPlayer?.pause()
        exoPlayer?.seekTo(0L)
        isPlaying = false
        currentPositionMs = 0L
    }

    fun seekBySeconds(seconds: Int) {
        val deltaMs = seconds * 1000L
        val newMs = (currentPositionMs + deltaMs).coerceIn(0L, totalDurationMs)
        currentPositionMs = newMs
        exoPlayer?.seekTo(newMs)
    }

    fun changeSpeed() {
        val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
        val nextIdx = (speeds.indexOf(playbackSpeed) + 1) % speeds.size
        playbackSpeed = speeds[nextIdx]
        exoPlayer?.playbackParameters = PlaybackParameters(playbackSpeed)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = displayTitle,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = book.title,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        stopAudio()
                        onBackClick()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "بازگشت"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { isPersianTranslationVisible = !isPersianTranslationVisible }) {
                        Icon(
                            imageVector = if (isPersianTranslationVisible) Icons.Default.Translate else Icons.Default.GTranslate,
                            contentDescription = "نمایش/مخفی‌سازی ترجمه",
                            tint = if (isPersianTranslationVisible) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier.shadow(2.dp)
            )
        },
        bottomBar = {
            // Audio Player Control Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Audio Source Indicator Pill & Download Action
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = when {
                                hasLocalFile -> MaterialTheme.colorScheme.secondaryContainer
                                hasAssetFile -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.tertiaryContainer
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = when {
                                        hasLocalFile -> Icons.Default.CheckCircle
                                        hasAssetFile -> Icons.Default.AudioFile
                                        else -> Icons.Default.Cloud
                                    },
                                    contentDescription = null,
                                    tint = when {
                                        hasLocalFile -> MaterialTheme.colorScheme.onSecondaryContainer
                                        hasAssetFile -> MaterialTheme.colorScheme.onPrimaryContainer
                                        else -> MaterialTheme.colorScheme.onTertiaryContainer
                                    },
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = when {
                                        hasLocalFile -> "دانلود شده (پخش آفلاین)"
                                        hasAssetFile -> "فایل صوتی نیتیو"
                                        else -> "پخش آنلاین (استریم)"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        hasLocalFile -> MaterialTheme.colorScheme.onSecondaryContainer
                                        hasAssetFile -> MaterialTheme.colorScheme.onPrimaryContainer
                                        else -> MaterialTheme.colorScheme.onTertiaryContainer
                                    }
                                )
                            }
                        }

                        // Download Button if online
                        if (!hasLocalFile && !hasAssetFile) {
                            if (isDownloading) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(
                                        progress = { downloadProgress },
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${(downloadProgress * 100).toInt()}%",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            } else {
                                TextButton(
                                    onClick = {
                                        isDownloading = true
                                        coroutineScope.launch {
                                            val jsonUrl = chapter.audioUrl.replace(".mp3", ".json")
                                            val result = downloadManager.downloadChapterAudioAndText(
                                                chapterId = chapter.id,
                                                audioUrl = chapter.audioUrl,
                                                jsonUrl = jsonUrl,
                                                onProgress = { downloadProgress = it }
                                            )
                                            isDownloading = false
                                            if (result.isSuccess) {
                                                downloadedFile = result.getOrNull()
                                                Toast.makeText(context, "فصل با موفقیت برای استفاده آفلاین ذخیره شد 🎉", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "خطا در دانلود: ${result.exceptionOrNull()?.message}", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = "دانلود",
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("ذخیره آفلاین", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Timeline Slider & Timestamps
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatTime(currentPositionMs),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = formatTime(totalDurationMs),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }

                    Slider(
                        value = progressFraction,
                        onValueChange = { fraction ->
                            seekToFraction(fraction)
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Volume Boost Control Row
                    AnimatedVisibility(visible = isVolumeSliderVisible) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (volumeLevel == 0f) Icons.AutoMirrored.Filled.VolumeMute else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "قدرت صدا",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "قدرت صدا: ${(volumeLevel * 100).toInt()}%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Slider(
                                    value = volumeLevel,
                                    onValueChange = { volumeLevel = it },
                                    valueRange = 0.0f..2.0f,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Secondary Control Buttons: -10s, Volume Boost Toggle, Speed Toggle, +10s
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { seekBySeconds(-10) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Replay10,
                                contentDescription = "۱۰ ثانیه قبل",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("-10s", fontSize = 11.sp)
                        }

                        // Volume Control Toggle Button
                        IconButton(
                            onClick = { isVolumeSliderVisible = !isVolumeSliderVisible },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (volumeLevel > 1.0f) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Icon(
                                imageVector = if (volumeLevel == 0f) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "تنظیم صدا",
                                tint = if (volumeLevel > 1.0f) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Speed Pill Button
                        Button(
                            onClick = { changeSpeed() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                            shape = CircleShape
                        ) {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${playbackSpeed}x",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = { seekBySeconds(10) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("+10s", fontSize = 11.sp)
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.Default.Forward10,
                                contentDescription = "۱۰ ثانیه بعد",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Primary Playback Buttons: Prev, Stop, Main Play/Pause, Next
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Previous Track
                        IconButton(
                            onClick = {
                                previousChapter?.let { prev ->
                                    stopAudio()
                                    onChapterSelect(book.id, prev.id)
                                }
                            },
                            enabled = previousChapter != null
                        ) {
                            Icon(
                                imageVector = Icons.Default.SkipPrevious,
                                contentDescription = "فصل قبلی",
                                modifier = Modifier.size(28.dp),
                                tint = if (previousChapter != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            )
                        }

                        // Stop Button
                        IconButton(onClick = { stopAudio() }) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = "توقف",
                                modifier = Modifier.size(26.dp),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }

                        // Big Play / Pause Circle Button
                        Surface(
                            onClick = { togglePlayPause() },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            shadowElevation = 6.dp,
                            modifier = Modifier.size(58.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (isPlaying) "توقف موقت" else "پخش",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }

                        // Next Track
                        IconButton(
                            onClick = {
                                nextChapter?.let { next ->
                                    stopAudio()
                                    onChapterSelect(book.id, next.id)
                                }
                            },
                            enabled = nextChapter != null
                        ) {
                            Icon(
                                imageVector = Icons.Default.SkipNext,
                                contentDescription = "فصل بعدی",
                                modifier = Modifier.size(28.dp),
                                tint = if (nextChapter != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Chapter Title & Info Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = displayTitle,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = displayTitlePersian,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Persian Translation Card (if enabled)
            AnimatedVisibility(visible = isPersianTranslationVisible) {
                if (displayContentPersian.isNotBlank()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🇮🇷", fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "ترجمه روان فارسی:",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = displayContentPersian,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 24.sp
                            )
                        }
                    }
                }
            }

            // Interactive Sentences Reader List (Tap-to-seek)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "متن انگلیسی (همگام با صوت):",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "برای رفتن به جمله، روی آن بزنید",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                sentences.forEachIndexed { index, sentence ->
                    val isActive = index == activeSentenceIndex

                    val animatedBgColor by animateColorAsState(
                        targetValue = if (isActive) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        label = "sentenceBg"
                    )

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val targetFraction = index.toFloat() / sentences.size.toFloat()
                                seekToFraction(targetFraction)
                                if (!isPlaying) {
                                    togglePlayPause()
                                }
                            },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = animatedBgColor),
                        border = if (isActive) {
                            androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                        } else {
                            androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        },
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isActive) 4.dp else 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isActive) {
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(28.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                            }

                            Text(
                                text = sentence,
                                fontSize = 16.sp,
                                lineHeight = 26.sp,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                color = if (isActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
