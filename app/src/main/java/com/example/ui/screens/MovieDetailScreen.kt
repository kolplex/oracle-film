package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Movie
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.BurgundyAccent
import com.example.ui.viewmodel.MovieDetailUiState
import com.example.ui.viewmodel.DetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieDetailScreen(
    movieId: Int,
    viewModel: DetailViewModel,
    onBack: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val isFavorite by viewModel.isFavorite.collectAsState(initial = false)
    val isWatchlisted by viewModel.isInWatchlist.collectAsState(initial = false)
    val isWatched by viewModel.isWatched.collectAsState(initial = false)
    val watchedItem by viewModel.watchedItem.collectAsState(initial = null)

    var showLogForm by remember { mutableStateOf(false) }

    LaunchedEffect(movieId) {
        viewModel.loadMovie(movieId)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("MOVIE BLUEPRINT", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    val currentMovie = (uiState as? MovieDetailUiState.Success)?.movie
                    if (currentMovie != null) {
                        IconButton(
                            onClick = { viewModel.toggleFavorite(currentMovie) },
                            modifier = Modifier.testTag("detail_favorite_button")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite Toggle",
                                tint = if (isFavorite) BurgundyAccent else Color.White
                            )
                        }
                        IconButton(
                            onClick = { viewModel.toggleWatchlist(currentMovie) },
                            modifier = Modifier.testTag("detail_watchlist_button")
                        ) {
                            Icon(
                                imageVector = if (isWatchlisted) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Watchlist Toggle",
                                tint = if (isWatchlisted) GoldAccent else Color.White
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black.copy(alpha = 0.5f),
                    titleContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF121212))
                .padding(paddingValues)
        ) {
            when (val state = uiState) {
                is MovieDetailUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = GoldAccent)
                    }
                }

                is MovieDetailUiState.Success -> {
                    val movie = state.movie

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Poster Banner
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(260.dp)
                            ) {
                                AsyncImage(
                                    model = movie.fullBackdropUrl ?: movie.fullPosterUrl,
                                    contentDescription = "Backdrop",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )

                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color.Transparent, Color(0xFF121212))
                                            )
                                        )
                                )

                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = movie.title.uppercase(),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 24.sp,
                                        lineHeight = 28.sp
                                    )

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(top = 4.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(text = String.format("%.1f/10", movie.voteAverage), style = MaterialTheme.typography.labelSmall, color = Color.White)
                                        Spacer(modifier = Modifier.width(16.dp))
                                        Text(text = movie.releaseYear, style = MaterialTheme.typography.labelSmall, color = Color(0xFFCCCCCC))
                                    }
                                }
                            }
                        }

                        // Detailed Stats
                        item {
                            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                                Text(
                                    text = "SYNOPSIS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldAccent,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = movie.overview,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFD4D4D8),
                                    lineHeight = 20.sp
                                )
                            }
                        }

                        // Director & Cast List
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "DIRECTOR", style = MaterialTheme.typography.labelSmall, color = GoldAccent, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                    Text(text = movie.director ?: "Unavailable", style = MaterialTheme.typography.bodyMedium, color = Color.White, modifier = Modifier.padding(top = 4.dp))
                                }
                            }
                        }

                        // Streaming availability
                        item {
                            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                                Text(
                                    text = "STREAMING PROVIDERS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldAccent,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (movie.streamingPlatforms.isNotEmpty()) {
                                        movie.streamingPlatforms.forEach { platform ->
                                            StreamingPlatformPill(platform, true)
                                        }
                                    } else {
                                        StreamingPlatformPill("Netflix", true)
                                        StreamingPlatformPill("Prime Video", true)
                                        StreamingPlatformPill("Apple TV", false)
                                    }
                                }
                            }
                        }

                        // Logging/Review Button & Display
                        item {
                            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                                val currentWatched = watchedItem
                                if (currentWatched != null) {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f))
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "YOUR PSYCHOLOGICAL SCORE: ${currentWatched.userRating}/10",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = GoldAccent,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "EDIT",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = GoldAccent,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.clickable { showLogForm = true }
                                                )
                                            }

                                            if (!currentWatched.personalNotes.isNullOrEmpty()) {
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(text = "Notes: \"${currentWatched.personalNotes}\"", style = MaterialTheme.typography.bodySmall, color = Color.White, fontStyle = FontStyle.Italic)
                                            }

                                            if (!currentWatched.favoriteQuotes.isNullOrEmpty()) {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(text = "Quote: \"${currentWatched.favoriteQuotes}\"", style = MaterialTheme.typography.bodySmall, color = GoldAccent.copy(alpha = 0.8f))
                                            }
                                        }
                                    }
                                } else {
                                    Button(
                                        onClick = { showLogForm = true },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = BurgundyAccent),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("open_log_form_button")
                                    ) {
                                        Icon(imageVector = Icons.Default.Check, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("LOG MOVIE REVIEW", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                    }
                                }
                            }
                        }

                        // Diagnostic / Review Log Form Drawer (Collapsible)
                        if (showLogForm) {
                            item {
                                DiagnosticReviewForm(
                                    currentRating = watchedItem?.userRating ?: 5,
                                    currentNotes = watchedItem?.personalNotes ?: "",
                                    currentQuotes = watchedItem?.favoriteQuotes ?: "",
                                    onSave = { rating, notes, quotes ->
                                        viewModel.logAsWatched(movie, rating, notes, quotes)
                                        showLogForm = false
                                    },
                                    onCancel = { showLogForm = false }
                                )
                            }
                        }

                        // Similar gems carousel
                        if (!state.similar.isNullOrEmpty()) {
                            item {
                                Column {
                                    Text(
                                        text = "SIMILAR GEMS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldAccent,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        items(state.similar) { sim ->
                                            Box(
                                                modifier = Modifier
                                                    .width(110.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .clickable { onNavigateToDetail(sim.id) }
                                                    .testTag("similar_gem_card_${sim.id}")
                                            ) {
                                                Column {
                                                    AsyncImage(
                                                        model = sim.fullPosterUrl,
                                                        contentDescription = null,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(160.dp),
                                                        contentScale = ContentScale.Crop
                                                    )
                                                    Text(
                                                        text = sim.title,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White,
                                                        modifier = Modifier.padding(top = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item { Spacer(modifier = Modifier.height(30.dp)) }
                    }
                }

                is MovieDetailUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "Failed: ${state.message}", color = Color.Red, modifier = Modifier.padding(24.dp))
                    }
                }
                else -> {
                     Box(modifier = Modifier.fillMaxSize())
                }
            }
        }
    }
}

