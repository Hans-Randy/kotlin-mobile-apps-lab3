package com.example.dvdstore.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.dvdstore.models.Movie
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditMovieScreen(
    movie: Movie?,
    onBackClick: () -> Unit,
    onSaveClick: (Movie) -> Unit
) {
    val isEditMode = movie != null
    
    // Form state
    var id by remember { mutableStateOf(movie?.id?.toString() ?: "") }
    var title by remember { mutableStateOf(movie?.title ?: "") }
    var director by remember { mutableStateOf(movie?.director ?: "") }
    var price by remember { mutableStateOf(movie?.price?.toString() ?: "") }
    var releaseDate by remember { mutableStateOf(movie?.releaseDate ?: System.currentTimeMillis()) }
    var duration by remember { mutableStateOf(movie?.duration?.toString() ?: "") }
    var selectedGenre by remember { mutableStateOf(movie?.genre ?: "Family") }
    var isFavorite by remember { mutableStateOf(movie?.isFavorite ?: false) }
    
    // Expanded states
    var genreExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    
    // Error states
    var idError by remember { mutableStateOf(false) }
    var titleError by remember { mutableStateOf(false) }
    var directorError by remember { mutableStateOf(false) }
    var priceError by remember { mutableStateOf(false) }
    var durationError by remember { mutableStateOf(false) }
    
    val genres = listOf("Family", "Comedy", "Thriller", "Action", "Drama", "Crime", "Sci-Fi", "Romance", "Horror", "Adventure")
    
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    val dateString = dateFormat.format(Date(releaseDate))
    
    // Date picker state
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = releaseDate
    )
    
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            releaseDate = it
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        if (isEditMode) "Edit Movie" else "Add New Movie",
                        modifier = Modifier.semantics { 
                            contentDescription = if (isEditMode) "Edit movie screen" else "Add new movie screen" 
                        }
                    ) 
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.semantics { contentDescription = "Back button" }
                    ) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .semantics { contentDescription = "Movie form" },
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = if (isEditMode) "Edit movie details" else "Fill in the movie details",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            // ID Field (2 digits, 11-99)
            item {
                OutlinedTextField(
                    value = id,
                    onValueChange = {
                        if (it.length <= 2 && it.all { char -> char.isDigit() }) {
                            id = it
                            idError = false
                        }
                    },
                    label = { Text("Movie ID (11-99)") },
                    enabled = !isEditMode, // ID cannot be changed in edit mode
                    isError = idError,
                    supportingText = {
                        if (idError) {
                            Text("ID must be a 2-digit number between 11 and 99")
                        } else {
                            Text("Required: 2 digits (11-99)")
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Movie ID input field" }
                )
            }
            
            // Title
            item {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        titleError = false
                    },
                    label = { Text("Title") },
                    isError = titleError,
                    supportingText = {
                        if (titleError) {
                            Text("Title is required")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Movie title input field" }
                )
            }
            
            // Director
            item {
                OutlinedTextField(
                    value = director,
                    onValueChange = {
                        director = it
                        directorError = false
                    },
                    label = { Text("Director") },
                    isError = directorError,
                    supportingText = {
                        if (directorError) {
                            Text("Director is required")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Director name input field" }
                )
            }
            
            // Price
            item {
                OutlinedTextField(
                    value = price,
                    onValueChange = {
                        if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                            price = it
                            priceError = false
                        }
                    },
                    label = { Text("Price (USD)") },
                    leadingIcon = { Text("$") },
                    isError = priceError,
                    supportingText = {
                        if (priceError) {
                            Text("Price must be positive")
                        } else {
                            Text("Required: Must be positive")
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Movie price input field" }
                )
            }
            
            // Release Date
            item {
                OutlinedTextField(
                    value = dateString,
                    onValueChange = { },
                    label = { Text("Release Date") },
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(Icons.Filled.DateRange, contentDescription = "Select date")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Release date field, click to select date" },
                    colors = OutlinedTextFieldDefaults.colors()
                )
            }
            
            // Duration
            item {
                OutlinedTextField(
                    value = duration,
                    onValueChange = {
                        if (it.isEmpty() || it.all { char -> char.isDigit() }) {
                            duration = it
                            durationError = false
                        }
                    },
                    label = { Text("Duration (minutes)") },
                    isError = durationError,
                    supportingText = {
                        if (durationError) {
                            Text("Duration is required")
                        } else {
                            Text("Example: 115 minutes")
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Movie duration input field in minutes" }
                )
            }
            
            // Genre Dropdown
            item {
                ExposedDropdownMenuBox(
                    expanded = genreExpanded,
                    onExpandedChange = { genreExpanded = it },
                    modifier = Modifier.semantics { contentDescription = "Genre dropdown menu" }
                ) {
                    OutlinedTextField(
                        value = selectedGenre,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Genre") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genreExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = genreExpanded,
                        onDismissRequest = { genreExpanded = false }
                    ) {
                        genres.forEach { genre ->
                            DropdownMenuItem(
                                text = { Text(genre) },
                                onClick = {
                                    selectedGenre = genre
                                    genreExpanded = false
                                },
                                modifier = Modifier.semantics { contentDescription = "$genre option" }
                            )
                        }
                    }
                }
            }
            
            // Favorite Checkbox
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { 
                            contentDescription = if (isFavorite) 
                                "Favorite checkbox, currently checked" 
                            else 
                                "Favorite checkbox, currently unchecked"
                        },
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Mark as Favorite",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Switch(
                        checked = isFavorite,
                        onCheckedChange = { isFavorite = it }
                    )
                }
            }
            
            // Save Button
            item {
                Button(
                    onClick = {
                        // Validation
                        var hasError = false
                        
                        if (id.isEmpty() || id.toIntOrNull() == null || id.toInt() !in 11..99) {
                            idError = true
                            hasError = true
                        }
                        
                        if (title.isBlank()) {
                            titleError = true
                            hasError = true
                        }
                        
                        if (director.isBlank()) {
                            directorError = true
                            hasError = true
                        }
                        
                        if (price.isEmpty() || price.toDoubleOrNull() == null || price.toDouble() <= 0) {
                            priceError = true
                            hasError = true
                        }
                        
                        if (duration.isEmpty() || duration.toIntOrNull() == null) {
                            durationError = true
                            hasError = true
                        }
                        
                        if (!hasError) {
                            val newMovie = Movie(
                                id = id.toInt(),
                                title = title.trim(),
                                director = director.trim(),
                                price = price.toDouble(),
                                releaseDate = releaseDate,
                                duration = duration.toInt(),
                                genre = selectedGenre,
                                isFavorite = isFavorite
                            )
                            onSaveClick(newMovie)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .semantics { contentDescription = "Save movie button" }
                ) {
                    Text(
                        if (isEditMode) "Update Movie" else "Add Movie",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
            
            // Note about duplicate check
            if (!isEditMode) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Text(
                            text = "Note: Duplicate movies will be rejected if the same ID already exists.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
    }
}
