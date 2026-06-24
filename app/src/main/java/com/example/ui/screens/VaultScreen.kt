package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.FavoriteMovieItem
import com.example.data.local.SavedPrescriptionItem
import com.example.data.local.WatchedMovieItem
import com.example.data.local.WatchlistItem
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.BurgundyAccent
import com.example.ui.viewmodel.VaultViewModel

@Composable
fun VaultScreen(
    viewModel: VaultViewModel,
    onNavigateToDetail: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val watchlist by viewModel.watchlist.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val history by viewModel.watchedHistory.collectAsState()
    val prescriptions by viewModel.prescriptions.collectAsState()

    var activeTab by remember { mutableStateOf(0) }
    val tabLabels = listOf("WATCHLIST", "FAVORITES", "HISTORY", "PRESCRIPTIONS")

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.FolderSpecial,
                contentDescription = null,
                tint = GoldAccent,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "YOUR MOVIE VAULT",
                style = MaterialTheme.typography.titleLarge,
                color = GoldAccent,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
        }
        Text(
            text = "Your private archive of personalized movie lists and saved film prescriptions.",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF999999),
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )

        ScrollableTabRow(
            selectedTabIndex = activeTab,
            containerColor = Color.Transparent,
            contentColor = GoldAccent,
            edgePadding = 0.dp,
            indicator = { tabPositions ->
                if (activeTab < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                        color = GoldAccent
                    )
                }
            },
            divider = { HorizontalDivider(color = Color(0xFF2A2A2A)) },
            modifier = Modifier.fillMaxWidth()
        ) {
            tabLabels.forEachIndexed { index, label ->
                Tab(
                    selected = activeTab == index,
                    onClick = { activeTab = index },
                    text = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    },
                    selectedContentColor = GoldAccent,
                    unselectedContentColor = Color(0xFF8E8E93),
                    modifier = Modifier.testTag("vault_tab_$index")
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier.weight(1f)
        ) {
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    fadeIn().togetherWith(fadeOut())
                },
                label = "VaultTabContent"
            ) { tab ->
                when (tab) {
                    0 -> WatchlistBlock(items = watchlist, onItemClick = onNavigateToDetail)
                    1 -> FavoritesBlock(items = favorites, onItemClick = onNavigateToDetail)
                    2 -> HistoryBlock(items = history, onItemClick = onNavigateToDetail)
                    else -> PrescriptionsBlock(
                        items = prescriptions,
                        onDelete = { viewModel.deletePrescription(it) },
                        onToggleFavorite = { id, isFav -> viewModel.toggleFavoritePrescription(id, isFav) }
                    )
                }
            }
        }
    }
}

// --- Sub-blocks ---

@Composable
fun WatchlistBlock(
    items: List<WatchlistItem>,
    onItemClick: (Int) -> Unit
) {
    if (items.isEmpty()) {
        EmptyVaultBanner("Watchlist is currently vacant", "Browse discovery tab to queue upcoming screenings.")
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items) { item ->
                WatchlistCard(item = item, onClick = { onItemClick(item.id) })
            }
            item { Spacer(modifier = Modifier.height(30.dp)) }
        }
    }
}

@Composable
fun FavoritesBlock(
    items: List<FavoriteMovieItem>,
    onItemClick: (Int) -> Unit
) {
    if (items.isEmpty()) {
        EmptyVaultBanner("No favorites recorded yet", "Bookmark deep personal masterpiece triggers in details pane.")
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items) { item ->
                FavoriteCard(item = item, onClick = { onItemClick(item.id) })
            }
            item { Spacer(modifier = Modifier.height(30.dp)) }
        }
    }
}

@Composable
fun HistoryBlock(
    items: List<WatchedMovieItem>,
    onItemClick: (Int) -> Unit
) {
    if (items.isEmpty()) {
        EmptyVaultBanner("No viewed capsules", "Log movies in detailed tabs to record user grades, reviews, and dialogue.")
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(items) { item ->
                HistoryCard(item = item, onClick = { onItemClick(item.id) })
            }
            item { Spacer(modifier = Modifier.height(30.dp)) }
        }
    }
}

@Composable
fun PrescriptionsBlock(
    items: List<SavedPrescriptionItem>,
    onDelete: (Int) -> Unit,
    onToggleFavorite: (Int, Boolean) -> Unit
) {
    if (items.isEmpty()) {
        EmptyVaultBanner("No saved clinical recipes", "Save diagnosis rolls inside the Cinematic Pharmacy portal.")
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(items) { item ->
                PrescriptionCard(item = item, onDelete = onDelete, onToggleFavorite = onToggleFavorite)
            }
            item { Spacer(modifier = Modifier.height(30.dp)) }
        }
    }
}

