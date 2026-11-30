package com.example.myapplication.ui.screens

import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.Book
import com.example.myapplication.data.LeitnerManager
import com.example.myapplication.data.LeitnerWord
import com.example.myapplication.viewmodel.BookViewModel
import java.util.Locale

// Data class for Top Section Tabs (زبانیار، زیبوک، زوم)
data class TopTabItem(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val badgeColor: Color
)

// Data class for Bottom Navigation Items (خانه، کاوش، لایتنر، گفت‌وگو)
data class BottomNavItem(
    val id: String,
    val title: String,
    val icon: ImageVector
)

// Sample Book Cover Item for Categories
data class CategoryBookItem(
    val id: String,
    val title: String,
    val coverEmoji: String,
    val coverBg: Color,
    val category: String,
    val duration: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onBookClick: (String) -> Unit,
    viewModel: BookViewModel = viewModel()
) {
    val context = LocalContext.current

    // Top Tab Selected State (Zaban Yar, ZBook, Zoom)
    var selectedTopTabId by remember { mutableStateOf("zabanyar") }

    // Bottom Navigation Selected State (Home, Explore, Leitner, Chat)
    var selectedBottomNavId by remember { mutableStateOf("home") }

    val topTabs = listOf(
        TopTabItem("zabanyar", "زبانیار", Icons.Default.School, Color(0xFF2563EB)),
        TopTabItem("zbook", "زیبوک", Icons.Default.MenuBook, Color(0xFF059669)),
        TopTabItem("zoom", "زوم", Icons.Default.OndemandVideo, Color(0xFFD97706))
    )

    val bottomNavs = listOf(
        BottomNavItem("home", "خانه", Icons.Default.Home),
        BottomNavItem("explore", "کاوش", Icons.Default.Search),
        BottomNavItem("leitner", "لایتنر", Icons.Default.Style),
        BottomNavItem("chat", "گفت‌وگو", Icons.Default.ChatBubbleOutline)
    )

    val books by viewModel.booksState.collectAsState()

    // Automatically sync updated online catalog from user's Zaban01 GitHub repository
    LaunchedEffect(Unit) {
        viewModel.refreshCatalog("https://raw.githubusercontent.com/boyssofi-pixel/Zaban01/main/books_catalog.json")
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .shadow(2.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                // Top Tab Selector Bar (زبانیار، زیبوک، زوم)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    topTabs.forEach { tab ->
                        val isSelected = selectedTopTabId == tab.id
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) tab.badgeColor.copy(alpha = 0.12f) else Color.Transparent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { selectedTopTabId = tab.id }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.title,
                                    tint = if (isSelected) tab.badgeColor else Color(0xFF64748B),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = tab.title,
                                    fontSize = 15.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) tab.badgeColor else Color(0xFF475569)
                                )
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            // Bottom Navigation Bar (خانه، کاوش، لایتنر، گفت‌وگو)
            Surface(
                shadowElevation = 8.dp,
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    bottomNavs.forEach { nav ->
                        val isSelected = selectedBottomNavId == nav.id
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { selectedBottomNavId = nav.id }
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = nav.icon,
                                contentDescription = nav.title,
                                tint = if (isSelected) Color(0xFF2563EB) else Color(0xFF94A3B8),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = nav.title,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color(0xFF2563EB) else Color(0xFF64748B)
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF8FAFC))
        ) {
            when (selectedBottomNavId) {
                "home" -> HomeMainContent(
                    selectedTopTabId = selectedTopTabId,
                    books = books,
                    onBookClick = onBookClick
                )

                "explore" -> ExplorePlaceholder()
                "leitner" -> LeitnerBoxScreen()
                "chat" -> ChatPlaceholder()
            }
        }
    }
}

