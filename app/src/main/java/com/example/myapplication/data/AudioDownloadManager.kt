package com.example.myapplication.data

import android.content.Context
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

data class ChapterDetails(
    val title: String? = null,
    val titlePersian: String? = null,
    val content: String? = null,
    val contentPersian: String? = null,
    val audioDuration: String? = null
)

class AudioDownloadManager(private val context: Context) {

    private val client = OkHttpClient()
    private val gson = Gson()

    private fun getAudioDirectory(): File {
        val dir = File(context.filesDir, "audio_downloads")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun getLocalAudioFile(chapterId: String): File? {
        val file = File(getAudioDirectory(), "chapter_$chapterId.mp3")
        return if (file.exists() && file.length() > 0) file else null
    }

    fun getLocalJsonFile(chapterId: String): File? {
        val file = File(getAudioDirectory(), "chapter_$chapterId.json")
        return if (file.exists() && file.length() > 0) file else null
    }

    fun isChapterDownloaded(chapterId: String): Boolean {
        return getLocalAudioFile(chapterId) != null
    }

    fun getChapterDetails(chapterId: String, assetPath: String? = null): ChapterDetails? {
        try {
            // 1. Try local downloaded JSON
            val localJsonFile = getLocalJsonFile(chapterId)
            if (localJsonFile != null) {
                val jsonString = localJsonFile.readText()
                return gson.fromJson(jsonString, ChapterDetails::class.java)
            }

            // 2. Try asset JSON
            if (assetPath != null) {
                val jsonAssetPath = assetPath.replace(".mp3", ".json")
                val jsonString = context.assets.open(jsonAssetPath).bufferedReader().use { it.readText() }
                return gson.fromJson(jsonString, ChapterDetails::class.java)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }

    suspend fun downloadChapterAudioAndText(
        chapterId: String,
        audioUrl: String,
        jsonUrl: String,
        onProgress: (Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val destinationAudioFile = File(getAudioDirectory(), "chapter_$chapterId.mp3")
            val destinationJsonFile = File(getAudioDirectory(), "chapter_$chapterId.json")

            // 1. Download JSON details file
            try {
                val jsonRequest = Request.Builder().url(jsonUrl).header("User-Agent", "ZabanYar-Android-App").build()
                val jsonResponse = client.newCall(jsonRequest).execute()
                if (jsonResponse.isSuccessful) {
                    val jsonBody = jsonResponse.body?.string()
                    if (!jsonBody.isNullOrBlank()) {
                        destinationJsonFile.writeText(jsonBody)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            // 2. Download MP3 Audio File with progress
            val request = Request.Builder().url(audioUrl).header("User-Agent", "ZabanYar-Android-App").build()
            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("خطا در برقراری ارتباط با سرور: کد ${response.code}"))
            }

            val body = response.body ?: return@withContext Result.failure(Exception("فایل صوتی یافت نشد."))
            val contentLength = body.contentLength()

            val tempFile = File(getAudioDirectory(), "temp_$chapterId.tmp")
            body.byteStream().use { inputStream ->
                FileOutputStream(tempFile).use { outputStream ->
                    val buffer = ByteArray(8192)
                    var bytesRead: Int
                    var totalBytesRead = 0L

                    while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                        outputStream.write(buffer, 0, bytesRead)
                        totalBytesRead += bytesRead
                        if (contentLength > 0) {
                            val progress = totalBytesRead.toFloat() / contentLength.toFloat()
                            withContext(Dispatchers.Main) {
                                onProgress(progress.coerceIn(0f, 1f))
                            }
                        }
                    }
                    outputStream.flush()
                }
            }

            if (tempFile.exists()) {
                if (destinationAudioFile.exists()) destinationAudioFile.delete()
                tempFile.renameTo(destinationAudioFile)
            }

            withContext(Dispatchers.Main) {
                onProgress(1.0f)
            }

            Result.success(destinationAudioFile)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    fun deleteDownloadedAudio(chapterId: String): Boolean {
        val audioFile = getLocalAudioFile(chapterId)
        val jsonFile = getLocalJsonFile(chapterId)
        jsonFile?.delete()
        return audioFile?.delete() ?: false
    }
}
