package com.example.myapplication.ui.screens

import android.speech.tts.TextToSpeech
import android.widget.Toast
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.Book
import com.example.myapplication.data.LeitnerManager
import com.example.myapplication.viewmodel.BookViewModel
import java.util.Locale

// Data class for Top Section Tabs (زبانیار، آکادمیک، موضوعی)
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

// Professional 3D Book Poster Item
data class CategoryBookItem(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val badgeText: String,
    val primaryColor: Color,
    val accentColor: Color,
    val category: String,
    val duration: String
)

// SAMPLE SAMPLE DATA DEFINITIONS (PROFESSIONAL BOOK POSTERS)
val simpleStoriesItems = listOf(
    CategoryBookItem("ss1", "داستان‌های بچگانه", "سطح مبتدی", "🧒", Color(0xFFF59E0B), Color(0xFFD97706), "داستان", "۸ بخش"),
    CategoryBookItem("ss2", "داستان‌های مصور صوتی", "مصور و جذاب", "📖", Color(0xFF06B6D4), Color(0xFF0891B2), "داستان", "۱۲ بخش"),
    CategoryBookItem("ss3", "داستان‌های واقعی", "ماجراجویی", "🌄", Color(0xFF6366F1), Color(0xFF4F46E5), "داستان", "۱۰ بخش")
)

val podcastItems = listOf(
    CategoryBookItem("pod1", "پادکست 6 Minute English", "BBC Learning", "🎙️", Color(0xFF2563EB), Color(0xFF1D4ED8), "پادکست", "۱۵ دقیقه"),
    CategoryBookItem("pod2", "پادکست 100-Word Stories", "داستان‌های ۱۰۰ واژه‌ای", "🎧", Color(0xFF059669), Color(0xFF047857), "پادکست", "۲۰ دقیقه"),
    CategoryBookItem("pod3", "پادکست ESL Podcast", "مکالمه روانی", "📻", Color(0xFFD97706), Color(0xFFB45309), "پادکست", "۲۵ دقیقه")
)

val musicItems = listOf(
    CategoryBookItem("m1", "ترانه‌های عاشقانه آکوستیک", "Pop Music", "🎶", Color(0xFFEC4899), Color(0xFFDB2777), "موسیقی", "۴۵ دقیقه"),
    CategoryBookItem("m2", "موزیک با لیریکس انگلیسی", "Sing along", "🎤", Color(0xFF8B5CF6), Color(0xFF7C3AED), "موسیقی", "۳۰ دقیقه"),
    CategoryBookItem("m3", "ترانه‌های انیمیشن‌های دیزنی", "Disney Songs", "✨", Color(0xFF3B82F6), Color(0xFF2563EB), "موسیقی", "۴۰ دقیقه")
)

val movieItems = listOf(
    CategoryBookItem("mov1", "فیلم سکانس‌های کاربردی", "Movie Scenes", "🎥", Color(0xFFEF4444), Color(0xFFDC2626), "فیلم", "۵۰ دقیقه"),
    CategoryBookItem("mov2", "انیمیشن با زیرنویس انگلیسی", "Animations", "🍿", Color(0xFFF59E0B), Color(0xFFD97706), "فیلم", "۱ ساعت"),
    CategoryBookItem("mov3", "سریال‌های کوتاه آموزشی", "TV Series", "📺", Color(0xFF10B981), Color(0xFF059669), "فیلم", "۴۵ دقیقه")
)

// ACADEMIC TAB SAMPLE ITEMS - INTERCHANGE 4TH EDITION (INTRO, 1, 2, 3) MATCHING USER IMAGE
val interchangeItems = listOf(
    CategoryBookItem("int_intro", "Interchange Intro", "Fourth Edition", "📙", Color(0xFFF59E0B), Color(0xFFD97706), "آکادمیک", "مبتدی"),
    CategoryBookItem("int_1", "Interchange 1", "Fourth Edition", "📕", Color(0xFFDC2626), Color(0xFF991B1B), "آکادمیک", "پایه"),
    CategoryBookItem("int_2", "Interchange 2", "Fourth Edition", "📘", Color(0xFF0284C7), Color(0xFF0369A1), "آکادمیک", "متوسط"),
    CategoryBookItem("int_3", "Interchange 3", "Fourth Edition", "📗", Color(0xFF15803D), Color(0xFF166534), "آکادمیک", "پیشرفته")
)

