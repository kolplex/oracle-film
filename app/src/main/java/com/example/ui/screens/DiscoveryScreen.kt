package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import com.example.ui.viewmodel.ViewModelFactory
import com.example.ui.screens.MovieDetailScreen
import com.example.ui.viewmodel.DetailViewModel
import coil.compose.AsyncImage
import com.example.data.model.Movie
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.BurgundyAccent
import com.example.ui.viewmodel.CategoryUiState
import com.example.ui.viewmodel.HomeUiState
import com.example.ui.viewmodel.DiscoveryViewModel

data class DiscoveryCategoryData(
    val name: String,
    val icon: String,
    val gradientColors: List<Color>,
    val tagline: String
)

val categoriesList = listOf(
    DiscoveryCategoryData("Horror", "💀", listOf(Color(0xFF3F0B11), Color(0xFF160305)), "Spine-chilling masterpieces & pure dread"),
    DiscoveryCategoryData("Science Fiction", "🚀", listOf(Color(0xFF0C2540), Color(0xFF030D1B)), "Reality-bending explorations"),
    DiscoveryCategoryData("Mystery", "🔍", listOf(Color(0xFF27133C), Color(0xFF0F051A)), "Enigmatic cases & slow-burn whispers"),
    DiscoveryCategoryData("Crime", "🕵️", listOf(Color(0xFF292421), Color(0xFF13100E)), "Gritty noir & clinical underground syndicates"),
    DiscoveryCategoryData("Drama", "🎭", listOf(Color(0xFF3A1A22), Color(0xFF1A0A0F)), "Empathetic portraits of human condition"),
    DiscoveryCategoryData("Romance", "💖", listOf(Color(0xFF4C102C), Color(0xFF230513)), "Poetic chemistry & intense affection"),
    DiscoveryCategoryData("Comedy", "😂", listOf(Color(0xFF4A340C), Color(0xFF221603)), "Intelligent wit & exquisite humor"),
    DiscoveryCategoryData("Action", "💥", listOf(Color(0xFF4E1408), Color(0xFF220502)), "Kinetic choreography & high-octane thrills"),
    DiscoveryCategoryData("Animation", "🎨", listOf(Color(0xFF0F3935), Color(0xFF051C1A)), "Stunning visual magic & hand-drawn artistry"),
    DiscoveryCategoryData("Documentary", "📹", listOf(Color(0xFF1B2B30), Color(0xFF0A1317)), "Grounded narratives & raw reality"),
    DiscoveryCategoryData("Hidden Gems", "💎", listOf(Color(0xFF32280C), Color(0xFF1A1404)), "Overlooked cinematic treasures"),
    DiscoveryCategoryData("International Cinema", "🌐", listOf(Color(0xFF1E2836), Color(0xFF0C111A)), "Global perspective of visionary directors")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiscoveryScreen(
    viewModel: DiscoveryViewModel,
    onNavigateToDetail: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val localNavController = rememberNavController()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val categoryUiState by viewModel.categoryUiState.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()

    // Sync state if local backstack changes
    val currentBackStackEntry by localNavController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route
    LaunchedEffect(currentRoute) {
        if (currentRoute == "discovery_landing") {
            viewModel.selectCategory(null)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header & Search Block (always visible at top of Discovery screen)
                DiscoveryHeaderBlock(
                    searchQuery = searchQuery,
                    onSearchQueryChange = { viewModel.updateSearchQuery(it) }
                )

                if (searchQuery.isNotBlank()) {
                    // LIVE SEARCH VIEW FROM VIEWMODEL (TMDb FIRST)
                    SearchResultsView(
                        query = searchQuery,
                        filteredList = searchResults,
                        onNavigateToDetail = { movieId ->
                            localNavController.navigate("movie_detail/$movieId")
                        }
                    )
                } else {
                    NavHost(
                        navController = localNavController,
                        startDestination = "discovery_landing",
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable("discovery_landing") {
                            DiscoveryHomeView(
                                viewModel = viewModel,
                                onNavigateToCategory = { categoryName ->
                                    viewModel.selectCategory(categoryName)
                                    localNavController.navigate("category/$categoryName")
                                },
                                onNavigateToDetail = { movieId ->
                                    localNavController.navigate("movie_detail/$movieId")
                                }
                            )
                        }

                        composable("category/{categoryName}") { backStackEntry ->
                            val categoryName = backStackEntry.arguments?.getString("categoryName") ?: ""
                            CategoryDetailView(
                                categoryName = categoryName,
                                uiState = categoryUiState,
                                onBackPress = {
                                    localNavController.popBackStack()
                                },
                                onNavigateToDetail = { movieId ->
                                    localNavController.navigate("movie_detail/$movieId")
                                },
                                viewModel = viewModel
                            )
                        }

                        composable("movie_detail/{movieId}") { backStackEntry ->
                            val movieIdStr = backStackEntry.arguments?.getString("movieId") ?: "0"
                            val movieId = movieIdStr.toIntOrNull() ?: 0
                            val context = LocalContext.current
                            val detailViewModel: DetailViewModel = viewModel(
                                factory = ViewModelFactory(context.applicationContext)
                            )
                            MovieDetailScreen(
                                movieId = movieId,
                                viewModel = detailViewModel,
                                onBack = { localNavController.popBackStack() },
                                onNavigateToDetail = { nextId ->
                                    localNavController.navigate("movie_detail/$nextId") {
                                        popUpTo("movie_detail/$movieId") { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DiscoveryHeaderBlock(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Diamond,
                contentDescription = null,
                tint = GoldAccent,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "CINEMATIC ATLAS",
                style = MaterialTheme.typography.titleLarge,
                color = GoldAccent,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                fontSize = 18.sp
            )
        }
        Text(
            text = "Select your desired emotional catharsis or enter a premium category.",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF999999),
            modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Search title, director, category...", color = Color(0xFF666666), style = MaterialTheme.typography.bodyMedium) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("discovery_search_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GoldAccent,
                unfocusedBorderColor = Color(0xFF262123),
                focusedContainerColor = Color(0xFF141112),
                unfocusedContainerColor = Color(0xFF141112),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            shape = RoundedCornerShape(10.dp),
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
            trailingIcon = if (searchQuery.isNotEmpty()) {
                {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear search", tint = Color.Gray)
                    }
                }
            } else null,
            singleLine = true
        )
    }
}

// ----------------------------------------------------
// 1. DISCOVERY LANDING VIEW (SURROUNDED BY LISTSTATE SURVIVING RE-COMMISSIONS)
// ----------------------------------------------------
@Composable
fun DiscoveryHomeView(
    viewModel: DiscoveryViewModel,
    onNavigateToCategory: (String) -> Unit,
    onNavigateToDetail: (Int) -> Unit
) {
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = viewModel.homeScrollIndex,
        initialFirstVisibleItemScrollOffset = viewModel.homeScrollOffset
    )

    LaunchedEffect(listState) {
        snapshotFlow { Pair(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset) }
            .collect { (index, offset) ->
                viewModel.homeScrollIndex = index
                viewModel.homeScrollOffset = offset
            }
    }

    val homeUiState by viewModel.homeUiState.collectAsState()

    when (homeUiState) {
        is HomeUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = GoldAccent, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Formulating personalized aesthetic curations...",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }
        }
        is HomeUiState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = (homeUiState as HomeUiState.Error).message,
                        color = Color.Red,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.loadHomeContent() },
                        colors = ButtonDefaults.buttonColors(containerColor = BurgundyAccent)
                    ) {
                        Text("Retry Connection", color = Color.White)
                    }
                }
            }
        }
        is HomeUiState.Success -> {
            val state = homeUiState as HomeUiState.Success
            val featuredMovie = state.featuredMovie
            val hiddenGems = state.hiddenGems
            val popularMasterpieces = state.popularMasterpieces

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                contentPadding = PaddingValues(bottom = 30.dp)
            ) {
                // Spotlight Billboard banner
                if (featuredMovie != null) {
                    item {
                        FeaturedBillboard(
                            movie = featuredMovie,
                            onClick = { onNavigateToDetail(featuredMovie.id) }
                        )
                    }
                }

                // Horizontal visual categories grid
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "CHOOSE YOUR CATHARSIS",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp)
                        )

                        // Render Categories as horizontal scrolling elegant blocks
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(categoriesList) { cat ->
                                CategoryCard(
                                    category = cat,
                                    onClick = { onNavigateToCategory(cat.name) }
                                )
                            }
                        }
                    }
                }

                // Horizontal rail: Hidden Gems
                if (hiddenGems.isNotEmpty()) {
                    item {
                        MoviePosterRail(
                            title = "HIGH-FIDELITY HIDDEN TREASURES",
                            movies = hiddenGems,
                            onMovieClick = onNavigateToDetail
                        )
                    }
                }

                // Horizontal rail: Trending Popular Masterpieces
                if (popularMasterpieces.isNotEmpty()) {
                    item {
                        MoviePosterRail(
                            title = "TRENDING CINEMATIC REMEDIES",
                            movies = popularMasterpieces,
                            onMovieClick = onNavigateToDetail
                        )
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// 2. CATEGORY DETAIL EXPERIENCE VIEW (THE DYNAMIC RAIL ROWS)
// ----------------------------------------------------
@Composable
fun CategoryDetailView(
    categoryName: String,
    uiState: CategoryUiState,
    onBackPress: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    viewModel: DiscoveryViewModel
) {
    val categoryListState = rememberLazyListState(
        initialFirstVisibleItemIndex = viewModel.categoryScrollIndex,
        initialFirstVisibleItemScrollOffset = viewModel.categoryScrollOffset
    )

    LaunchedEffect(categoryListState) {
        snapshotFlow { Pair(categoryListState.firstVisibleItemIndex, categoryListState.firstVisibleItemScrollOffset) }
            .collect { (index, offset) ->
                viewModel.categoryScrollIndex = index
                viewModel.categoryScrollOffset = offset
            }
    }

    val catMeta = remember(categoryName) {
        categoriesList.firstOrNull { it.name == categoryName } ?: DiscoveryCategoryData(categoryName, "🌌", listOf(Color(0xFF141112), Color(0xFF0F0C0D)), "Cinematic remedies")
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Back Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            IconButton(
                onClick = onBackPress,
                modifier = Modifier
                    .background(Color(0xFF141112), RoundedCornerShape(20.dp))
                    .size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to main",
                    tint = GoldAccent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "${catMeta.icon} ${categoryName.uppercase()}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
                Text(
                    text = catMeta.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = GoldAccent,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (uiState) {
            is CategoryUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = GoldAccent, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Formulating aesthetic category curations...", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                }
            }
            is CategoryUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.message,
                        color = Color.Red,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            }
            is CategoryUiState.Success -> {
                LazyColumn(
                    state = categoryListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                    contentPadding = PaddingValues(bottom = 30.dp)
                ) {
                    // Rail 1: Trending
                    if (uiState.trending.isNotEmpty()) {
                        item {
                            MoviePosterRail(
                                title = "TRENDING ${categoryName.uppercase()}",
                                movies = uiState.trending,
                                onMovieClick = onNavigateToDetail
                            )
                        }
                    }

                    // Rail 2: Psychological / Top Rated
                    if (uiState.psychologicalOrTop.isNotEmpty()) {
                        item {
                            MoviePosterRail(
                                title = "PSYCHOLOGICAL ${categoryName.uppercase()}",
                                movies = uiState.psychologicalOrTop,
                                onMovieClick = onNavigateToDetail
                            )
                        }
                    }

                    // Rail 3: Classics
                    if (uiState.classics.isNotEmpty()) {
                        item {
                            MoviePosterRail(
                                title = "${categoryName.uppercase()} CLASSICS",
                                movies = uiState.classics,
                                onMovieClick = onNavigateToDetail
                            )
                        }
                    }

                    // Rail 4: Cult Favorites
                    if (uiState.cultFavorites.isNotEmpty()) {
                        item {
                            MoviePosterRail(
                                title = "CULT HORROR CHOICES",
                                movies = uiState.cultFavorites,
                                onMovieClick = onNavigateToDetail
                            )
                        }
                    }

                    // Rail 5: Hidden Gems
                    if (uiState.hiddenGems.isNotEmpty()) {
                        item {
                            MoviePosterRail(
                                title = "HIDDEN ${categoryName.uppercase()} GEMS",
                                movies = uiState.hiddenGems,
                                onMovieClick = onNavigateToDetail
                            )
                        }
                    }

                    // Rail 6: New Releases
                    if (uiState.newReleases.isNotEmpty()) {
                        item {
                            MoviePosterRail(
                                title = "NEW ${categoryName.uppercase()} RELEASES",
                                movies = uiState.newReleases,
                                onMovieClick = onNavigateToDetail
                            )
                        }
                    }
                    
                    if (uiState.trending.isEmpty() && uiState.psychologicalOrTop.isEmpty() && uiState.classics.isEmpty() && uiState.cultFavorites.isEmpty() && uiState.hiddenGems.isEmpty() && uiState.newReleases.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 50.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No formulas registered for this therapeutic category.", color = Color.Gray)
                            }
                        }
                    }
                }
            }
            else -> {}
        }
    }
}

