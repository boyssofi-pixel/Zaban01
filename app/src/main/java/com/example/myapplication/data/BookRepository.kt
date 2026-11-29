package com.example.myapplication.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.nio.charset.StandardCharsets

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
                    onlineCatalogFile.readText(StandardCharsets.UTF_8)
                } else {
                    ctx.assets.open("books_catalog.json").bufferedReader(StandardCharsets.UTF_8).use { it.readText() }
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
        return readAssetBooks()
    }

    private fun readAssetBooks(): List<Book> {
        context?.let { ctx ->
            try {
                val jsonString = ctx.assets.open("books_catalog.json").bufferedReader(StandardCharsets.UTF_8).use { it.readText() }
                val listType = object : TypeToken<List<Book>>() {}.type
                val parsedBooks: List<Book>? = gson.fromJson(jsonString, listType)
                if (!parsedBooks.isNullOrEmpty()) {
                    return parsedBooks
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return emptyList()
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
                        file.writeText(bodyString, StandardCharsets.UTF_8)
                        return@withContext true
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return@withContext false
    }
}