val ieltsItems = listOf(
    CategoryBookItem("ielts1", "IELTS Cambridge 18", "تست‌های آیلتس", "🎓", Color(0xFF1D4ED8), Color(0xFF1E40AF), "آیلتس", "آزمونی"),
    CategoryBookItem("ielts2", "IELTS Trainer 2", "راهنمای آیلتس", "📘", Color(0xFF0369A1), Color(0xFF0284C7), "آیلتس", "آزمونی"),
    CategoryBookItem("ielts3", "IELTS Speaking Success", "مکالمه آیلتس", "🗣️", Color(0xFF15803D), Color(0xFF166534), "آیلتس", "آزمونی")
)

val toeflItems = listOf(
    CategoryBookItem("tof1", "Official TOEFL iBT", "کتاب رسمی تافل", "🏛️", Color(0xFF7E22CE), Color(0xFF6B21A8), "تافل", "آزمونی"),
    CategoryBookItem("tof2", "Barron's TOEFL iBT", "راهنمای بارونز", "📚", Color(0xFFB45309), Color(0xFF92400E), "تافل", "آزمونی")
)

val termicItems = listOf(
    CategoryBookItem("term1", "Interchange Intro", "سطح مبتدی", "📘", Color(0xFF0284C7), Color(0xFF0369A1), "ترمیک", "دانشگاهی"),
    CategoryBookItem("term2", "Interchange Level 1", "سطح متوسط", "📗", Color(0xFF059669), Color(0xFF047857), "ترمیک", "دانشگاهی"),
    CategoryBookItem("term3", "American English File 1", "ویرایش سوم", "📙", Color(0xFFD97706), Color(0xFFB45309), "ترمیک", "دانشگاهی")
)

val grammarItems = listOf(
    CategoryBookItem("gram1", "Basic Grammar in Use", "گرامر پایه", "✍️", Color(0xFF2563EB), Color(0xFF1D4ED8), "گرامر", "آموزشی"),
    CategoryBookItem("gram2", "English Grammar in Use", "سطح متوسط", "📖", Color(0xFF059669), Color(0xFF047857), "گرامر", "آموزشی"),
    CategoryBookItem("gram3", "Advanced Grammar in Use", "سطح پیشرفته", "🎓", Color(0xFF7C3AED), Color(0xFF6D28D9), "گرامر", "آموزشی")
)

// TOPICS TAB SAMPLE ITEMS MATCHING SCREENSHOT 1 (عکس ۰۱)
val animationTopicItems = listOf(
    CategoryBookItem("anim1", "مورچه‌ای به نام زی 🐜", "Antz", "🐜", Color(0xFFB45309), Color(0xFF92400E), "انیمیشن", "۱ ساعت"),
    CategoryBookItem("anim2", "پرندگان خشمگین 🐦", "Angry Birds", "😡", Color(0xFFDC2626), Color(0xFFB91C1C), "انیمیشن", "۱.۵ ساعت"),
    CategoryBookItem("anim3", "دوزیشتان 🐸", "Amphibia", "🐸", Color(0xFF15803D), Color(0xFF166534), "انیمیشن", "۴۵ دقیقه")
)

val movieTopicItems = listOf(
    CategoryBookItem("movt1", "بازی مرکب 🦑", "Squid Game", "🦑", Color(0xFF991B1B), Color(0xFF7F1D1D), "فیلم", "سریال"),
    CategoryBookItem("movt2", "هیولایی فرا می‌خواند 👹", "A Monster Calls", "👹", Color(0xFF374151), Color(0xFF1F2937), "فیلم", "سینمایی"),
    CategoryBookItem("movt3", "خانه پدر 🥊", "Daddy's Home", "🥊", Color(0xFF1E40AF), Color(0xFF1E3A8A), "فیلم", "کمدی")
)

