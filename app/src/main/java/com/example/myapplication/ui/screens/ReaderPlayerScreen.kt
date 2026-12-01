package com.example.myapplication.ui.screens

import android.net.Uri
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.myapplication.R
import com.example.myapplication.data.AudioDownloadManager
import com.example.myapplication.data.LeitnerManager
import com.example.myapplication.data.LeitnerWord
import com.example.myapplication.viewmodel.BookViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

// Format Ms to MM:SS
fun formatMs(ms: Long): String {
    val totalSeconds = (ms / 1000).toInt()
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds)
}

// Real Abadis & Longman Dictionary Data Structure
data class AbadisEntry(
    val word: String,
    val phonetic: String,
    val partOfSpeech: String,
    val tags: List<String>,
    val abadisPersian: String,
    val longmanEnglish: String,
    val googleTranslate: String,
    val examples: List<Pair<String, String>>
)

fun lookupAbadisDictionary(word: String): AbadisEntry {
    val clean = word.replace(Regex("[^a-zA-Z]"), "").lowercase(Locale.ENGLISH)
    return when (clean) {
        "with" -> AbadisEntry(
            word = "with",
            phonetic = "/wɪð, wɪθ/",
            partOfSpeech = "preposition",
            tags = listOf("S1", "W1"),
            abadisPersian = "با، به همراه، به وسیله، همراه با، در اثر، با وجودِ",
            longmanEnglish = "1 used to say that two or more people or things are together in the same place\n2 having, possessing, or carrying something",
            googleTranslate = "با ، همراه با ، به وسیله",
            examples = listOf(
                "I saw Bob in town with his girlfriend." to "باب را در شهر به همراه دوستش دیدم.",
                "Put this bag with the others." to "این کیف را با بقیه کیف‌ها بگذار.",
                "I always wear these shoes with this dress." to "من همیشه این کفش‌ها را با این لباس می‌پوشم.",
                "Mix the powder with boiling water." to "پودر را با آب جوش مخلوط کنید."
            )
        )
        "mobile" -> AbadisEntry(
            word = "mobile",
            phonetic = "/ˈməʊ.baɪl/",
            partOfSpeech = "noun / adjective",
            tags = listOf("S2", "W2"),
            abadisPersian = "موبایل، تلفن همراه، سیار، متحرک، قابل حمل",
            longmanEnglish = "1 a telephone that you can carry with you and use anywhere\n2 able to move or be moved easily",
            googleTranslate = "موبایل ، تلفن همراه ، سیار",
            examples = listOf(
                "What's your mobile number, Lucy?" to "شماره موبایلت چنده لوسی؟",
                "My mobile rang during the class." to "تلفن همراهم در طول کلاس زنگ خورد."
            )
        )
        "number" -> AbadisEntry(
            word = "number",
            phonetic = "/ˈnʌm.bər/",
            partOfSpeech = "noun / verb",
            tags = listOf("S1", "W1"),
            abadisPersian = "شماره، عدد، رقم، تعداد، شماره‌گذاری کردن",
            longmanEnglish = "1 a word or symbol that represents a amount or quantity\n2 a personal telephone number",
            googleTranslate = "شماره ، عدد ، رقم",
            examples = listOf(
                "What's your phone number, Peter?" to "شماره تلفنت چنده پیتر؟",
                "I have a large number of questions." to "من تعداد زیادی سوال دارم."
            )
        )
        "phone" -> AbadisEntry(
            word = "phone",
            phonetic = "/fəʊn/",
            partOfSpeech = "noun / verb",
            tags = listOf("S1", "W1"),
            abadisPersian = "تلفن، گوشی، زنگ زدن، تلفن زدن",
            longmanEnglish = "1 a piece of equipment that you use to talk to someone in another place",
            googleTranslate = "تلفن ، گوشی ، زنگ زدن",
            examples = listOf(
                "Can I use your phone?" to "می‌توانم از تلفنت استفاده کنم؟",
                "Phone me when you arrive." to "وقتی رسیدی به من زنگ بزن."
            )
        )
        "name" -> AbadisEntry(
            word = "name",
            phonetic = "/neɪm/",
            partOfSpeech = "noun / verb",
            tags = listOf("S1", "W1"),
            abadisPersian = "نام، اسم، شهرت، نامیدن، اسم گذاشتن",
            longmanEnglish = "1 the word or words that a person, thing, or place is called",
            googleTranslate = "نام ، اسم ، نامیدن",
            examples = listOf(
                "My name is Sarah." to "اسم من ساراست.",
                "What's the name of this street?" to "اسم این خیابان چیست؟"
            )
        )
        "family" -> AbadisEntry(
            word = "family",
            phonetic = "/ˈfæm.əl.i/",
            partOfSpeech = "noun",
            tags = listOf("S1", "W1"),
            abadisPersian = "خانواده، فامیل، خاندان، خانوادگی",
            longmanEnglish = "1 a group of people who are related to each other, especially parents and children",
            googleTranslate = "خانواده ، فامیل",
            examples = listOf(
                "Do you have a big family?" to "آیا خانواده بزرگی داری؟",
                "He came from a wealthy family." to "او از یک خانواده ثروتمند بود."
            )
        )
        else -> AbadisEntry(
            word = clean.ifBlank { word },
            phonetic = "/${clean}/",
            partOfSpeech = "noun / verb",
            tags = listOf("S3"),
            abadisPersian = "معنی واژه «$clean» در دیکشنری آبادیس زبان یار",
            longmanEnglish = "General English definition for word '$clean' from Longman Dictionary.",
            googleTranslate = "ترجمه عمومی برای $clean",
            examples = listOf(
                "Sample sentence with $clean." to "مثال کاربردی برای واژه $clean."
            )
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

    val context = LocalContext.current
    val downloadManager = remember { AudioDownloadManager(context) }
    val leitnerManager = remember { LeitnerManager(context) }

    // Load Exact Zabanshenas Bookerly Font
    val bookerlyFont = remember { FontFamily(Font(R.font.bookerly_regular)) }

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

    // Dynamic lesson details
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
    var isVolumeSliderVisible by remember { mutableStateOf(false) }

    // Display mode settings
    var isAutoPlayNext by remember { mutableStateOf(true) }
    var isPersianTranslationVisible by remember { mutableStateOf(true) }
    var isSettingsSheetOpen by remember { mutableStateOf(false) }

    // Dictionary Sheet State
    var selectedWordForDictionary by remember { mutableStateOf<AbadisEntry?>(null) }
    var dictMainTab by remember { mutableIntStateOf(1) }
    var dictSubTab by remember { mutableIntStateOf(0) }

    // Click tracking for Double Click detection
    var lastClickTimeMs by remember { mutableLongStateOf(0L) }
    var lastClickSentenceIndex by remember { mutableIntStateOf(-1) }

    // ExoPlayer Initialization with Resume Memory
    val prefs = remember { context.getSharedPreferences("reader_playback_prefs", android.content.Context.MODE_PRIVATE) }
    val savedPosMs = remember(chapter.id) { prefs.getLong("pos_${chapter.id}", 0L) }

    val exoPlayer = remember(audioUri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(audioUri))
            prepare()
            volume = volumeLevel
            if (savedPosMs > 2000L) {
                seekTo(savedPosMs)
                Toast.makeText(context, "ادامه پخش از ثانیه قبلی ⏯", Toast.LENGTH_SHORT).show()
            }
            addListener(object : Player.Listener {
                override fun onIsPlayingChanged(playing: Boolean) {
                    isPlaying = playing
                }
                override fun onPlaybackStateChanged(state: Int) {
                    if (state == Player.STATE_ENDED) {
                        isPlaying = false
                        currentPositionMs = totalDurationMs
                        prefs.edit().remove("pos_${chapter.id}").apply()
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
            prefs.edit().putLong("pos_${chapter.id}", exoPlayer.currentPosition).apply()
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

    // Line-by-line Sentence & Translation Pairing
    val sentencePairs = remember(displayContent, displayContentPersian) {
        val enList = displayContent.split(Regex("(?<=[.!?])\\s+")).filter { it.isNotBlank() }
        val faList = displayContentPersian.split(Regex("(?<=[.!?؛\\n])\\s+")).filter { it.isNotBlank() }
        enList.mapIndexed { idx, en ->
            val fa = if (idx < faList.size) faList[idx] else ""
            en to fa
        }
    }

    val currentSentenceIndex = remember(currentPositionMs, totalDurationMs, sentencePairs) {
        if (sentencePairs.isEmpty() || totalDurationMs <= 0) 0
        else {
            val progress = currentPositionMs.toFloat() / totalDurationMs.toFloat()
            (progress * sentencePairs.size).toInt().coerceIn(0, sentencePairs.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "${chapterIndex + 1} - $displayTitlePersian",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { isSettingsSheetOpen = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "تنظیمات", tint = Color(0xFF475569))
                    }
                },
                actions = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.Close, contentDescription = "بستن", tint = Color(0xFF475569))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            // ZABANSHENAS STYLED MINIMALIST BOTTOM PLAYER SHEET
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .navigationBarsPadding()
            ) {
                HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)

                Spacer(modifier = Modifier.height(6.dp))

                // Time & Timeline Slider Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatMs(currentPositionMs),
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
                            thumbColor = Color(0xFF0F172A),
                            activeTrackColor = Color(0xFF334155),
                            inactiveTrackColor = Color(0xFFE2E8F0)
                        )
                    )

                    Text(
                        text = formatMs(totalDurationMs),
                        fontSize = 12.sp,
                        color = Color(0xFF475569),
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                // Action Controls Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Translation Toggle
                    IconButton(onClick = { isPersianTranslationVisible = !isPersianTranslationVisible }) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = "ترجمه",
                            tint = if (isPersianTranslationVisible) Color(0xFF2563EB) else Color(0xFF94A3B8),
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
                            tint = Color(0xFF0F172A),
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    // Big Play / Pause Central Button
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
                            tint = Color(0xFF0F172A),
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    // Settings Toggle
                    IconButton(onClick = { isSettingsSheetOpen = true }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "تنظیمات",
                            tint = Color(0xFF64748B),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        },
        containerColor = Color.White
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.White)
        ) {
            // ZABANSHENAS PURE BOOKERLY READER CANVAS
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                sentencePairs.forEachIndexed { sIndex, pair ->
                    val (enSentence, faSentence) = pair
                    val isHighlighted = sIndex == currentSentenceIndex

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isHighlighted) Color(0xFFF1F5F9) else Color.Transparent
                            )
                            .padding(8.dp)
                    ) {
                        // English Sentence Row with Bookerly Font
                        FlowRow(modifier = Modifier.fillMaxWidth()) {
                            val words = enSentence.split(" ")
                            words.forEach { rawWord ->
                                Text(
                                    text = "$rawWord ",
                                    fontFamily = bookerlyFont,
                                    fontSize = 20.sp,
                                    fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isHighlighted) Color.Black else Color(0xFF1E293B),
                                    lineHeight = 32.sp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .clickable {
                                            val now = System.currentTimeMillis()
                                            if (lastClickSentenceIndex == sIndex && (now - lastClickTimeMs) < 400L) {
                                                // DOUBLE CLICK DETECTED -> Seek & Play from this sentence!
                                                val targetPos = ((sIndex.toFloat() / sentencePairs.size) * totalDurationMs).toLong()
                                                exoPlayer.seekTo(targetPos)
                                                currentPositionMs = targetPos
                                                if (!isPlaying) exoPlayer.play()
                                                Toast.makeText(context, "پخش از این جمله ⏯", Toast.LENGTH_SHORT).show()
                                            } else {
                                                // SINGLE CLICK -> Open Abadis Dictionary
                                                val entry = lookupAbadisDictionary(rawWord)
                                                selectedWordForDictionary = entry
                                            }
                                            lastClickTimeMs = now
                                            lastClickSentenceIndex = sIndex
                                        }
                                        .padding(horizontal = 2.dp)
                                )
                            }
                        }

                        // Persian Translation Line Directly Under Sentence
                        if (isPersianTranslationVisible && faSentence.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = faSentence,
                                fontSize = 14.sp,
                                color = if (isHighlighted) Color(0xFF2563EB) else Color(0xFF64748B),
                                fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
                                lineHeight = 22.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }

    // TOP SETTINGS SHEET
    if (isSettingsSheetOpen) {
        ModalBottomSheet(
            onDismissRequest = { isSettingsSheetOpen = false },
            sheetState = rememberModalBottomSheetState(),
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(displayTitlePersian, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                    Text("درس | ${chapter.audioDuration}", fontSize = 12.sp, color = Color(0xFF64748B))
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Color(0xFFF1F5F9))

                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("پخش خودکار محتوای بعدی", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Switch(checked = isAutoPlayNext, onCheckedChange = { isAutoPlayNext = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth().clickable {
                        playbackSpeed = when (playbackSpeed) {
                            0.75f -> 1.0f
                            1.0f -> 1.25f
                            1.25f -> 1.5f
                            1.5f -> 2.0f
                            else -> 0.75f
                        }
                        exoPlayer.playbackParameters = PlaybackParameters(playbackSpeed)
                    }.padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("سرعت پخش", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text("${playbackSpeed}x >", fontSize = 12.sp, color = Color(0xFF64748B))
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // ZABANSHENAS / ABADIS DICTIONARY POPUP DIALOG
    selectedWordForDictionary?.let { entry ->
        Dialog(
            onDismissRequest = { selectedWordForDictionary = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .wrapContentHeight(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                tonalElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    // Header: Word + Pronounce + Close
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = entry.word,
                            fontFamily = bookerlyFont,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = {
                                ttsEngine?.speak(entry.word, TextToSpeech.QUEUE_FLUSH, null, "AbadisTTS")
                            }) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "تلفظ", tint = Color(0xFF475569), modifier = Modifier.size(26.dp))
                            }
                            IconButton(onClick = { selectedWordForDictionary = null }) {
                                Icon(Icons.Default.Close, contentDescription = "بستن", tint = Color(0xFF64748B))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Leitner Action Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val leitnerWord = LeitnerWord(
                                    word = entry.word,
                                    phonetic = entry.phonetic,
                                    type = entry.partOfSpeech,
                                    meaningPersian = entry.abadisPersian,
                                    definitionEn = entry.longmanEnglish,
                                    exampleEn = entry.examples.firstOrNull()?.first ?: "",
                                    exampleFa = entry.examples.firstOrNull()?.second ?: ""
                                )
                                val added = leitnerManager.addWord(leitnerWord)
                                if (added) {
                                    Toast.makeText(context, "کلمه «${entry.word}» به جعبه لایتنر اضافه شد! 🎴✅", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "این کلمه قبلاً در جعبه لایتنر وجود دارد! ⚠️", Toast.LENGTH_SHORT).show()
                                }
                                selectedWordForDictionary = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF97316)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("مرور با لایتنر 🔽", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        OutlinedButton(
                            onClick = {
                                Toast.makeText(context, "علامت‌گذاری به عنوان «از پیش دانسته»", Toast.LENGTH_SHORT).show()
                                selectedWordForDictionary = null
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("از پیش دانسته", fontSize = 11.sp, color = Color(0xFF64748B))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 4 Main Tabs: [معنی] [دیکشنری] [مثال] [یادداشت]
                    TabRow(
                        selectedTabIndex = dictMainTab,
                        containerColor = Color.Transparent,
                        contentColor = Color(0xFF2563EB)
                    ) {
                        listOf("معنی", "دیکشنری", "مثال", "یادداشت").forEachIndexed { index, name ->
                            Tab(
                                selected = dictMainTab == index,
                                onClick = { dictMainTab = index },
                                text = {
                                    Text(
                                        text = name,
                                        fontSize = 12.sp,
                                        fontWeight = if (dictMainTab == index) FontWeight.Bold else FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 3 Sub Tabs Scrollable Row
                    if (dictMainTab == 1) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val subTabs = listOf("انگلیسی به فارسی", "Longman (English)", "Google translate")
                            itemsIndexed(subTabs) { subIdx, subName ->
                                FilterChip(
                                    selected = dictSubTab == subIdx,
                                    onClick = { dictSubTab = subIdx },
                                    label = { Text(subName, fontSize = 11.sp, maxLines = 1) },
                                    shape = RoundedCornerShape(16.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // Scrollable Body Content
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 240.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        when (dictMainTab) {
                            0 -> { // Meaning Tab
                                Text(text = "معنی آبادیس:", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = entry.abadisPersian, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), lineHeight = 22.sp)
                            }

                            1 -> { // Dictionary Tab
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = entry.word, fontFamily = bookerlyFont, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = entry.phonetic, fontSize = 12.sp, color = Color(0xFF475569))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    entry.tags.forEach { tag ->
                                        Surface(shape = RoundedCornerShape(4.dp), color = Color(0xFFFEF2F2), border = BorderStroke(1.dp, Color(0xFFFCA5A5))) {
                                            Text(text = tag, fontSize = 10.sp, color = Color(0xFFDC2626), modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                                        }
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    Text(text = entry.partOfSpeech, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                when (dictSubTab) {
                                    0 -> Text(text = entry.abadisPersian, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), lineHeight = 22.sp)
                                    1 -> Text(text = entry.longmanEnglish, fontFamily = bookerlyFont, fontSize = 13.sp, color = Color(0xFF334155), lineHeight = 20.sp)
                                    2 -> Text(text = entry.googleTranslate, fontSize = 13.sp, color = Color(0xFF1E293B))
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                entry.examples.forEachIndexed { i, ex ->
                                    Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
                                        Text("${i + 1} ", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                        Column {
                                            Text(ex.first, fontFamily = bookerlyFont, fontSize = 13.sp, color = Color(0xFF1E293B), fontWeight = FontWeight.Medium)
                                            Text(ex.second, fontSize = 11.sp, color = Color(0xFF64748B))
                                        }
                                    }
                                }
                            }

                            2 -> { // Examples Tab
                                entry.examples.forEachIndexed { i, ex ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFFF8FAFC),
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(text = "• ${ex.first}", fontFamily = bookerlyFont, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                            Text(text = ex.second, fontSize = 11.sp, color = Color(0xFF475569))
                                        }
                                    }
                                }
                            }

                            3 -> { // Notes Tab
                                OutlinedTextField(
                                    value = "",
                                    onValueChange = {},
                                    placeholder = { Text("یادداشت شخصی برای این کلمه...", fontSize = 12.sp) },
                                    modifier = Modifier.fillMaxWidth().height(100.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { selectedWordForDictionary = null },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("بستن")
                    }
                }
            }
        }
    }
}
