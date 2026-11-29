package com.example.myapplication.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File

data class Chapter(
    val id: String,
    val title: String,
    val titlePersian: String,
    val content: String,
    val contentPersian: String = "",
    val audioUrl: String, // Online MP3 URL for streaming/downloading
    val assetAudioPath: String? = null, // Asset fallback
    val audioDuration: String
)

data class Book(
    val id: String,
    val title: String,
    val author: String,
    val description: String,
    val coverEmoji: String,
    val level: String,
    val category: String,
    val totalTime: String,
    val chapters: List<Chapter>
)

class BookRepository(private val context: Context? = null) {

    private val gson = Gson()
    private val httpClient = OkHttpClient()

    fun getBooks(): List<Book> {
        context?.let { ctx ->
            try {
                val onlineCatalogFile = File(ctx.filesDir, "books_catalog_online.json")
                val jsonString = if (onlineCatalogFile.exists() && onlineCatalogFile.length() > 0) {
                    onlineCatalogFile.readText()
                } else {
                    ctx.assets.open("books_catalog.json").bufferedReader().use { it.readText() }
                }

                val listType = object : TypeToken<List<Book>>() {}.type
                val parsedBooks: List<Book>? = gson.fromJson(jsonString, listType)
                if (!parsedBooks.isNullOrEmpty()) {
                    return parsedBooks
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return defaultFallbackBooks
    }

    fun getBookById(id: String): Book? = getBooks().find { it.id == id }

    suspend fun syncRemoteCatalog(catalogUrl: String): Boolean = withContext(Dispatchers.IO) {
        val ctx = context ?: return@withContext false
        try {
            val request = Request.Builder().url(catalogUrl).build()
            val response = httpClient.newCall(request).execute()
            if (response.isSuccessful) {
                val bodyString = response.body?.string()
                if (!bodyString.isNullOrBlank()) {
                    val listType = object : TypeToken<List<Book>>() {}.type
                    val parsedBooks: List<Book>? = gson.fromJson(bodyString, listType)
                    if (!parsedBooks.isNullOrEmpty()) {
                        val file = File(ctx.filesDir, "books_catalog_online.json")
                        file.writeText(bodyString)
                        return@withContext true
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return@withContext false
    }

    private val defaultFallbackBooks = listOf(
        Book(
            id = "efl_beginner",
            title = "English for Life - Beginner & Personal Info",
            author = "Oxford English Series (Tom Hutchinson)",
            description = "مجموعه دروس مکالمه سطح مبتدی شامل معرفی خود، اطلاعات شخصی، سفارش در کافه و آدرس پرسیدن در شهر.",
            coverEmoji = "☕",
            level = "مبتدی (A1)",
            category = "مکالمه ابتدایی",
            totalTime = "۵ دقیقه",
            chapters = listOf(
                Chapter(
                    id = "tr_1_06",
                    title = "Track 1-06: Where are you from? & Personal Details",
                    titlePersian = "فصل اول: معرفی خود، کشور و اطلاعات شخصی",
                    content = "Hello! What is your name? My name is Sarah. Where are you from, Sarah? I am from London, in England. What is your address and phone number? My address is 12 Park Road, and my phone number is 07700 900123. Thank you very much! You are welcome.",
                    contentPersian = "سلام! اسم شما چیست؟ اسم من ساراست. اهل کجا هستید سارا؟ من اهل لندن در انگلستان هستم. آدرس و شماره تلفن شما چیست؟ آدرس من خیابان پارک شماره ۱۲ است و شماره تلفنم ۰۷۷۰۰۹۰۰۱۲۳ است. بسیار متشکرم! خواهش می‌کنم.",
                    audioUrl = "https://raw.githubusercontent.com/zaban-yar/audio-content/main/track_1_06.mp3",
                    assetAudioPath = "audio/track_1_06.mp3",
                    audioDuration = "1:15"
                ),
                Chapter(
                    id = "tr_1_52",
                    title = "Track 1-52: At the Café & Ordering Drinks",
                    titlePersian = "فصل دوم: سفارش قهوه و ساندویچ در کافه",
                    content = "Good morning. Can I help you? Yes, please. Can I have a cup of coffee and a cheese sandwich? Sure. Would you like anything else with that? No, thank you. How much is that altogether? That is four pounds and fifty pence, please. Here you go. Have a nice day!",
                    contentPersian = "صبح بخیر. چطور می‌توانم کمکتان کنم؟ بله لطفا. می‌توانم یک فنجان قهوه و یک ساندویچ پنیر داشته باشم؟ حتماً. آیا چیز دیگری همراه آن می‌خواهید؟ خیر ممنون. کلاً چقدر می‌شود؟ می‌شود چهار پوند و پنجاه پنس، لطفا. بفرمایید. روز خوبی داشته باشید!",
                    audioUrl = "https://raw.githubusercontent.com/zaban-yar/audio-content/main/track_1_52.mp3",
                    assetAudioPath = "audio/track_1_52.mp3",
                    audioDuration = "1:06"
                ),
                Chapter(
                    id = "tr_1_79",
                    title = "Track 1-79: Asking for Directions in Town",
                    titlePersian = "فصل سوم: پرسیدن آدرس سوپرمارکت و بانک",
                    content = "Excuse me, where is the supermarket? It is straight ahead, next to the bank and opposite the train station. Thank you very much for your help! You are welcome. Have a good day!",
                    contentPersian = "ببخشید، سوپرمارکت کجاست؟ مستقیم روبرو است، کنار بانک و روبروی ایستگاه قطار. بسیار از کمکتان متشکرم! خواهش می‌کنم. روز خوبی داشته باشید!",
                    audioUrl = "https://raw.githubusercontent.com/zaban-yar/audio-content/main/track_1_79.mp3",
                    assetAudioPath = "audio/track_1_79.mp3",
                    audioDuration = "0:24"
                )
            )
        ),
        Book(
            id = "efl_elementary",
            title = "English for Life - Elementary Routines",
            author = "Oxford English Series (Tom Hutchinson)",
            description = "دروس کاربردی سطح مقدماتی درباره برنامه کار روزانه، ساعت، زمان‌بندی و آدرس‌دهی در شهر.",
            coverEmoji = "✈️",
            level = "مقدماتی (A2)",
            category = "روتین روزانه و سفر",
            totalTime = "۶ دقیقه",
            chapters = listOf(
                Chapter(
                    id = "tr_2_06",
                    title = "Track 2-06: Daily Routine & Morning Schedule",
                    titlePersian = "فصل اول: روتین روزانه و برنامه‌ریزی صبحگاه",
                    content = "What time do you usually get up in the morning? I get up at seven o'clock, have breakfast with my family, and go to work at eight. When do you finish work? I finish work at five in the afternoon and go home. That is a nice daily schedule!",
                    contentPersian = "معمولاً صبح‌ها چه ساعتی بیدار می‌شوید؟ من ساعت هفت بیدار می‌شوم، با خانواده‌ام صبحانه می‌خورم و ساعت هشت به سر کار می‌روم. چه زمانی کارتان تمام می‌شود؟ ساعت پنج بعد از ظهر کارم تمام می‌شود و به خانه می‌روم. برنامه روزانه خوبی است!",
                    audioUrl = "https://raw.githubusercontent.com/zaban-yar/audio-content/main/track_2_06.mp3",
                    assetAudioPath = "audio/track_2_06.mp3",
                    audioDuration = "0:33"
                ),
                Chapter(
                    id = "tr_2_17",
                    title = "Track 2-17: Getting Around & City Transportation",
                    titlePersian = "فصل دوم: حمل و نقل شهری و رفتن به ایستگاه اتوبوس",
                    content = "Excuse me, how do I get to the bus station from here? Go straight on down this road, then turn right at the traffic lights. The bus station is on your left, past the post office. Is it far from here? No, it is only a five-minute walk.",
                    contentPersian = "ببخشید، چطور می‌توانم از اینجا به ایستگاه اتوبوس بروم؟ این جاده را مستقیم بروید، سپس در چراغ راهنمایی به راست بپیچید. ایستگاه اتوبوس سمت چپ شما، بعد از اداره پست است. آیا از اینجا دور است؟ خیر، فقط پنج دقیقه پیاده‌روی است.",
                    audioUrl = "https://raw.githubusercontent.com/zaban-yar/audio-content/main/track_2_17.mp3",
                    assetAudioPath = "audio/track_2_17.mp3",
                    audioDuration = "0:59"
                )
            )
        ),
        Book(
            id = "efl_pre_int",
            title = "English for Life - Pre-Intermediate Master Class",
            author = "Oxford Language Institute",
            description = "درک شنیداری و مکالمه سطح فرامتوسط درباره اوقات فراغت، ورزش و سرگرمی‌های روزمره.",
            coverEmoji = "🎓",
            level = "فرامتوسط (B1)",
            category = "اوقات فراغت و سرگرمی",
            totalTime = "۴ دقیقه",
            chapters = listOf(
                Chapter(
                    id = "tr_cd4_4",
                    title = "Extract from CD 4 - Track 4: Free Time, Hobbies & Sports",
                    titlePersian = "فصل اول: سرگرمی‌ها، ورزش و اوقات فراغت",
                    content = "What do you like doing in your free time? I love listening to music, reading books, and spending time with my friends. Do you play any sports on weekends? Yes, I play football with my team every Saturday morning and go swimming on Sundays. It helps me stay healthy and relaxed!",
                    contentPersian = "در اوقات فراغت خود چه کاری دوست دارید انجام دهید؟ من عاشق گوش دادن به موسیقی، خواندن کتاب و گذراندن وقت با دوستانم هستم. آیا در آخر هفته‌ها ورزشی انجام می‌دهید؟ بله، من هر شنبه صبح با تیمم فوتبال بازی می‌کنم و یکشنبه‌ها به شنا می‌روم. این کار به من کمک می‌کند سالم و شاداب بمانم!",
                    audioUrl = "https://raw.githubusercontent.com/zaban-yar/audio-content/main/track_cd4_4.mp3",
                    assetAudioPath = "audio/track_cd4_4.mp3",
                    audioDuration = "1:05"
                )
            )
        )
    )
}