val musicTopicItems = listOf(
    CategoryBookItem("must1", "فرانک سیناترا 🎩", "Frank Sinatra", "🎩", Color(0xFF1F2937), Color(0xFF111827), "موسیقی", "آلبوم"),
    CategoryBookItem("must2", "جیمز آرتور 🎸", "James Arthur", "🎸", Color(0xFF4B5563), Color(0xFF374151), "موسیقی", "تک‌آهنگ"),
    CategoryBookItem("must3", "لئونارد کوهن 🎙️", "Leonard Cohen", "🎙️", Color(0xFF1E3A8A), Color(0xFF172554), "موسیقی", "کلاسیک")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onBookClick: (String) -> Unit,
    viewModel: BookViewModel = viewModel()
) {
    // Top Tab Selected State (Zaban Yar, Academic, Topics)
    var selectedTopTabId by remember { mutableStateOf("zabanyar") }

    // Bottom Navigation Selected State (Home, Explore, Leitner, Chat)
    var selectedBottomNavId by remember { mutableStateOf("home") }

    val topTabs = listOf(
        TopTabItem("zabanyar", "زبانیار", Icons.Default.School, Color(0xFF2563EB)),
        TopTabItem("academic", "آکادمیک", Icons.Default.MenuBook, Color(0xFF059669)),
        TopTabItem("topics", "موضوعی", Icons.Default.OndemandVideo, Color(0xFFD97706))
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
                // Top Tab Selector Bar (زبانیار، آکادمیک، موضوعی)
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

                "explore" -> ExploreScreen(books = books, onBookClick = onBookClick)
                "leitner" -> LeitnerBoxScreen()
                "chat" -> ChatPlaceholder()
            }
        }
    }
}

