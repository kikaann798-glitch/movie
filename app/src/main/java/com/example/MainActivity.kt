package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.Movie
import com.example.ui.theme.*
import com.example.viewmodel.MovieViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MovieTrackerApp()
            }
        }
    }
}

@Composable
fun MovieTrackerApp(viewModel: MovieViewModel = viewModel()) {
    val movies by viewModel.allMovies.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf("All") } // "All", "Want to Watch", "Watched"
    var selectedGenre by remember { mutableStateOf("All") }

    var showAddDialog by remember { mutableStateOf(false) }
    var activeDetailMovie by remember { mutableStateOf<Movie?>(null) }

    // Filter items reactively
    val filteredMovies = remember(movies, searchQuery, selectedTab, selectedGenre) {
        movies.filter { movie ->
            val matchesSearch = movie.title.contains(searchQuery, ignoreCase = true) ||
                    movie.genre.contains(searchQuery, ignoreCase = true) ||
                    movie.description.contains(searchQuery, ignoreCase = true)
            
            val matchesTab = when (selectedTab) {
                "Want to Watch" -> movie.watchlist
                "Watched" -> movie.watched
                else -> true
            }

            val matchesGenre = if (selectedGenre == "All") true else movie.genre == selectedGenre

            matchesSearch && matchesTab && matchesGenre
        }
    }

    // Secondary calculations for Stats Banner
    val totalCount = movies.size
    val watchedCount = movies.count { movie -> movie.watched }
    val watchlistCount = movies.count { movie -> movie.watchlist }
    val favoritesCount = movies.count { movie -> movie.favorite }
    val averageRating = if (movies.any { it.rating > 0 }) {
        movies.filter { it.rating > 0 }.map { it.rating }.average()
    } else 0.0

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = CineRed,
                contentColor = TextHighContrast,
                modifier = Modifier
                    .padding(bottom = 16.dp, end = 16.dp)
                    .testTag("add_movie_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Custom Movie"
                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MidnightObsidian)
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Header Title Area
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "CINE TRACK",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp
                        ),
                        color = CineRed
                    )
                    Text(
                        text = "Your Cinematic Capsule Diaries",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMediumContrast
                    )
                }

                // Aesthetic Film Reel Emblem
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(CharcoalCard)
                        .border(1.dp, BorderSlate, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Film Badge",
                        tint = RadiantAmber,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Stats Dashboard Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = CharcoalCard),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BorderSlate)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Progress Indicator Rings & Text
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(54.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            // Circular background indicator track
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(
                                    color = BorderSlate,
                                    style = Stroke(width = 6.dp.toPx())
                                )
                            }
                            // Filled progress indicator based on watched ratio
                            val progressFloat = if (totalCount > 0) watchedCount.toFloat() / totalCount.toFloat() else 0f
                            CircularProgressIndicator(
                                progress = { progressFloat },
                                modifier = Modifier.fillMaxSize(),
                                color = CineRed,
                                strokeWidth = 6.dp,
                                trackColor = Color.Transparent
                            )
                            Text(
                                text = "${(progressFloat * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextHighContrast
                            )
                        }

                        Column {
                            Text(
                                text = "Library Progress",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextHighContrast
                            )
                            Text(
                                text = "$watchedCount of $totalCount watched",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMediumContrast
                            )
                        }
                    }

                    // Numeric stats divider line
                    Spacer(modifier = Modifier.width(1.dp).height(40.dp).background(BorderSlate))

                    // Rating & Favorites Counters
                    Column(horizontalAlignment = Alignment.End) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Rating Progress",
                                tint = GoldStar,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = String.format("%.1f", averageRating),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextHighContrast
                            )
                        }
                        Text(
                            text = "$favoritesCount Favorites",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMediumContrast
                        )
                    }
                }
            }

            // Interactive Search Field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search movies, genres, descriptions...", color = TextMediumContrast) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search Icon",
                        tint = TextMediumContrast
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear search",
                                tint = TextMediumContrast
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextHighContrast,
                    unfocusedTextColor = TextHighContrast,
                    focusedContainerColor = CharcoalCard,
                    unfocusedContainerColor = CharcoalCard,
                    focusedBorderColor = CineRed,
                    unfocusedBorderColor = BorderSlate
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .testTag("search_input")
            )

            // Watch Status Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Want to Watch", "Watched").forEach { tab ->
                    val isSelected = selectedTab == tab
                    Button(
                        onClick = { selectedTab = tab },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) CineRed else CharcoalCard,
                            contentColor = if (isSelected) TextHighContrast else TextMediumContrast
                        ),
                        shape = RoundedCornerShape(10.dp),
                        border = if (isSelected) null else BorderStroke(1.dp, BorderSlate),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .testTag("tab_$tab")
                    ) {
                        Text(
                            text = tab,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            // Genre scrolling chip list using safe custom Composable
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Sci-Fi", "Action", "Anime", "Drama", "Crime", "Comedy", "Thriller").forEach { genre ->
                    val isSelected = selectedGenre == genre
                    GenreChip(
                        text = genre,
                        isSelected = isSelected,
                        onClick = { selectedGenre = genre },
                        activeColor = RadiantAmber,
                        selectedTextColor = MidnightObsidian
                    )
                }
            }

            // Main movie items container list
            if (filteredMovies.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Empty Catalog",
                            tint = BorderSlate,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No movies match your filters",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextMediumContrast
                        )
                        Text(
                            text = "Try clearing search keywords or create custom movies!",
                            style = MaterialTheme.typography.bodySmall,
                            color = BorderSlate
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(filteredMovies, key = { it.id }) { movie ->
                        MovieCardItem(
                            movie = movie,
                            onToggleCategory = { viewModel.toggleCategory(movie) },
                            onToggleWatched = { viewModel.toggleWatched(movie) },
                            onToggleFavorite = { viewModel.updateFavorite(movie, !movie.favorite) },
                            onUpdateRating = { rating -> viewModel.updateRating(movie, rating) },
                            onSelectDetail = { activeDetailMovie = movie }
                        )
                    }
                }
            }
        }

        // Add Movie Overlay Dialog
        if (showAddDialog) {
            AddMovieDialog(
                onDismiss = { showAddDialog = false },
                onAddMovie = { title, genre, year, duration, description ->
                    viewModel.addMovie(title, genre, year, duration, description)
                    showAddDialog = false
                }
            )
        }

        // Movie Detail Log overlay sheet/dialog
        if (activeDetailMovie != null) {
            val movie = activeDetailMovie!!
            // Re-find in current live list to keep reactive updates
            val liveMovie = movies.find { it.id == movie.id } ?: movie
            MovieDetailLogDialog(
                movie = liveMovie,
                onDismiss = { activeDetailMovie = null },
                onUpdateRating = { rating -> viewModel.updateRating(liveMovie, rating) },
                onUpdateNotes = { notes -> viewModel.updateNotes(liveMovie, notes) },
                onUpdateProgress = { progress -> viewModel.updateProgress(liveMovie, progress) },
                onToggleCategory = { viewModel.toggleCategory(liveMovie) },
                onDeleteMovie = {
                    viewModel.deleteMovie(liveMovie)
                    activeDetailMovie = null
                }
            )
        }
    }
}

