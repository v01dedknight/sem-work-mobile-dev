package com.example.bookatlas.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.AsyncImage
import com.example.bookatlas.R
import com.example.bookatlas.domain.Book
import com.example.bookatlas.ui.theme.BookAtlasTheme

@Composable
fun BookCard(book: Book, onClick: () -> Unit, onFavorite: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            BookCover(book, Modifier.size(width = 92.dp, height = 128.dp)
                .clip(RoundedCornerShape(12.dp)))
            BookCardInfo(book, Modifier.weight(1f))
            FavoriteButton(book.isFavorite, onFavorite)
        }
    }
}

@Composable
fun BookCover(book: Book, modifier: Modifier = Modifier) {
    AsyncImage(
        model = book.coverUrl.ifBlank { null },
        contentDescription = "Обложка книги ${book.title}",
        placeholder = painterResource(R.drawable.book_placeholder),
        error = painterResource(R.drawable.book_placeholder),
        fallback = painterResource(R.drawable.book_placeholder),
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}

@Composable
fun FavoriteButton(isFavorite: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = if (isFavorite) "Убрать из избранного" else "В избранное",
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun BookCardInfo(book: Book, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = book.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = book.author,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "${book.downloads} загрузок",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun BookList(books: List<Book>, onOpenBook: (Int) -> Unit, onFavorite: (Int) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(books, key = { it.id }) { book ->
            BookCard(book, onClick = { onOpenBook(book.id) },
                onFavorite = { onFavorite(book.id) })
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BookCardPreview() {
    BookAtlasTheme {
        BookCard(
            book = Book(1,"Pride and Prejudice", "Jane Austen", "Fiction", "", "", 78000),
            onClick = {}, onFavorite = {}
        )
    }
}
