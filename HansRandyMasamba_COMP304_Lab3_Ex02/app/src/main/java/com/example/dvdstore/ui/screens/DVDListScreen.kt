package com.example.dvdstore.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dvdstore.models.Movie
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieListScreen(
    movieList: List<Movie>,
    showOnlyFavorites: Boolean,
    onMovieClick: (Movie) -> Unit,
    onAddMovieClick: () -> Unit,
    onDisplayAllClick: () -> Unit,
    onDisplayFavoritesClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        if (showOnlyFavorites) "Favorite Movies" else "Movie Collection",
                        modifier = Modifier.semantics { contentDescription = "App title" }
                    ) 
                },
                actions = {
                    // Display All Movies Button
                    IconButton(
                        onClick = onDisplayAllClick,
                        modifier = Modifier.semantics { contentDescription = "Display all movies button" }
                    ) {
                        Icon(
                            Icons.Filled.List,
                            contentDescription = "Display All Movies",
                            tint = if (!showOnlyFavorites) MaterialTheme.colorScheme.primary else Color.Gray
                        )
                    }
                    // Display Favorite Movies Button
                    IconButton(
                        onClick = onDisplayFavoritesClick,
                        modifier = Modifier.semantics { contentDescription = "Display favorite movies button" }
                    ) {
                        Icon(
                            Icons.Filled.Favorite,
                            contentDescription = "Display Favorite Movies",
                            tint = if (showOnlyFavorites) MaterialTheme.colorScheme.primary else Color.Gray
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddMovieClick,
                modifier = Modifier.semantics { contentDescription = "Add new movie button" }
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Movie")
            }
        }
    ) { paddingValues ->
        if (movieList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (showOnlyFavorites) "No favorite movies yet" else "No movies in collection",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .semantics { contentDescription = "Movie list" },
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(movieList) { movie ->
                    MovieListItem(movie = movie, onClick = { onMovieClick(movie) })
                }
            }
        }
    }
}

@Composable
fun MovieListItem(movie: Movie, onClick: () -> Unit) {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    val dateString = dateFormat.format(Date(movie.releaseDate))
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .semantics { 
                contentDescription = "Movie: ${movie.title}, Director: ${movie.director}, " +
                    "Release date: $dateString, Duration: ${movie.duration} minutes, " +
                    "Genre: ${movie.genre}, Price: $${String.format("%.2f", movie.price)}" +
                    if (movie.isFavorite) ", Favorite" else ""
            },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = movie.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    if (movie.isFavorite) {
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = "Favorite",
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Director: ${movie.director}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "ID: ${movie.id}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = dateString,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "${movie.genre} • ${movie.duration} min",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Text(
                        text = "$${String.format("%.2f", movie.price)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
