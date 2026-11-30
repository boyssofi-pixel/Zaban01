package com.example.myapplication.ui.screens

import android.net.Uri
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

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
    return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds)
}

// Built-in English-Persian Dictionary Data Definition
data class DictionaryEntry(
    val word: String,
    val phonetic: String,
    val type: String,
    val meaningPersian: String,
    val exampleEn: String,
    val exampleFa: String
)

fun lookupDictionary(word: String): DictionaryEntry {
    val clean = word.replace(Regex("[^a-zA-Z]"), "").lowercase(Locale.ENGLISH)
    return when (clean) {
        "mobile" -> DictionaryEntry("mobile", "/ˈməʊ.baɪl/", "اسم (Noun)", "تلفن همراه، موبایل، قابل حمل", "What's your mobile number?", "شماره موبایلت چنده؟")
        "number" -> DictionaryEntry("number", "/ˈnʌm.bər/", "اسم (Noun)", "شماره، عدد، تعداد", "My phone number is 12345.", "شماره تلفنم ۱۲۳۴۵ است.")
        "phone" -> DictionaryEntry("phone", "/fəʊn/", "اسم (Noun)", "تلفن، گوشی", "Can I use your phone?", "می‌توانم از تلفنت استفاده کنم؟")
        "name" -> DictionaryEntry("name", "/neɪm/", "اسم (Noun)", "نام، اسم، شهرت", "My name is Sarah.", "اسم من ساراست.")
        "passport" -> DictionaryEntry("passport", "/ˈpɑːs.pɔːt/", "اسم (Noun)", "گذرنامه، پاسپورت", "Show your passport, please.", "لطفاً پاسپورت خود را نشان دهید.")
        "family" -> DictionaryEntry("family", "/ˈfæm.əl.i/", "اسم (Noun)", "خانواده، فامیل", "Do you have a big family?", "آیا خانواده بزرگی داری؟")
        "daughter" -> DictionaryEntry("daughter", "/ˈdɔː.tər/", "اسم (Noun)", "دختر (فرزند دختر)", "This is our daughter, Melanie.", "این دختر ما، ملانی است.")
        "son" -> DictionaryEntry("son", "/sʌn/", "اسم (Noun)", "پسر (فرزند پسر)", "This is our son, Russell.", "این پسر ما، راسل است.")
        "surname" -> DictionaryEntry("surname", "/ˈsɜː.neɪm/", "اسم (Noun)", "نام خانوادگی، فامیل", "Their surname is Gascal.", "نام خانوادگی آنها گاسکال است.")
        "dog" -> DictionaryEntry("dog", "/dɒɡ/", "اسم (Noun)", "سگ", "Its name is Rover.", "اسمش روور است.")
        "coffee" -> DictionaryEntry("coffee", "/ˈkɒf.i/", "اسم (Noun)", "قهوه", "A cup of coffee, please.", "یک فنجان قهوه، لطفا.")
        "tea" -> DictionaryEntry("tea", "/tiː/", "اسم (Noun)", "چای", "How much is a cup of tea?", "قیمت یک فنجان چای چقدر است؟")
        "pound" -> DictionaryEntry("pound", "/paʊnd/", "اسم (Noun)", "پوند (واحد پول بریتانیا)", "One pound fifty, please.", "یک پوند و پنجاه پنس، لطفا.")
        "alphabet" -> DictionaryEntry("alphabet", "/ˈæl.fə.bet/", "اسم (Noun)", "الفبا", "The English alphabet has 26 letters.", "الفبای انگلیسی ۲۶ حرف دارد.")
        "spell" -> DictionaryEntry("spell", "/spel/", "فعل (Verb)", "هجی کردن، بخش کردن کلمه", "How do you spell your name?", "اسمتان را چطور هجی می‌کنید؟")
        else -> DictionaryEntry(
            word = clean.ifBlank { word },
            phonetic = "/${clean}/",
            type = "واژه (Word)",
            meaningPersian = "معنی واژه «$clean» در کاتالوگ آموزشی زبان یار",
            exampleEn = "Sentence with $clean",
            exampleFa = "مثال کاربردی برای $clean"
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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

    // TextToSpeech for Dictionary pronunciation
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }
    LaunchedEffect(Unit) {
        ttsEngine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsEngine?.language = Locale.ENGLISH
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { ttsEngine?.shutdown() }
    }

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

    // Dictionary Sheet State
    var selectedWordForDictionary by remember { mutableStateOf<DictionaryEntry?>(null) }

    // ExoPlayer Initialization
    val exoPlayer = remember(audioUri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(audioUri))
            prepare()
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
                    Toast.makeText(context, "در حال استفاده از صوت محلی...", Toast.LENGTH_SHORT).show()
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
                    Column {
                        Text(
                            text = displayTitle,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            color = MaterialTheme.colorScheme.onSurface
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
                    IconButton(onClick = onBackClick) {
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
                            contentDescription = "ترجمه فارسی",
                            tint = if (isPersianTranslationVisible) MaterialTheme.colorScheme.primary else Color.Gray
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Main Reader Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .padding(bottom = 220.dp) // High bottom padding so content never gets covered
            ) {
                // Lesson Title Header
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = displayTitle,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = {
                                if (!hasLocalFile && !isDownloading) {
                                    coroutineScope.launch {
                                        isDownloading = true
                                        val jsonUrl = chapter.audioUrl.replace(".mp3", ".json")
                                        downloadManager.downloadChapterAudioAndText(
                                            chapterId = chapter.id,
                                            audioUrl = chapter.audioUrl,
                                            jsonUrl = jsonUrl,
                                            onProgress = { downloadProgress = it }
                                        )
                                        isDownloading = false
                                        downloadedFile = downloadManager.getLocalAudioFile(chapter.id)
                                    }
                                }
                            }) {
                                Icon(
                                    imageVector = if (hasLocalFile) Icons.Default.CheckCircle else Icons.Default.CloudDownload,
                                    contentDescription = "دانلود",
                                    tint = if (hasLocalFile) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = displayTitlePersian,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Persian Translation Card (if enabled)
                AnimatedVisibility(visible = isPersianTranslationVisible && displayContentPersian.isNotBlank()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🇮🇷", fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ترجمه روان فارسی:",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = displayContentPersian,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 24.sp
                            )
                        }
                    }
                }

                // Interactive Click-on-Word English Reader Canvas
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "🇬🇧 متن انگلیسی (لمس کلمه = دیکشنری):",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        sentences.forEachIndexed { sIndex, sentence ->
                            val isHighlighted = sIndex == currentSentenceIndex
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isHighlighted) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                        else Color.Transparent
                                    )
                                    .padding(8.dp)
                            ) {
                                // Clickable Words Flow Row
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    val words = sentence.split(" ")
                                    words.forEach { rawWord ->
                                        Text(
                                            text = "$rawWord ",
                                            fontSize = 16.sp,
                                            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isHighlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            lineHeight = 26.sp,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .clickable {
                                                    val entry = lookupDictionary(rawWord)
                                                    selectedWordForDictionary = entry
                                                }
                                                .padding(horizontal = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Navigation Row to Previous & Next Chapters
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (previousChapter != null) {
                        OutlinedButton(
                            onClick = { onChapterSelect(book.id, previousChapter.id) },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.NavigateBefore, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("درس قبلی", fontSize = 12.sp)
                        }
                    } else {
                        Spacer(modifier = Modifier.width(10.dp))
                    }

                    if (nextChapter != null) {
                        Button(
                            onClick = { onChapterSelect(book.id, nextChapter.id) },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("درس بعدی", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.NavigateNext, contentDescription = null)
                        }
                    }
                }
            }

            // POPULAR PREVIOUS PLAYER - RAISED HIGH ABOVE MOBILE NAVIGATION CONTROLLERS
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 28.dp) // Added vertical margin so it stays high above phone controls!
                    .navigationBarsPadding() // Fixed bottom margin so it never goes under system buttons!
                    .shadow(12.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Timeline Slider
                    Slider(
                        value = currentPositionMs.toFloat(),
                        onValueChange = { pos ->
                            exoPlayer.seekTo(pos.toLong())
                            currentPositionMs = pos.toLong()
                        },
                        valueRange = 0f..totalDurationMs.toFloat().coerceAtLeast(1f),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Time Indicators
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(formatMs(currentPositionMs), fontSize = 11.sp, color = Color.Gray)
                        Text(formatMs(totalDurationMs), fontSize = 11.sp, color = Color.Gray)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Player Controls Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Playback Speed Toggle
                        TextButton(onClick = {
                            playbackSpeed = when (playbackSpeed) {
                                0.75f -> 1.0f
                                1.0f -> 1.25f
                                1.25f -> 1.5f
                                1.5f -> 2.0f
                                else -> 0.75f
                            }
                            exoPlayer.playbackParameters = PlaybackParameters(playbackSpeed)
                        }) {
                            Text("${playbackSpeed}x", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        // Replay 10s
                        IconButton(onClick = {
                            val newPos = (currentPositionMs - 10000).coerceAtLeast(0L)
                            exoPlayer.seekTo(newPos)
                            currentPositionMs = newPos
                        }) {
                            Icon(Icons.Default.Replay10, contentDescription = "-10s")
                        }

                        // Big Play / Pause Central Button
                        IconButton(
                            onClick = {
                                if (isPlaying) exoPlayer.pause() else exoPlayer.play()
                            },
                            modifier = Modifier
                                .size(56.dp)
                                .shadow(6.dp, CircleShape)
                                .background(MaterialTheme.colorScheme.primary, CircleShape)
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "پخش",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        // Forward 10s
                        IconButton(onClick = {
                            val newPos = (currentPositionMs + 10000).coerceAtMost(totalDurationMs)
                            exoPlayer.seekTo(newPos)
                            currentPositionMs = newPos
                        }) {
                            Icon(Icons.Default.Forward10, contentDescription = "+10s")
                        }

                        // Volume Boost Toggle
                        IconButton(onClick = { isVolumeSliderVisible = !isVolumeSliderVisible }) {
                            Icon(
                                imageVector = if (volumeLevel > 1.0f) Icons.Default.VolumeUp else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Volume Boost",
                                tint = if (volumeLevel > 1.0f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Expandable Volume Boost Slider (up to 200%)
                    AnimatedVisibility(visible = isVolumeSliderVisible) {
                        Column(modifier = Modifier.padding(top = 8.dp)) {
                            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "تقویت صدا (Boost): ${(volumeLevel * 100).toInt()}%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (volumeLevel > 1.0f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                )
                                Slider(
                                    value = volumeLevel,
                                    onValueChange = { vol ->
                                        volumeLevel = vol
                                        exoPlayer.volume = vol
                                    },
                                    valueRange = 0f..2.0f,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // DICTIONARY DIALOG SHEET
    selectedWordForDictionary?.let { entry ->
        AlertDialog(
            onDismissRequest = { selectedWordForDictionary = null },
            icon = { Icon(Icons.Default.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = entry.word, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(text = "${entry.phonetic} • ${entry.type}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = {
                        ttsEngine?.speak(entry.word, TextToSpeech.QUEUE_FLUSH, null, "DictTTS")
                    }) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "تلفظ", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "معنی فارسی:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Text(text = entry.meaningPersian, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "مثال کاربردی:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(text = entry.exampleEn, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary)
                            Text(text = entry.exampleFa, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { selectedWordForDictionary = null }) {
                    Text("متوجه شدم")
                }
            }
        )
    }
}
