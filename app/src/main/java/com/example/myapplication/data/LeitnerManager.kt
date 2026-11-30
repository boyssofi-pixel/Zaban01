package com.example.myapplication.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.nio.charset.StandardCharsets

data class LeitnerWord(
    val id: String = java.util.UUID.randomUUID().toString(),
    val word: String,
    val phonetic: String,
    val type: String,
    val meaningPersian: String,
    val definitionEn: String,
    val exampleEn: String,
    val exampleFa: String,
    var boxIndex: Int = 1, // 1 to 5
    val addedTimeMs: Long = System.currentTimeMillis(),
    var lastReviewedMs: Long = System.currentTimeMillis()
)

class LeitnerManager(private val context: Context) {
    private val gson = Gson()
    private val file = File(context.filesDir, "leitner_words.json")

    fun getWords(): List<LeitnerWord> {
        if (!file.exists() || file.length() == 0L) return emptyList()
        return try {
            val json = file.readText(StandardCharsets.UTF_8)
            val type = object : TypeToken<List<LeitnerWord>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun addWord(word: LeitnerWord): Boolean {
        val currentList = getWords().toMutableList()
        if (currentList.any { it.word.equals(word.word, ignoreCase = true) }) {
            return false // Word already in Leitner
        }
        currentList.add(0, word)
        saveWords(currentList)
        return true
    }

    fun updateWordBox(wordId: String, isCorrect: Boolean) {
        val currentList = getWords().toMutableList()
        val index = currentList.indexOfFirst { it.id == wordId }
        if (index != -1) {
            val word = currentList[index]
            if (isCorrect) {
                word.boxIndex = (word.boxIndex + 1).coerceAtMost(5)
            } else {
                word.boxIndex = 1 // Reset to Box 1 on mistake
            }
            word.lastReviewedMs = System.currentTimeMillis()
            saveWords(currentList)
        }
    }

    fun deleteWord(wordId: String) {
        val currentList = getWords().toMutableList()
        currentList.removeAll { it.id == wordId }
        saveWords(currentList)
    }

    private fun saveWords(words: List<LeitnerWord>) {
        try {
            val json = gson.toJson(words)
            file.writeText(json, StandardCharsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
