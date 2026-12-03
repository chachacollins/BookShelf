package com.example.library.data

data class Book(
    val id: Long = 0,
    val title: String,
    val author: String,
    val yearPublished: Int,
    val available: Boolean
)