// ----------------------------------------------------
// 3. SEARCH RESULTS LIST VIEW
// ----------------------------------------------------
@Composable
fun SearchResultsView(
    query: String,
    filteredList: List<Movie>,
    onNavigateToDetail: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "MATCHES FOR \"${query.uppercase()}\"",
            style = MaterialTheme.typography.labelSmall,
            color = GoldAccent,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 12.dp)
        )

        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.SearchOff,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "No clinical matching remedies found.",
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 30.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filteredList) { movie ->
                    CompactDiscoveryBlock(
                        movie = movie,
                        onClick = { onNavigateToDetail(movie.id) }
                    )
                }
            }
        }
    }
}

// ----------------------------------------------------
// STYLED REUSABLE BLOCKS & CARD DESIGN
// ----------------------------------------------------
@Composable
fun CategoryCard(
    category: DiscoveryCategoryData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(180.dp)
            .height(115.dp)
            .clickable(onClick = onClick)
            .testTag("category_card_${category.name}"),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFF231F21))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(category.gradientColors))
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = category.icon,
                        fontSize = 26.sp
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowOutward,
                        contentDescription = null,
                        tint = GoldAccent.copy(alpha = 0.8f),
                        modifier = Modifier.size(16.dp)
                    )
                }

                Column {
                    Text(
                        text = category.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        fontSize = 15.sp,
                        lineHeight = 18.sp
                    )
                    Text(
                        text = category.tagline,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCCCCCC),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 9.sp
                    )
                }
            }
        }
    }
}