// LIVE EXPLORE & SEARCH SCREEN
@Composable
fun ExploreScreen(
    books: List<Book>,
    onBookClick: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val allCategoryItems = remember {
        simpleStoriesItems + podcastItems + musicItems + movieItems +
                interchangeItems + ieltsItems + toeflItems + termicItems + grammarItems +
                animationTopicItems + movieTopicItems + musicTopicItems
    }

    val filteredItems = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            allCategoryItems
        } else {
            allCategoryItems.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                        it.subtitle.contains(searchQuery, ignoreCase = true) ||
                        it.category.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "کاوش و جستجوی پیشرفته 🔍",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
        )
        Text(
            text = "جستجوی زنده بین تمام کتاب‌ها، پادکست‌ها، فیلم‌ها و دوره‌ها.",
            fontSize = 12.sp,
            color = Color(0xFF64748B)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Search Input Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("جستجوی نام کتاب، موضوع یا دوره...", fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF2563EB)) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = null)
                    }
                }
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )

        Spacer(modifier = Modifier.height(18.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 30.dp)
        ) {
            // Main Active Courses Match
            items(books) { book ->
                if (searchQuery.isBlank() || book.title.contains(searchQuery, ignoreCase = true)) {
                    ProfessionalMainCourseCard(book = book, onClick = { onBookClick(book.id) })
                }
            }

            // Category Book Items
            items(filteredItems) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, shape = RoundedCornerShape(16.dp))
                        .clickable { if (books.isNotEmpty()) onBookClick(books.first().id) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(item.primaryColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = item.badgeText, fontSize = 28.sp)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = item.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                            Text(text = "${item.subtitle} • ${item.category}", fontSize = 12.sp, color = Color(0xFF64748B))
                        }
                        Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFEFF6FF)) {
                            Text(text = item.duration, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2563EB), modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                }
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
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
        )
        Text(
            text = "کلماتی که حین خواندن دروس لمس و ثبت کردید را مرور کنید.",
            fontSize = 13.sp,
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
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else Color(0xFF1E293B)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "$count کلمه",
                            fontSize = 12.sp,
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
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "حین خواندن دروس، با لمس کلمات و زدن دکمه «ثبت در لایتنر» کلمات جدید را اینجا مرور کنید.",
                        fontSize = 13.sp,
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
                                fontSize = 12.sp,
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
                        Text(text = activeWord.word, fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "${activeWord.phonetic} • ${activeWord.type}", fontSize = 14.sp, color = Color(0xFF2563EB))

                        Spacer(modifier = Modifier.height(20.dp))

                        if (!isCardFlipped) {
                            Text(
                                text = "💡 (برای مشاهده معنی لمس کنید)",
                                fontSize = 13.sp,
                                color = Color(0xFF94A3B8)
                            )
                        } else {
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(text = "معنی فارسی:", fontSize = 12.sp, color = Color.Gray)
                            Text(text = activeWord.meaningPersian, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(text = activeWord.exampleEn, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1E293B))
                            Text(text = activeWord.exampleFa, fontSize = 12.sp, color = Color(0xFF64748B))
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
                                Text("بلد نبودم ❌", color = Color.Red, fontSize = 14.sp, fontWeight = FontWeight.Bold)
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
                                Text("بلد بودم ✅", fontSize = 14.sp, fontWeight = FontWeight.Bold)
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

// MAIN HOME CONTENT WITH REORGANIZED TABS & PROFESSIONAL BOOK CARDS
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
                // 1. ZabanYar Categories (داستان ساده، پادکست، موسیقی، فیلم)
                item {
                    ProfessionalBookCarouselSection(
                        title = "داستان‌های ساده 📖",
                        items = simpleStoriesItems,
                        onItemClick = { if (books.isNotEmpty()) onBookClick(books.first().id) }
                    )
                }

                item {
                    ProfessionalBookCarouselSection(
                        title = "پادکست‌ها 🎙️",
                        items = podcastItems,
                        onItemClick = { if (books.isNotEmpty()) onBookClick(books.first().id) }
                    )
                }

                item {
                    ProfessionalBookCarouselSection(
                        title = "موسیقی و ترانه‌ها 🎵",
                        items = musicItems,
                        onItemClick = { if (books.isNotEmpty()) onBookClick(books.first().id) }
                    )
                }

                item {
                    ProfessionalBookCarouselSection(
                        title = "فیلم و انیمیشن 🎬",
                        items = movieItems,
                        onItemClick = { if (books.isNotEmpty()) onBookClick(books.first().id) }
                    )
                }

                // Main Courses List (English for Life)
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "دوره اصلی مکالمه انگلیسی",
                            fontSize = 19.sp,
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
                                ProfessionalMainCourseCard(book = book, onClick = { onBookClick(book.id) })
                            }
                        }
                    }
                }
            }

            "academic" -> {
                // 2. Academic Section (آکادمیک: آیلتس، تافل، ترمیک، گرامر)
                item {
                    ProfessionalBookCarouselSection(
                        title = "مجموعه کتاب‌های Interchange (ویرایش چهارم) 📘",
                        items = interchangeItems,
                        onItemClick = { if (books.isNotEmpty()) onBookClick(books.first().id) }
                    )
                }

                item {
                    ProfessionalBookCarouselSection(
                        title = "آزمون آیلتس (IELTS) 🎓",
                        items = ieltsItems,
                        onItemClick = { if (books.isNotEmpty()) onBookClick(books.first().id) }
                    )
                }

                item {
                    ProfessionalBookCarouselSection(
                        title = "آزمون تافل (TOEFL) 🏛️",
                        items = toeflItems,
                        onItemClick = { if (books.isNotEmpty()) onBookClick(books.first().id) }
                    )
                }

                item {
                    ProfessionalBookCarouselSection(
                        title = "کتاب‌های گرامر (Grammar in Use) ✍️",
                        items = grammarItems,
                        onItemClick = { if (books.isNotEmpty()) onBookClick(books.first().id) }
                    )
                }
            }

            "topics" -> {
                // 3. Topics Section (موضوعی: اهداف عکس ۱ + انیمیشن/فیلم عکس ۲)
                item {
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Text(
                            text = "دسته‌بندی‌های موضوعی (بر اساس هدف شما) 🎯",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        GoalCategoriesGrid()
                    }
                }

                item {
                    ProfessionalBookCarouselSection(
                        title = "انیمیشن‌ها 🐜",
                        items = animationTopicItems,
                        onItemClick = { if (books.isNotEmpty()) onBookClick(books.first().id) }
                    )
                }

                item {
                    ProfessionalBookCarouselSection(
                        title = "فیلم‌ها و سریال‌ها 🎥",
                        items = movieTopicItems,
                        onItemClick = { if (books.isNotEmpty()) onBookClick(books.first().id) }
                    )
                }

                item {
                    ProfessionalBookCarouselSection(
                        title = "موسیقی و خوانندگان 🎶",
                        items = musicTopicItems,
                        onItemClick = { if (books.isNotEmpty()) onBookClick(books.first().id) }
                    )
                }
            }
        }
    }
}

