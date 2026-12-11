package com.example.bookatlas.domain

fun filterCatalog(books: List<Book>, query: String): List<Book> {
    val term = query.trim()
    if (term.isBlank()) return books.sortedByDescending(Book::downloads)
    return books.filter {
        it.title.contains(term, ignoreCase = true) ||
            it.author.contains(term, ignoreCase = true) ||
            it.subjects.contains(term, ignoreCase = true)
    }.sortedByDescending(Book::downloads)
}
