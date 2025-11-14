package com.example.dvdstore

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dvdstore.models.Movie
import com.example.dvdstore.ui.screens.AddEditMovieScreen
import com.example.dvdstore.ui.screens.MovieDetailScreen
import com.example.dvdstore.ui.screens.MovieListScreen
import com.example.dvdstore.ui.theme.DVDStoreTheme
import com.example.dvdstore.viewmodel.MovieViewModel

enum class Screen {
    MOVIE_LIST,
    MOVIE_DETAIL,
    ADD_EDIT_MOVIE
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DVDStoreTheme {
                MovieCollectionApp(
                    onSuccess = { message ->
                        Toast.makeText(
                            this,
                            message,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }
        }
    }
}

@Composable
fun MovieCollectionApp(
    viewModel: MovieViewModel = viewModel(),
    onSuccess: (String) -> Unit
) {
    var currentScreen by remember { mutableStateOf(Screen.MOVIE_LIST) }
    var selectedMovie by remember { mutableStateOf<Movie?>(null) }
    var isEditMode by remember { mutableStateOf(false) }
    
    // Collect state flows
    val allMovies by viewModel.allMovies.collectAsState()
    val favoriteMovies by viewModel.favoriteMovies.collectAsState()
    val showOnlyFavorites by viewModel.showOnlyFavorites.collectAsState()
    
    val displayedMovies = if (showOnlyFavorites) favoriteMovies else allMovies
    
    when (currentScreen) {
        Screen.MOVIE_LIST -> {
            MovieListScreen(
                movieList = displayedMovies,
                showOnlyFavorites = showOnlyFavorites,
                onMovieClick = { movie ->
                    selectedMovie = movie
                    currentScreen = Screen.MOVIE_DETAIL
                },
                onAddMovieClick = {
                    selectedMovie = null
                    isEditMode = false
                    currentScreen = Screen.ADD_EDIT_MOVIE
                },
                onDisplayAllClick = {
                    viewModel.showAllMovies()
                },
                onDisplayFavoritesClick = {
                    viewModel.showFavoriteMovies()
                }
            )
        }
        Screen.MOVIE_DETAIL -> {
            selectedMovie?.let { movie ->
                MovieDetailScreen(
                    movie = movie,
                    onBackClick = {
                        currentScreen = Screen.MOVIE_LIST
                    },
                    onEditClick = {
                        isEditMode = true
                        currentScreen = Screen.ADD_EDIT_MOVIE
                    },
                    onDeleteClick = {
                        viewModel.deleteMovie(movie)
                        onSuccess("Movie deleted successfully")
                        currentScreen = Screen.MOVIE_LIST
                    },
                    onToggleFavorite = {
                        val updatedMovie = movie.copy(isFavorite = !movie.isFavorite)
                        viewModel.updateMovie(updatedMovie)
                        selectedMovie = updatedMovie
                    }
                )
            }
        }
        Screen.ADD_EDIT_MOVIE -> {
            AddEditMovieScreen(
                movie = if (isEditMode) selectedMovie else null,
                onBackClick = {
                    currentScreen = if (isEditMode && selectedMovie != null) {
                        Screen.MOVIE_DETAIL
                    } else {
                        Screen.MOVIE_LIST
                    }
                },
                onSaveClick = { movie ->
                    if (isEditMode) {
                        viewModel.updateMovie(movie)
                        onSuccess("Movie updated successfully")
                        selectedMovie = movie
                        currentScreen = Screen.MOVIE_DETAIL
                    } else {
                        viewModel.addMovie(movie)
                        onSuccess("Movie added successfully")
                        currentScreen = Screen.MOVIE_LIST
                    }
                }
            )
        }
    }
}
