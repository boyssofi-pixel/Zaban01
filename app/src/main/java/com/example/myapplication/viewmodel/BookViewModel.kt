package com.example.myapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.Book
import com.example.myapplication.data.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BookViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BookRepository(application)

    private val _books = MutableStateFlow<List<Book>>(repository.getBooks())
    val booksState: StateFlow<List<Book>> = _books

    val books: List<Book> get() = _books.value

    fun getBook(id: String): Book? = repository.getBookById(id)

    fun refreshCatalog(remoteUrl: String? = null) {
        viewModelScope.launch {
            if (remoteUrl != null) {
                repository.syncRemoteCatalog(remoteUrl)
            }
            _books.value = repository.getBooks()
        }
    }
}
