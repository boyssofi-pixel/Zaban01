package com.example.myapplication.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

class AudioDownloadManager(private val context: Context) {

    private val client = OkHttpClient()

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

    fun isChapterDownloaded(chapterId: String): Boolean {
        return getLocalAudioFile(chapterId) != null
    }

    suspend fun downloadChapterAudio(
        chapterId: String,
        audioUrl: String,
        onProgress: (Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val destinationFile = File(getAudioDirectory(), "chapter_$chapterId.mp3")

            // If already downloaded, return file
            if (destinationFile.exists() && destinationFile.length() > 0) {
                onProgress(1.0f)
                return@withContext Result.success(destinationFile)
            }

            val request = Request.Builder()
                .url(audioUrl)
                .header("User-Agent", "ZabanYar-Android-App")
                .build()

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

            // Rename temp to destination
            if (tempFile.exists()) {
                if (destinationFile.exists()) destinationFile.delete()
                tempFile.renameTo(destinationFile)
            }

            withContext(Dispatchers.Main) {
                onProgress(1.0f)
            }

            Result.success(destinationFile)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    fun deleteDownloadedAudio(chapterId: String): Boolean {
        val file = getLocalAudioFile(chapterId)
        return file?.delete() ?: false
    }
}
