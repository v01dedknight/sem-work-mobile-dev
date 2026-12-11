package com.example.bookatlas.domain

/** Сохраняет избранное и ранее загруженные книги при обновлении каталога. */
object BookMerger {
    const val MAX_REGULAR_BOOKS = 100

    fun merge(cached: List<Book>, incoming: List<Book>, now: Long): List<Book> {
        val saved = cached.associateBy(Book::id)
        val updated = incoming.distinctBy(Book::id).map { remote ->
            remote.copy(
                isFavorite = saved[remote.id]?.isFavorite ?: false,
                updatedAt = now
            )
        }
        val ids = updated.map(Book::id).toHashSet()
        val remaining = cached.filterNot { it.id in ids }
        return limitCache(updated + remaining)
    }

    /** Избранное не вытесняется; обычные книги ограничены по свежести. */
    fun limitCache(books: List<Book>): List<Book> {
        val unique = books.distinctBy(Book::id)
        val favorites = unique.filter(Book::isFavorite)
        val others = unique.filterNot(Book::isFavorite)
            .sortedByDescending(Book::updatedAt)
            .take(MAX_REGULAR_BOOKS)
        return favorites + others
    }
}