// GOAL CATEGORIES GRID
@Composable
fun GoalCategoriesGrid() {
    val goals = listOf(
        Triple("Travel ✈️", "سفر و گردشگری", Color(0xFFEFF6FF)),
        Triple("Work 💼", "کسب و کار و شغل", Color(0xFFFEF3C7)),
        Triple("Study 🎓", "تحصیلات دانشگاهی", Color(0xFFECFDF5)),
        Triple("Immigration 🏠", "مهاجرت و زندگی", Color(0xFFF3E8FF)),
        Triple("Social 👥", "روابط اجتماعی", Color(0xFFE0F2FE)),
        Triple("Business 📈", "تجارت و سرمایه", Color(0xFFFCE7F3)),
        Triple("Exam Prep 📝", "آمادگی آزمون‌ها", Color(0xFFFFF7ED)),
        Triple("Culture 🌐", "فرهنگ و زبان", Color(0xFFF0FDF4)),
        Triple("Personal Growth 💗", "رشد فردی", Color(0xFFFDF2F8)),
        Triple("Academic Research 🔬", "پژوهش‌های علمی", Color(0xFFF1F5F9))
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        for (i in goals.indices step 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GoalCard(item = goals[i], modifier = Modifier.weight(1f))
                if (i + 1 < goals.size) {
                    GoalCard(item = goals[i + 1], modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun GoalCard(
    item: Triple<String, String, Color>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(72.dp)
            .shadow(4.dp, shape = RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = item.third)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = item.first, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = item.second, fontSize = 11.sp, color = Color(0xFF64748B))
            }
        }
    }
}

// PROFESSIONAL BOOK CAROUSEL SECTION
@Composable
fun ProfessionalBookCarouselSection(
    title: String,
    items: List<CategoryBookItem>,
    onItemClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A),
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(items) { item ->
                ProfessionalBookCard(item = item, onClick = onItemClick)
            }
        }
    }
}

// REALISTIC PROFESSIONAL BOOK COVER CARD (NO MORE PLAIN ICON FRAMES)
@Composable
fun ProfessionalBookCard(
    item: CategoryBookItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(155.dp)
            .padding(vertical = 4.dp)
            .shadow(10.dp, shape = RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Realistic 3D Book Cover Canvas with Gradient & Spine Effect
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(135.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(item.primaryColor, item.accentColor)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Book Spine Simulation Stripe on the Left
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(10.dp)
                        .background(Color.Black.copy(alpha = 0.25f))
                        .align(Alignment.CenterStart)
                )

                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = item.badgeText, fontSize = 38.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color.Black.copy(alpha = 0.35f)
                    ) {
                        Text(
                            text = item.duration,
                            fontSize = 10.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = item.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A),
                textAlign = TextAlign.Center,
                maxLines = 2,
                lineHeight = 18.sp,
                overflow = TextOverflow.Ellipsis
            )
            if (item.subtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = item.subtitle,
                    fontSize = 11.sp,
                    color = Color(0xFF64748B),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// PROFESSIONAL MAIN COURSE CARD
@Composable
fun ProfessionalMainCourseCard(
    book: Book,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, shape = RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF2563EB), Color(0xFF1D4ED8))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = book.coverEmoji, fontSize = 36.sp)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = book.title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                Spacer(modifier = Modifier.height(3.dp))
                Text(text = book.author, fontSize = 13.sp, color = Color(0xFF64748B))
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFE0F2FE)) {
                        Text(text = book.level, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0369A1), modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                    Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFDCFCE7)) {
                        Text(text = "${book.chapters.size} فصل", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D), modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                }
            }
            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFF94A3B8))
        }
    }
}

@Composable
fun ChatPlaceholder() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(54.dp), tint = Color(0xFFD97706))
            Spacer(modifier = Modifier.height(14.dp))
            Text("تالار گفت‌وگو و تمرین مکالمه", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}