@Composable
fun EmptyVaultBanner(title: String, subtitle: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(40.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.AllInbox,
                contentDescription = null,
                tint = Color(0xFF444444),
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF8E8E93),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

// Cards Components

@Composable
fun WatchlistCard(
    item: WatchlistItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("watchlist_item_${item.id}"),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        border = BorderStroke(1.dp, Color(0xFF2E2E2E))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val url = if (!item.posterPath.isNullOrEmpty()) {
                if (item.posterPath.startsWith("http")) item.posterPath else "https://image.tmdb.org/t/p/w200${item.posterPath}"
            } else {
                "https://placeholder.pics/svg/200x300/1e1e1e/d4af37?text=${item.title.replace(" ", "+")}"
            }

            AsyncImage(
                model = url,
                contentDescription = null,
                modifier = Modifier
                    .width(50.dp)
                    .height(75.dp)
                    .clip(RoundedCornerShape(4.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Awaiting Diagnosis",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF8E8E93)
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color(0xFF8E8E93)
            )
        }
    }
}

@Composable
fun FavoriteCard(
    item: FavoriteMovieItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("favorite_item_${item.id}"),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        border = BorderStroke(1.dp, Color(0xFF2E2E2E))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val url = if (!item.posterPath.isNullOrEmpty()) {
                if (item.posterPath.startsWith("http")) item.posterPath else "https://image.tmdb.org/t/p/w200${item.posterPath}"
            } else {
                "https://placeholder.pics/svg/200x300/1e1e1e/d4af37?text=${item.title.replace(" ", "+")}"
            }

            AsyncImage(
                model = url,
                contentDescription = null,
                modifier = Modifier
                    .width(50.dp)
                    .height(75.dp)
                    .clip(RoundedCornerShape(4.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Favorite, contentDescription = null, tint = BurgundyAccent, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "True Masterpiece",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF8E8E93)
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color(0xFF8E8E93)
            )
        }
    }
}

@Composable
fun HistoryCard(
    item: WatchedMovieItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("history_item_${item.id}"),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        border = BorderStroke(1.dp, Color(0xFF2E2E2E))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            val url = if (!item.posterPath.isNullOrEmpty()) {
                if (item.posterPath.startsWith("http")) item.posterPath else "https://image.tmdb.org/t/p/w200${item.posterPath}"
            } else {
                "https://placeholder.pics/svg/200x300/1e1e1e/d4af37?text=${item.title.replace(" ", "+")}"
            }

            AsyncImage(
                model = url,
                contentDescription = null,
                modifier = Modifier
                    .width(60.dp)
                    .height(90.dp)
                    .clip(RoundedCornerShape(4.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    repeat(item.userRating) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    repeat(10 - item.userRating) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFF2E2E2E),
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${item.userRating}/10",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (!item.personalNotes.isNullOrEmpty()) {
                    Text(
                        text = "Notes: \"${item.personalNotes}\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCCCCCC),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        fontStyle = FontStyle.Italic
                    )
                }

                if (!item.favoriteQuotes.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Favorite Quote: \"${item.favoriteQuotes}\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = GoldAccent.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun PrescriptionCard(
    item: SavedPrescriptionItem,
    onDelete: (Int) -> Unit,
    onToggleFavorite: (Int, Boolean) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prescription_item_${item.id}"),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF161314)),
        border = BorderStroke(1.dp, if (item.isFavorite) GoldAccent else Color(0xFF2A2E2A))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PRESCRIPTION #${item.id}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Symptoms: ${item.symptoms}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row {
                    IconButton(onClick = { onToggleFavorite(item.id, !item.isFavorite) }) {
                        Icon(
                            imageVector = if (item.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (item.isFavorite) BurgundyAccent else Color.White
                        )
                    }
                    IconButton(onClick = { onDelete(item.id) }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = Color.Gray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.diagnosisReasoning,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Serif),
                color = Color(0xFFCCCCCC),
                maxLines = if (expanded) Int.MAX_VALUE else 2,
                overflow = if (expanded) TextOverflow.Clip else TextOverflow.Ellipsis,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val movieCount = item.movieIdsString.split(",").filter { it.isNotBlank() }.size
                Text(
                    text = "Contains $movieCount prescribed movies",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF8E8E93)
                )

                Text(
                    text = if (expanded) "COLLAPSE PRESCRIPTION" else "EXPAND PRESCRIPTION",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { expanded = !expanded }
                        .padding(4.dp)
                )
            }
        }
    }
}