@Composable
fun MovieCardItem(
    movie: Movie,
    onToggleCategory: () -> Unit,
    onToggleWatched: () -> Unit,
    onToggleFavorite: () -> Unit,
    onUpdateRating: (Int) -> Unit,
    onSelectDetail: () -> Unit
) {
    // Generate specialized colored accents based on genre tags
    val genreColor = when (movie.genre) {
        "Sci-Fi" -> SciFiBlue
        "Action" -> ActionOrange
        "Drama" -> DramaPurple
        "Anime" -> AnimePink
        "Crime" -> CrimeDark
        "Comedy" -> GenericGreen
        else -> RadiantAmber
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val scale by animateFloatAsState(
        targetValue = if (isHovered) 1.02f else 1.0f,
        label = "scale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .hoverable(interactionSource)
            .clickable(onClick = onSelectDetail),
        colors = CardDefaults.cardColors(containerColor = CharcoalDark),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BorderSlate)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // BESPOKE LOCAL CANVAS POSTER
            Box(
                modifier = Modifier
                    .size(width = 64.dp, height = 90.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(CharcoalCard)
                    .border(1.dp, BorderSlate, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Abstract cinematic vectors drawn via Canvas based on genre!
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    when (movie.genre) {
                        "Sci-Fi" -> {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(SciFiBlue.copy(alpha = 0.6f), Color.Transparent),
                                    center = Offset(w / 2, h / 2)
                                )
                            )
                            drawCircle(
                                color = SciFiBlue,
                                radius = 8.dp.toPx(),
                                style = Stroke(2.dp.toPx())
                            )
                            drawCircle(
                                color = SciFiBlue,
                                radius = 16.dp.toPx(),
                                style = Stroke(1.dp.toPx())
                            )
                        }
                        "Action" -> {
                            drawLine(
                                color = ActionOrange,
                                start = Offset(w * 0.2f, h * 0.2f),
                                end = Offset(w * 0.8f, h * 0.8f),
                                strokeWidth = 3.dp.toPx()
                            )
                            drawLine(
                                color = ActionOrange,
                                start = Offset(w * 0.8f, h * 0.2f),
                                end = Offset(w * 0.2f, h * 0.8f),
                                strokeWidth = 1.5.dp.toPx()
                            )
                        }
                        "Anime" -> {
                            // Draw abstract cute geometric rays
                            val path = Path().apply {
                                moveTo(0f, h)
                                lineTo(w * 0.5f, 0f)
                                lineTo(w, h)
                                close()
                            }
                            drawPath(path, color = AnimePink.copy(alpha = 0.5f))
                            drawCircle(color = GoldStar, radius = 6.dp.toPx(), center = Offset(w * 0.5f, h * 0.4f))
                        }
                        "Drama" -> {
                            drawCircle(
                                color = DramaPurple.copy(alpha = 0.4f),
                                radius = 20.dp.toPx(),
                                center = Offset(w * 0.4f, h * 0.4f)
                            )
                            drawCircle(
                                color = RadiantAmber.copy(alpha = 0.4f),
                                radius = 16.dp.toPx(),
                                center = Offset(w * 0.6f, h * 0.6f)
                            )
                        }
                        "Crime" -> {
                            // Draw moody prison lines
                            for (i in 1..4) {
                                drawLine(
                                    color = CrimeDark,
                                    start = Offset(w * (i * 0.2f), 0f),
                                    end = Offset(w * (i * 0.2f), h),
                                    strokeWidth = 2.dp.toPx()
                                )
                            }
                        }
                        else -> {
                            // Movie star ticket aesthetic
                            drawRect(
                                color = genreColor.copy(alpha = 0.2f)
                            )
                        }
                    }
                }

                // Small genre code display
                Text(
                    text = movie.genre.take(3).uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = genreColor,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 6.dp)
                        .background(MidnightObsidian.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Movie textual content Column
            Column(
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = movie.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextHighContrast,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (movie.favorite) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Favorite logo",
                            tint = CineRed,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Text(
                    text = "${movie.genre} • ${movie.releaseYear} • ${movie.runtimeMinutes} min",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMediumContrast
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Stars display/selector (interactive if Watched so users can directly record/change their score!)
                if (movie.watched) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(CharcoalCard.copy(alpha = 0.5f))
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Score:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMediumContrast,
                            modifier = Modifier.padding(end = 2.dp)
                        )
                        for (i in 1..5) {
                            val scoreVal = i
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Rate $scoreVal stars",
                                tint = if (i <= movie.rating) GoldStar else BorderSlate,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clickable { onUpdateRating(scoreVal) }
                                    .testTag("card_rating_star_${movie.id}_$scoreVal")
                            )
                        }
                    }
                } else {
                    Row {
                        for (i in 1..5) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Star Indicator $i",
                                tint = if (i <= movie.rating) GoldStar else BorderSlate,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                // Interactive Category Switcher (Want to Watch vs Watched Toggle)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CharcoalCard)
                        .border(1.dp, BorderSlate, RoundedCornerShape(8.dp))
                        .height(34.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Want to Watch Segment
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(if (!movie.watched) SciFiBlue.copy(alpha = 0.18f) else Color.Transparent)
                            .clickable { if (movie.watched) onToggleCategory() }
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Want to Watch",
                            fontSize = 9.sp,
                            fontWeight = if (!movie.watched) FontWeight.Bold else FontWeight.Normal,
                            color = if (!movie.watched) SciFiBlue else TextMediumContrast
                        )
                    }

                    // Divider
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(BorderSlate)
                    )

                    // Watched Segment
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(if (movie.watched) CineRed.copy(alpha = 0.18f) else Color.Transparent)
                            .clickable { if (!movie.watched) onToggleCategory() }
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Watched",
                            fontSize = 9.sp,
                            fontWeight = if (movie.watched) FontWeight.Bold else FontWeight.Normal,
                            color = if (movie.watched) CineRed else TextMediumContrast
                        )
                    }
                }
            }

            // Quick Toggle Controls Column on the Right (tappable checkbox and status widgets)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Heart favorite toggle button
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("favorite_toggle_${movie.id}")
                ) {
                    Icon(
                        imageVector = if (movie.favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite status",
                        tint = if (movie.favorite) CineRed else TextMediumContrast,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Check mark "watched" toggle button
                IconButton(
                    onClick = onToggleWatched,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("watched_toggle_${movie.id}")
                ) {
                    Icon(
                        imageVector = if (movie.watched) Icons.Default.CheckCircle else Icons.Default.Check,
                        contentDescription = "Mark Watched Status",
                        tint = if (movie.watched) CineRed else TextMediumContrast,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AddMovieDialog(
    onDismiss: () -> Unit,
    onAddMovie: (String, String, Int, Int, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("Sci-Fi") }
    var releaseYearStr by remember { mutableStateOf("2026") }
    var runtimeStr by remember { mutableStateOf("120") }
    var description by remember { mutableStateOf("") }

    var isError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = CharcoalDark),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderSlate)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Add Custom Movie",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = CineRed
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Movie Title", color = TextMediumContrast) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextHighContrast,
                        unfocusedTextColor = TextHighContrast,
                        focusedBorderColor = CineRed,
                        unfocusedBorderColor = BorderSlate
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Simulating Genre Selection Chips using safe custom GenreChip Composable
                Column {
                    Text("Select Genre", fontSize = 12.sp, color = TextMediumContrast)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Sci-Fi", "Action", "Anime", "Drama", "Crime", "Comedy", "Thriller").forEach { item ->
                            val isSel = genre == item
                            GenreChip(
                                text = item,
                                isSelected = isSel,
                                onClick = { genre = item },
                                activeColor = CineRed,
                                selectedTextColor = TextHighContrast
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = releaseYearStr,
                        onValueChange = { releaseYearStr = it },
                        label = { Text("Year", color = TextMediumContrast) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextHighContrast,
                            unfocusedTextColor = TextHighContrast,
                            focusedBorderColor = CineRed,
                            unfocusedBorderColor = BorderSlate
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = runtimeStr,
                        onValueChange = { runtimeStr = it },
                        label = { Text("Runtime (m)", color = TextMediumContrast) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextHighContrast,
                            unfocusedTextColor = TextHighContrast,
                            focusedBorderColor = CineRed,
                            unfocusedBorderColor = BorderSlate
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Brief Plot Summary", color = TextMediumContrast) },
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextHighContrast,
                        unfocusedTextColor = TextHighContrast,
                        focusedBorderColor = CineRed,
                        unfocusedBorderColor = BorderSlate
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (isError) {
                    Text(
                        text = "Please enter valid fields (Title, Year, Duration required).",
                        color = CineRed,
                        fontSize = 12.sp
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cancel_movie_button")
                    ) {
                        Text("Cancel", color = TextMediumContrast)
                    }

                    Button(
                        onClick = {
                            val year = releaseYearStr.toIntOrNull()
                            val duration = runtimeStr.toIntOrNull()
                            if (title.isNotBlank() && year != null && duration != null) {
                                onAddMovie(title, genre, year, duration, description)
                            } else {
                                isError = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CineRed),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_movie_button")
                    ) {
                        Text("Save Movie")
                    }
                }
            }
        }
    }
}

@Composable
fun MovieDetailLogDialog(
    movie: Movie,
    onDismiss: () -> Unit,
    onUpdateRating: (Int) -> Unit,
    onUpdateNotes: (String) -> Unit,
    onUpdateProgress: (Int) -> Unit,
    onToggleCategory: () -> Unit,
    onDeleteMovie: () -> Unit
) {
    var liveNotes by remember { mutableStateOf(movie.notes) }
    var currentProgressMinutes by remember(movie.minutesWatched) { mutableStateOf(movie.minutesWatched.toFloat()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            colors = CardDefaults.cardColors(containerColor = CharcoalDark),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderSlate)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Movie name header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = movie.title,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextHighContrast
                        )
                        Text(
                            text = "${movie.genre} • ${movie.releaseYear} • ${movie.runtimeMinutes} minutes",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMediumContrast
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Detail Panel",
                            tint = TextMediumContrast
                        )
                    }
                }

                // Plot description text
                Column {
                    Text(
                        text = "PLOT SUMMARY",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CineRed
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (movie.description.isNotBlank()) movie.description else "No movie summary logged yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextHighContrast
                    )
                }

                HorizontalDivider(color = BorderSlate)

                // WATCH STATUS / CATEGORY Selection group
                Column {
                    Text(
                        text = "WATCH STATUS / CATEGORY",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CineRed
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CharcoalCard)
                            .border(1.dp, BorderSlate, RoundedCornerShape(10.dp))
                            .height(44.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Want to Watch Option
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(if (!movie.watched) SciFiBlue.copy(alpha = 0.2f) else Color.Transparent)
                                .clickable { 
                                    if (movie.watched) {
                                        onToggleCategory()
                                    }
                                }
                                .testTag("detail_category_want_to_watch"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Want to Watch",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (!movie.watched) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = if (!movie.watched) SciFiBlue else TextMediumContrast
                            )
                        }

                        // Vertical Divider
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .fillMaxHeight()
                                .background(BorderSlate)
                        )

                        // Watched Option
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(if (movie.watched) CineRed.copy(alpha = 0.2f) else Color.Transparent)
                                .clickable { 
                                    if (!movie.watched) {
                                        onToggleCategory()
                                    }
                                }
                                .testTag("detail_category_watched"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Watched",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (movie.watched) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = if (movie.watched) CineRed else TextMediumContrast
                            )
                        }
                    }
                }

                HorizontalDivider(color = BorderSlate)

                // Star Rating Interface selector!
                Column {
                    Text(
                        text = "PERSONAL RATING",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CineRed
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (i in 1..5) {
                            val activeVal = i
                            IconButton(
                                onClick = { onUpdateRating(activeVal) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("rating_star_$activeVal")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Select rating $activeVal",
                                    tint = if (i <= movie.rating) GoldStar else BorderSlate,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }

                // Progress Slider (watching tracker)
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "VIEWING PROGRESS",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CineRed
                        )
                        Text(
                            text = "${currentProgressMinutes.toInt()} / ${movie.runtimeMinutes} min",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = if (currentProgressMinutes.toInt() >= movie.runtimeMinutes) CineRed else TextMediumContrast
                        )
                    }
                    Slider(
                        value = currentProgressMinutes,
                        onValueChange = { currentProgressMinutes = it },
                        onValueChangeFinished = { onUpdateProgress(currentProgressMinutes.toInt()) },
                        valueRange = 0f..movie.runtimeMinutes.toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = CineRed,
                            activeTrackColor = CineRed,
                            inactiveTrackColor = BorderSlate
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Log entry review/notes text box
                Column {
                    Text(
                        text = "CAPSULE REVIEW / NOTES",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CineRed
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = liveNotes,
                        onValueChange = {
                            liveNotes = it
                            onUpdateNotes(it)
                        },
                        placeholder = { Text("Add personal thoughts, actors, rewatched dates...", color = TextMediumContrast) },
                        maxLines = 5,
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextHighContrast,
                            unfocusedTextColor = TextHighContrast,
                            focusedBorderColor = CineRed,
                            unfocusedBorderColor = BorderSlate,
                            focusedContainerColor = CharcoalCard,
                            unfocusedContainerColor = CharcoalCard
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                HorizontalDivider(color = BorderSlate)

                // Delete Entry / Close Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDeleteMovie,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("delete_movie_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete movie entry",
                            tint = CineRed
                        )
                    }

                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = CineRed),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Finish Diary Log")
                    }
                }
            }
        }
    }
}

@Composable
fun GenreChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    activeColor: Color = RadiantAmber,
    inactiveColor: Color = CharcoalCard,
    selectedTextColor: Color = MidnightObsidian,
    unselectedTextColor: Color = TextMediumContrast,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) activeColor else inactiveColor)
            .border(
                width = 1.dp,
                color = if (isSelected) Color.Transparent else BorderSlate,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (isSelected) selectedTextColor else unselectedTextColor,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            fontSize = 12.sp
        )
    }
}