// INTERACTIVE 5-BOX LEITNER SCREEN
@Composable
fun LeitnerBoxScreen() {
    val context = LocalContext.current
    val leitnerManager = remember { LeitnerManager(context) }
    var words by remember { mutableStateOf(leitnerManager.getWords()) }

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

    var activeReviewBoxIndex by remember { mutableIntStateOf(1) }
    var activeWordIndex by remember { mutableIntStateOf(0) }
    var isCardFlipped by remember { mutableStateOf(false) }

    val currentBoxWords = remember(words, activeReviewBoxIndex) {
        words.filter { it.boxIndex == activeReviewBoxIndex }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "جعبه لایتنر ۵ خانه‌ای زبان یار 🎴",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
        )
        Text(
            text = "کلماتی که حین خواندن دروس لمس و ثبت کردید را مرور کنید.",
            fontSize = 12.sp,
            color = Color(0xFF64748B)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 5 Leitner Boxes Selector Row
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(5) { i ->
                val boxNum = i + 1
                val count = words.count { it.boxIndex == boxNum }
                val isSelected = activeReviewBoxIndex == boxNum
                Card(
                    modifier = Modifier
                        .clickable {
                            activeReviewBoxIndex = boxNum
                            activeWordIndex = 0
                            isCardFlipped = false
                        },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color(0xFF2563EB) else Color.White
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "خانه $boxNum",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else Color(0xFF1E293B)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "$count کلمه",
                            fontSize = 11.sp,
                            color = if (isSelected) Color.White.copy(alpha = 0.85f) else Color(0xFF64748B)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (currentBoxWords.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🎉", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "هیچ کلمه‌ای در خانه $activeReviewBoxIndex وجود ندارد!",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "حین خواندن دروس، با لمس کلمات و زدن دکمه «ثبت در لایتنر» کلمات جدید را اینجا مرور کنید.",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            val activeWord = currentBoxWords[activeWordIndex.coerceIn(0, currentBoxWords.size - 1)]

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clickable { isCardFlipped = !isCardFlipped },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFEFF6FF)) {
                            Text(
                                text = "کلمه ${activeWordIndex + 1} از ${currentBoxWords.size}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2563EB),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        IconButton(onClick = {
                            ttsEngine?.speak(activeWord.word, TextToSpeech.QUEUE_FLUSH, null, "LeitnerTTS")
                        }) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "تلفظ", tint = Color(0xFF2563EB))
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = activeWord.word, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "${activeWord.phonetic} • ${activeWord.type}", fontSize = 14.sp, color = Color(0xFF2563EB))

                        Spacer(modifier = Modifier.height(20.dp))

                        if (!isCardFlipped) {
                            Text(
                                text = "💡 (برای مشاهده معنی لمس کنید)",
                                fontSize = 12.sp,
                                color = Color(0xFF94A3B8)
                            )
                        } else {
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(text = "معنی فارسی:", fontSize = 11.sp, color = Color.Gray)
                            Text(text = activeWord.meaningPersian, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(text = activeWord.exampleEn, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1E293B))
                            Text(text = activeWord.exampleFa, fontSize = 11.sp, color = Color(0xFF64748B))
                        }
                    }

                    if (isCardFlipped) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    leitnerManager.updateWordBox(activeWord.id, isCorrect = false)
                                    words = leitnerManager.getWords()
                                    isCardFlipped = false
                                    Toast.makeText(context, "کلمه به خانه ۱ برگشت! 🔄", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("بلد نبودم ❌", color = Color.Red, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    leitnerManager.updateWordBox(activeWord.id, isCorrect = true)
                                    words = leitnerManager.getWords()
                                    isCardFlipped = false
                                    Toast.makeText(context, "عالی! کلمه ارتقا یافت ✅", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("بلد بودم ✅", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}

// MAIN HOME CONTENT WITH EDITOR'S PICK & CATEGORY CAROUSELS
@Composable
fun HomeMainContent(
    selectedTopTabId: String,
    books: List<Book>,
    onBookClick: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        when (selectedTopTabId) {
            "zabanyar" -> {
                // Editor's Pick Horizontal Carousel
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "انتخاب سردبیر",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A),
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(editorPickItems) { item ->
                                EditorPickCard(item = item)
                            }
                        }
                    }
                }

                // Simple Stories Category
                item {
                    CategoryCarouselSection(
                        title = "داستان‌های ساده",
                        items = simpleStoriesItems,
                        onItemClick = { if (books.isNotEmpty()) onBookClick(books.first().id) }
                    )
                }

                // English Conversation Category (Main Courses)
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "مکالمه زبان انگلیسی",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A),
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            books.forEach { book ->
                                MainCourseCard(book = book, onClick = { onBookClick(book.id) })
                            }
                        }
                    }
                }
            }

            "zbook" -> {
                // ZBook Audiobooks & Novels Section
                item {
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Text(
                            text = "زیبوک - رمان‌های صوتی بین‌المللی 📚",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF059669)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            items(zbookSampleItems) { item ->
                                CategoryBookCard(item = item, onClick = { if (books.isNotEmpty()) onBookClick(books.first().id) })
                            }
                        }
                    }
                }
            }

            "zoom" -> {
                // Zoom Short Educational Videos Section
                item {
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Text(
                            text = "زوم - انیمیشن‌ها و ویدیوهای زبان 🎬",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD97706)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            items(zoomSampleItems) { item ->
                                CategoryBookCard(item = item, onClick = { if (books.isNotEmpty()) onBookClick(books.first().id) })
                            }
                        }
                    }
                }
            }
        }
    }
}

