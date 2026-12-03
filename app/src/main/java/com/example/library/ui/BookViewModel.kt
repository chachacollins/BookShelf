package com.example.library.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.library.data.Book
import com.example.library.data.BookDatabaseHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Calendar

data class BookUiState(
    val books: List<Book> = emptyList(),
    val searchQuery: String = "",
    val totalBookCount: Int = 0,
    val isAddEditDialogVisible: Boolean = false,
    val editingBook: Book? = null,
    val titleInput: String = "",
    val authorInput: String = "",
    val yearInput: String = "",
    val availableInput: Boolean = true,
    val titleError: String? = null,
    val authorError: String? = null,
    val yearError: String? = null,
    val bookToDelete: Book? = null
)

class BookViewModel(application: Application) : AndroidViewModel(application) {

    private val dbHelper = BookDatabaseHelper(application)

    private val _uiState = MutableStateFlow(BookUiState())
    val uiState: StateFlow<BookUiState> = _uiState.asStateFlow()

    init {
        loadBooks()
    }

    fun loadBooks() {
        val query = _uiState.value.searchQuery.trim()
        val books = if (query.isEmpty()) {
            dbHelper.getAllBooks()
        } else {
            dbHelper.searchBooksByTitle(query)
        }
        val totalCount = dbHelper.getTotalBookCount()
        _uiState.update {
            it.copy(
                books = books,
                totalBookCount = totalCount
            )
        }
    }

    fun onSearchQueryChanged(newQuery: String) {
        _uiState.update { it.copy(searchQuery = newQuery) }
        loadBooks()
    }

    fun onOpenAddDialog() {
        _uiState.update {
            it.copy(
                isAddEditDialogVisible = true,
                editingBook = null,
                titleInput = "",
                authorInput = "",
                yearInput = "",
                availableInput = true,
                titleError = null,
                authorError = null,
                yearError = null
            )
        }
    }

    fun onOpenEditDialog(book: Book) {
        _uiState.update {
            it.copy(
                isAddEditDialogVisible = true,
                editingBook = book,
                titleInput = book.title,
                authorInput = book.author,
                yearInput = book.yearPublished.toString(),
                availableInput = book.available,
                titleError = null,
                authorError = null,
                yearError = null
            )
        }
    }

    fun onDismissAddEditDialog() {
        _uiState.update {
            it.copy(
                isAddEditDialogVisible = false,
                editingBook = null,
                titleError = null,
                authorError = null,
                yearError = null
            )
        }
    }

    fun onTitleInputChanged(title: String) {
        _uiState.update { it.copy(titleInput = title, titleError = null) }
    }

    fun onAuthorInputChanged(author: String) {
        _uiState.update { it.copy(authorInput = author, authorError = null) }
    }

    fun onYearInputChanged(year: String) {
        _uiState.update { it.copy(yearInput = year, yearError = null) }
    }

    fun onAvailableInputChanged(available: Boolean) {
        _uiState.update { it.copy(availableInput = available) }
    }

    fun onSaveBook() {
        val title = _uiState.value.titleInput.trim()
        val author = _uiState.value.authorInput.trim()
        val yearStr = _uiState.value.yearInput.trim()

        var isValid = true
        var titleError: String? = null
        var authorError: String? = null
        var yearError: String? = null

        if (title.isEmpty()) {
            titleError = "Title cannot be empty"
            isValid = false
        }

        if (author.isEmpty()) {
            authorError = "Author cannot be empty"
            isValid = false
        }

        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        if (yearStr.isEmpty()) {
            yearError = "Publication year is required"
            isValid = false
        } else {
            val yearInt = yearStr.toIntOrNull()
            if (yearInt == null) {
                yearError = "Enter a valid year"
                isValid = false
            } else if (yearInt !in 1000..currentYear) {
                yearError = "Publication year must be between 1000 & $currentYear"
                isValid = false
            }
        }

        if (!isValid) {
            _uiState.update {
                it.copy(
                    titleError = titleError,
                    authorError = authorError,
                    yearError = yearError
                )
            }
            return
        }

        val yearInt = yearStr.toInt()
        val editingBook = _uiState.value.editingBook
        if (editingBook == null) {
            val newBook = Book(
                title = title,
                author = author,
                yearPublished = yearInt,
                available = _uiState.value.availableInput
            )
            dbHelper.insertBook(newBook)
        } else {
            val updatedBook = editingBook.copy(
                title = title,
                author = author,
                yearPublished = yearInt,
                available = _uiState.value.availableInput
            )
            dbHelper.updateBook(updatedBook)
        }

        onDismissAddEditDialog()
        loadBooks()
    }

    fun onRequestDeleteBook(book: Book) {
        _uiState.update { it.copy(bookToDelete = book) }
    }

    fun onDismissDeleteDialog() {
        _uiState.update { it.copy(bookToDelete = null) }
    }

    fun onConfirmDeleteBook() {
        val book = _uiState.value.bookToDelete ?: return
        dbHelper.deleteBook(book.id)
        _uiState.update { it.copy(bookToDelete = null) }
        loadBooks()
    }
}
