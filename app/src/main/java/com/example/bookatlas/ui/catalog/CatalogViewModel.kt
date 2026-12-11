package com.example.bookatlas.ui.catalog

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.bookatlas.data.BooksRepository
import com.example.bookatlas.data.RequestResult
import com.example.bookatlas.domain.Book
import com.example.bookatlas.domain.filterCatalog
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CatalogUiState(
    val books: List<Book> = emptyList(),
    val query: String = "",
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val error: String? = null,
    val lastSync: Long = 0L
)

private data class NetworkStatus(val busy: Boolean = true, val error: String? = null)

class CatalogViewModel(
    private val repository: BooksRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val query = savedStateHandle.getStateFlow("catalog_query", "")
    private val status = MutableStateFlow(NetworkStatus())
    private var refreshJob: Job? = null

    val uiState = combine(repository.books, query, status, repository.lastSync) {
            books, text, network, timestamp ->
        CatalogUiState(
            books = filterCatalog(books, text),
            query = text,
            loading = network.busy && books.isEmpty(),
            refreshing = network.busy && books.isNotEmpty(),
            error = network.error,
            lastSync = timestamp
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CatalogUiState())

    init { refresh() }

    fun onQueryChanged(value: String) {
        savedStateHandle["catalog_query"] = value
    }

    fun search() = refresh()

    fun toggleFavorite(bookId: Int) {
        viewModelScope.launch { repository.toggleFavorite(bookId) }
    }

    fun refresh() {
        // Повторный поиск отменяет предыдущий сетевой запрос.
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            status.value = NetworkStatus(busy = true)
            val result = repository.refresh(query.value)
            status.value = NetworkStatus(
                busy = false,
                error = (result as? RequestResult.Failure)?.message
            )
        }
    }

    companion object {
        fun factory(repository: BooksRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { CatalogViewModel(repository, createSavedStateHandle()) }
        }
    }
}