@Composable
fun MoviePosterRail(
    title: String,
    movies: List<Movie>,
    onMovieClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = GoldAccent,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(movies) { movie ->
                MoviePosterRailItem(
                    movie = movie,
                    onClick = { onMovieClick(movie.id) }
                )
            }
        }
    }
}

@Composable
fun MoviePosterRailItem(
    movie: Movie,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(135.dp)
            .clickable(onClick = onClick)
            .testTag("movie_rail_item_${movie.id}"),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF141112)),
        border = BorderStroke(1.dp, Color(0xFF232021))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
            ) {
                AsyncImage(
                    model = movie.fullPosterUrl,
                    contentDescription = movie.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Bottom shadow scrim
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                            )
                        )
                )

                if (movie.isHiddenGem) {
                    Surface(
                        color = BurgundyAccent,
                        shape = RoundedCornerShape(bottomEnd = 4.dp),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "GEM",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(10.dp)
            ) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = movie.releaseYear,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF8E8E93),
                        fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(10.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = String.format("%.1f", movie.voteAverage),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FeaturedBillboard(
    movie: Movie,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(290.dp)
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = movie.fullBackdropUrl,
            contentDescription = "Featured Billboard",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Netflix style dark gradient overlays (top-to-bottom and bottom-to-top)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x99070506),
                            Color(0x22070506),
                            Color(0xFF0F0A0D)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(Color(0xFF4C0815), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = GoldAccent,
                    modifier = Modifier.size(10.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "FEATURED SPOUT",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = movie.title.uppercase(),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp,
                fontSize = 24.sp,
                lineHeight = 28.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = movie.releaseYear,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFCCCCCC),
                    fontWeight = FontWeight.Bold
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = GoldAccent,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = String.format("%.1f", movie.voteAverage),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "${movie.runtime ?: 120} MIN",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFCCCCCC)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.height(36.dp),
                contentPadding = PaddingValues(horizontal = 14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "VIEW BLUEPRINT",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}

@Composable
fun CompactDiscoveryBlock(
    movie: Movie,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("discovery_block_${movie.id}"),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF141112)),
        border = BorderStroke(1.dp, Color(0xFF232021))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = movie.fullPosterUrl,
                contentDescription = null,
                modifier = Modifier
                    .width(80.dp)
                    .height(115.dp)
                    .clip(RoundedCornerShape(6.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Directed by: ${movie.director ?: "Unknown"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF8E8E93),
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = String.format("%.1f", movie.voteAverage),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(Color(0xFF23171B), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = movie.releaseYear,
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = movie.genres.take(2).joinToString(", "),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF817E86),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
