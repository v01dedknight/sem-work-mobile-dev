package com.example.bookatlas.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.bookatlas.ui.components.BookList
import com.example.bookatlas.ui.components.LoadingState
import com.example.bookatlas.ui.components.EmptyState
import com.example.bookatlas.ui.components.OfflineBanner

@Composable
fun CatalogScreen(viewModel: CatalogViewModel, onOpenBook: (Int) -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showSuggestions by rememberSaveable { mutableStateOf(true) }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(16.dp))
        CatalogHeader(onRefresh = viewModel::refresh)
        Spacer(Modifier.height(16.dp))
        CatalogSearchBar(state.query, viewModel::onQueryChanged, viewModel::search)
        if (showSuggestions && state.query.isBlank()) {
            CatalogSuggestions { suggestion ->
                viewModel.onQueryChanged(suggestion)
                viewModel.search()
                showSuggestions = false
            }
        }
        CatalogStatus(state)
        CatalogResults(state, onOpenBook, viewModel::toggleFavorite, viewModel::refresh)
    }
}

@Composable
private fun CatalogHeader(onRefresh: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text("BOOK ATLAS", style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text("Книги, которые остаются", style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold)
            Text("Открывайте классику. Сохраняйте любимое.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = onRefresh) {
            Icon(Icons.Default.Refresh, contentDescription = "Обновить каталог")
        }
    }
}

@Composable
private fun CatalogSearchBar(query: String, onQueryChanged: (String) -> Unit, onSearch: () -> Unit) {
    val focus = LocalFocusManager.current
    val submit = { onSearch(); focus.clearFocus() }
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChanged,
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        label = { Text("Название или автор") },
        placeholder = { Text("Например, Sherlock Holmes") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { submit() }),
        trailingIcon = {
            androidx.compose.material3.TextButton(onClick = submit) { Text("Найти") }
        },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun CatalogSuggestions(onSelect: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 6.dp, bottom = 4.dp)) {
        listOf("Fiction", "Adventure", "History").forEach { suggestion ->
            AssistChip(onClick = { onSelect(suggestion) }, label = { Text(suggestion) })
        }
    }
}

@Composable
private fun CatalogStatus(state: CatalogUiState) {
    if (state.refreshing) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
    state.error?.let {
        Spacer(Modifier.height(8.dp))
        OfflineBanner(it)
    }
    Spacer(Modifier.height(12.dp))
    Text(
        if (state.query.isBlank()) "Популярные книги · ${state.books.size}"
        else "Результаты · ${state.books.size}",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(12.dp))
}

@Composable
private fun CatalogResults(
    state: CatalogUiState,
    onOpenBook: (Int) -> Unit,
    onFavorite: (Int) -> Unit,
    onRetry: () -> Unit
) {
    when {
        state.loading || (state.refreshing && state.books.isEmpty()) -> LoadingState("Загружаем каталог…")
        state.books.isEmpty() && state.error != null -> EmptyState(
            title = "Не удалось загрузить книги",
            message = "Проверьте подключение и повторите запрос.",
            onRetry = onRetry
        )
        state.books.isEmpty() -> EmptyState(
            title = if (state.query.isBlank()) "Каталог пока пуст" else "Ничего не найдено",
            message = if (state.query.isBlank()) "Обновите список."
                else "Попробуйте другой запрос. При наличии сети нажмите «Найти».",
            onRetry = onRetry
        )
        else -> BookList(state.books, onOpenBook, onFavorite)
    }
}