// EDITOR'S PICK BIG BANNER CARD
@Composable
fun EditorPickCard(item: CategoryBookItem) {
    Card(
        modifier = Modifier
            .width(280.dp)
            .height(160.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(item.coverBg, item.coverBg.copy(alpha = 0.7f))
                    )
                )
                .padding(16.dp),
            contentAlignment = Alignment.BottomStart
        ) {
            Column {
                Text(text = item.coverEmoji, fontSize = 36.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = item.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = item.category,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }
    }
}

// CATEGORY CAROUSEL SECTION
@Composable
fun CategoryCarouselSection(
    title: String,
    items: List<CategoryBookItem>,
    onItemClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A),
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(items) { item ->
                CategoryBookCard(item = item, onClick = onItemClick)
            }
        }
    }
}

// CATEGORY BOOK COVER CARD
@Composable
fun CategoryBookCard(
    item: CategoryBookItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(140.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(item.coverBg),
                contentAlignment = Alignment.Center
            ) {
                Text(text = item.coverEmoji, fontSize = 42.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B),
                textAlign = TextAlign.Center,
                maxLines = 2,
                lineHeight = 16.sp
            )
        }
    }
}

// MAIN COURSE CARD
@Composable
fun MainCourseCard(
    book: Book,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFEFF6FF)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = book.coverEmoji, fontSize = 32.sp)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = book.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = book.author, fontSize = 12.sp, color = Color(0xFF64748B))
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFE0F2FE)) {
                        Text(text = book.level, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0369A1), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                    Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFDCFCE7)) {
                        Text(text = "${book.chapters.size} فصل", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
            }
            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFF94A3B8))
        }
    }
}

// PLACEHOLDERS FOR OTHER BOTTOM NAV TABS
@Composable
fun ExplorePlaceholder() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color(0xFF2563EB))
            Spacer(modifier = Modifier.height(12.dp))
            Text("بخش کاوش و جستجوی پیشرفته", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ChatPlaceholder() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color(0xFFD97706))
            Spacer(modifier = Modifier.height(12.dp))
            Text("تالار گفت‌وگو و تمرین مکالمه", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// SAMPLE SAMPLE DATA
val editorPickItems = listOf(
    CategoryBookItem("ed1", "داستان‌های واقعی 🏔", "⛰️", Color(0xFF1E3A8A), "کوهنوردی و ماجراجویی", "۱۰ بخش"),
    CategoryBookItem("ed2", "اصطلاحات عامیانه 💬", "🗣️", Color(0xFF047857), "مکالمات روزمره انگلیسی", "۱۵ بخش")
)

val simpleStoriesItems = listOf(
    CategoryBookItem("ss1", "داستان‌های بچگانه", "🧒", Color(0xFFF59E0B), "سطح مبتدی", "۸ بخش"),
    CategoryBookItem("ss2", "داستان‌های مصور صوتی", "📖", Color(0xFF06B6D4), "مصور و جذاب", "۱۲ بخش"),
    CategoryBookItem("ss3", "داستان‌های واقعی", "🌄", Color(0xFF6366F1), "ماجراجویی", "۱۰ بخش")
)

val zbookSampleItems = listOf(
    CategoryBookItem("zb1", "شازده کوچولو", "👑", Color(0xFF059669), "رمان صوتی", "۲ ساعت"),
    CategoryBookItem("zb2", "هری پاتر و سنگ جادو", "⚡", Color(0xFF7C3AED), "داستانی جذاب", "۴ ساعت"),
    CategoryBookItem("zb3", "جزیره گنج", "🏴‍☠️", Color(0xFFD97706), "ماجراجویی", "۳ ساعت")
)

val zoomSampleItems = listOf(
    CategoryBookItem("zm1", "انیمیشن انکانتو", "✨", Color(0xFFD97706), "فیلم و زیرنویس", "۴۵ دقیقه"),
    CategoryBookItem("zm2", "مستند حیات وحش", "🦁", Color(0xFF0284C7), "ویدیو آموزشی", "۳۰ دقیقه"),
    CategoryBookItem("zm3", "مکالمه در فرودگاه", "✈️", Color(0xFF059669), "فیلم کاربردی", "۱۵ دقیقه")
)
