package com.example.library.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class BookDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "library.db"
        const val DATABASE_VERSION = 1

        const val TABLE_BOOKS = "books"
        const val COLUMN_ID = "id"
        const val COLUMN_TITLE = "title"
        const val COLUMN_AUTHOR = "author"
        const val COLUMN_YEAR_PUBLISHED = "year_published"
        const val COLUMN_AVAILABLE = "available"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = """
            CREATE TABLE $TABLE_BOOKS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_TITLE TEXT NOT NULL,
                $COLUMN_AUTHOR TEXT NOT NULL,
                $COLUMN_YEAR_PUBLISHED INTEGER NOT NULL,
                $COLUMN_AVAILABLE INTEGER NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTableQuery)

        // Pre-populate with at least 5 records as per requirement
        val initialBooks = listOf(
            ContentValues().apply {
                put(COLUMN_TITLE, "To Kill a Mockingbird")
                put(COLUMN_AUTHOR, "Harper Lee")
                put(COLUMN_YEAR_PUBLISHED, 1960)
                put(COLUMN_AVAILABLE, 1)
            },
            ContentValues().apply {
                put(COLUMN_TITLE, "1984")
                put(COLUMN_AUTHOR, "George Orwell")
                put(COLUMN_YEAR_PUBLISHED, 1949)
                put(COLUMN_AVAILABLE, 1)
            },
            ContentValues().apply {
                put(COLUMN_TITLE, "The Great Gatsby")
                put(COLUMN_AUTHOR, "F. Scott Fitzgerald")
                put(COLUMN_YEAR_PUBLISHED, 1925)
                put(COLUMN_AVAILABLE, 0)
            },
            ContentValues().apply {
                put(COLUMN_TITLE, "Pride and Prejudice")
                put(COLUMN_AUTHOR, "Jane Austen")
                put(COLUMN_YEAR_PUBLISHED, 1813)
                put(COLUMN_AVAILABLE, 1)
            },
            ContentValues().apply {
                put(COLUMN_TITLE, "The Catcher in the Rye")
                put(COLUMN_AUTHOR, "J. D. Salinger")
                put(COLUMN_YEAR_PUBLISHED, 1951)
                put(COLUMN_AVAILABLE, 0)
            }
        )

        for (values in initialBooks) {
            db.insert(TABLE_BOOKS, null, values)
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_BOOKS")
        onCreate(db)
    }

    fun getAllBooks(): List<Book> {
        val books = mutableListOf<Book>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_BOOKS,
            null,
            null,
            null,
            null,
            null,
            "$COLUMN_TITLE ASC"
        )

        cursor.use { c ->
            val idIndex = c.getColumnIndexOrThrow(COLUMN_ID)
            val titleIndex = c.getColumnIndexOrThrow(COLUMN_TITLE)
            val authorIndex = c.getColumnIndexOrThrow(COLUMN_AUTHOR)
            val yearIndex = c.getColumnIndexOrThrow(COLUMN_YEAR_PUBLISHED)
            val availableIndex = c.getColumnIndexOrThrow(COLUMN_AVAILABLE)

            while (c.moveToNext()) {
                val book = Book(
                    id = c.getLong(idIndex),
                    title = c.getString(titleIndex),
                    author = c.getString(authorIndex),
                    yearPublished = c.getInt(yearIndex),
                    available = c.getInt(availableIndex) == 1
                )
                books.add(book)
            }
        }
        return books
    }

    fun searchBooksByTitle(query: String): List<Book> {
        val books = mutableListOf<Book>()
        val db = readableDatabase
        val selection = "$COLUMN_TITLE LIKE ?"
        val selectionArgs = arrayOf("%$query%")

        val cursor = db.query(
            TABLE_BOOKS,
            null,
            selection,
            selectionArgs,
            null,
            null,
            "$COLUMN_TITLE ASC"
        )

        cursor.use { c ->
            val idIndex = c.getColumnIndexOrThrow(COLUMN_ID)
            val titleIndex = c.getColumnIndexOrThrow(COLUMN_TITLE)
            val authorIndex = c.getColumnIndexOrThrow(COLUMN_AUTHOR)
            val yearIndex = c.getColumnIndexOrThrow(COLUMN_YEAR_PUBLISHED)
            val availableIndex = c.getColumnIndexOrThrow(COLUMN_AVAILABLE)

            while (c.moveToNext()) {
                val book = Book(
                    id = c.getLong(idIndex),
                    title = c.getString(titleIndex),
                    author = c.getString(authorIndex),
                    yearPublished = c.getInt(yearIndex),
                    available = c.getInt(availableIndex) == 1
                )
                books.add(book)
            }
        }
        return books
    }

    fun insertBook(book: Book): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITLE, book.title)
            put(COLUMN_AUTHOR, book.author)
            put(COLUMN_YEAR_PUBLISHED, book.yearPublished)
            put(COLUMN_AVAILABLE, if (book.available) 1 else 0)
        }
        return db.insert(TABLE_BOOKS, null, values)
    }

    fun updateBook(book: Book): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITLE, book.title)
            put(COLUMN_AUTHOR, book.author)
            put(COLUMN_YEAR_PUBLISHED, book.yearPublished)
            put(COLUMN_AVAILABLE, if (book.available) 1 else 0)
        }
        return db.update(
            TABLE_BOOKS,
            values,
            "$COLUMN_ID = ?",
            arrayOf(book.id.toString())
        )
    }

    fun deleteBook(id: Long): Int {
        val db = writableDatabase
        return db.delete(
            TABLE_BOOKS,
            "$COLUMN_ID = ?",
            arrayOf(id.toString())
        )
    }

    fun getTotalBookCount(): Int {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_BOOKS", null)
        var count = 0
        cursor.use { c ->
            if (c.moveToFirst()) {
                count = c.getInt(0)
            }
        }
        return count
    }
}