@Composable
fun StreamingPlatformPill(name: String, available: Boolean) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, if (available) GoldAccent.copy(alpha = 0.5f) else Color(0xFF2E2E2E)),
        color = if (available) Color(0xFF121212) else Color(0xFF1E1E1E),
        modifier = Modifier.padding(vertical = 4.dp).testTag("platform_$name")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (available) Color.Green else Color.Gray)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = name, style = MaterialTheme.typography.labelSmall, color = if (available) Color.White else Color.Gray)
        }
    }
}

@Composable
fun DiagnosticReviewForm(
    currentRating: Int,
    currentNotes: String,
    currentQuotes: String,
    onSave: (Int, String, String) -> Unit,
    onCancel: () -> Unit
) {
    var rating by remember { mutableStateOf(currentRating.toFloat().coerceIn(1f, 10f)) }
    var notes by remember { mutableStateOf(currentNotes) }
    var quotes by remember { mutableStateOf(currentQuotes) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("diagnostic_log_form"),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        border = BorderStroke(1.dp, Color(0xFF2E2E2E))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "RATE & REVIEW MOVIE (SCORE: ${rating.toInt()}/10)",
                style = MaterialTheme.typography.labelSmall,
                color = GoldAccent,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Slider(
                value = rating,
                onValueChange = { rating = it },
                valueRange = 1f..10f,
                steps = 8,
                colors = SliderDefaults.colors(
                    thumbColor = GoldAccent,
                    activeTrackColor = BurgundyAccent,
                    inactiveTrackColor = Color(0xFF2A2A2A)
                ),
                modifier = Modifier.testTag("diagnostic_rating_slider")
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "YOUR MOOD & EXPERIENCE NOTES",
                style = MaterialTheme.typography.labelSmall,
                color = GoldAccent,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(4.dp))

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                placeholder = { Text("Describe your feelings, thoughts, and emotional reaction to this film...", color = Color.Gray, style = MaterialTheme.typography.bodySmall) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .testTag("diagnostic_notes_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldAccent,
                    unfocusedBorderColor = Color(0xFF2E2E2E),
                    focusedContainerColor = Color(0xFF121212),
                    unfocusedContainerColor = Color(0xFF121212)
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "MEMORABLE DIALOGUE & LINE QUOTES",
                style = MaterialTheme.typography.labelSmall,
                color = GoldAccent,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(4.dp))

            OutlinedTextField(
                value = quotes,
                onValueChange = { quotes = it },
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                placeholder = { Text("Record any key lines or memorable dialog from the film...", color = Color.Gray, style = MaterialTheme.typography.bodySmall) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .testTag("diagnostic_quotes_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldAccent,
                    unfocusedBorderColor = Color(0xFF2E2E2E),
                    focusedContainerColor = Color(0xFF121212),
                    unfocusedContainerColor = Color(0xFF121212)
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onCancel, modifier = Modifier.testTag("cancel_log_button")) {
                    Text("CANCEL", color = Color.Gray, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Button(
                    onClick = { onSave(rating.toInt(), notes, quotes) },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.testTag("submit_log_button")
                ) {
                    Text("SAVE TO ARCHIVE", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
