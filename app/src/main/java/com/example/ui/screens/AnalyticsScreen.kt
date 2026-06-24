package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.BurgundyAccent
import com.example.ui.viewmodel.AnalyticsViewModel
import com.example.ui.viewmodel.HeatmapMovieData

@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.analyticsState.collectAsState()
    var selectedHeatmapMovie by remember { mutableStateOf<HeatmapMovieData?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Analytics,
                    contentDescription = null,
                    tint = GoldAccent,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "YOUR MOOD METRICS",
                    style = MaterialTheme.typography.titleLarge,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
            }
            Text(
                text = "Track your dynamic mood metrics, review statistics, and cognitive archetype.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF999999),
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // Active Archetype Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("archetype_analytics_card"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GoldAccent),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF221619), Color(0xFF121212))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(28.dp).padding(bottom = 6.dp)
                        )
                        Text(
                            text = "YOUR MOOD ARCHETYPE",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF8E8E93),
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = state.activeArchetype,
                            style = MaterialTheme.typography.displayMedium,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        Text(
                            text = getArchetypeDescription(state.activeArchetype),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = FontFamily.Serif,
                                fontStyle = FontStyle.Italic
                             ),
                            color = Color(0xFFCCCCCC),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }

        if (state.totalMoviesWatched == 0) {
            item {
                Card(
                     modifier = Modifier.fillMaxWidth(),
                     colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1014)),
                     border = BorderStroke(1.dp, BurgundyAccent.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Showing provisional stats loaded from your onboarding choices. Rate films inside Movie Details to compile your real-time cinema soul map and refine your dynamic archetype!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE5DDD5),
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        // Metrics Grid (diagnosed, average rating, watch time)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricGridItem(
                    title = "FILMS REVIEWED",
                    value = "${state.totalMoviesWatched}",
                    icon = Icons.Default.Visibility,
                    tint = GoldAccent,
                    modifier = Modifier.weight(1f)
                )
                MetricGridItem(
                    title = "AVERAGE GRADE",
                    value = if (state.totalMoviesWatched == 0) "N/A" else String.format("%.1f/10", state.averageRating),
                    icon = Icons.Default.Star,
                    tint = GoldAccent,
                    modifier = Modifier.weight(1f)
                )
                MetricGridItem(
                    title = "SCREEN TIME",
                    value = "${state.totalWatchTimeMinutes / 60} hrs",
                    icon = Icons.Default.HourglassEmpty,
                    tint = GoldAccent,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Sector of Genre Balance
        item {
            Text(
                text = "YOUR GENRE BREAKDOWN",
                style = MaterialTheme.typography.labelMedium,
                color = GoldAccent,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        if (state.favoriteGenres.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Log movie ratings in your Vault or Movie Details to view your custom genre breakdown.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }
        } else {
            items(state.favoriteGenres) { stat ->
                GenreDistributionRow(stat = stat)
            }
        }

        // --- CATALOG UTILIZATION CARD ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF161415)),
                border = BorderStroke(1.dp, Color(0xFF262324))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ORACLE CATALOG UTILIZATION",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = String.format("%.1f%%", state.catalogUtilizationRate),
                                style = MaterialTheme.typography.headlineLarge,
                                color = GoldAccent,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "of our curated movie library has been awakened by your prescriptions and history.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFCCCCCC)
                            )
                        }
                        
                        Box(
                            modifier = Modifier.size(64.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                progress = { state.catalogUtilizationRate / 100f },
                                modifier = Modifier.fillMaxSize(),
                                color = BurgundyAccent,
                                strokeWidth = 6.dp,
                                trackColor = Color(0xFF2E2E2E)
                            )
                        }
                    }
                }
            }
        }

        // --- CATALOG RESONANCE HEATMAP GRID ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF100F10)),
                border = BorderStroke(1.dp, Color(0xFF2A2A2A))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "CINEMATIC RESONANCE HEATMAP",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = "Visualizing the recommended temperature of all curated movies in our catalog. Tap any node to decode the movie's identity and recommendation frequency.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF8E8E93),
                        modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                    )

                    // Draw our 102 catalog matrix grid (chunked in rows of 12 for compact spacing)
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        state.catalogHeatmapData.chunked(12).forEach { rowNodes ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                rowNodes.forEach { node ->
                                    val isSelected = selectedHeatmapMovie?.movieId == node.movieId
                                    val nodeColor = when {
                                        node.recommendationCount == 0 -> Color(0xFF1E1C1F)       // Deep slate (cold)
                                        node.recommendationCount == 1 -> Color(0xFF634A2E)       // Warm bronze shadow
                                        node.recommendationCount == 2 -> Color(0xFF946E3A)       // Medium copper glow
                                        node.recommendationCount == 3 -> GoldAccent            // Bright Gold
                                        else -> Color(0xFFCF1B3E)                                // Flame crimson (very hot!)
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(nodeColor)
                                            .border(
                                                BorderStroke(
                                                    if (isSelected) 1.5.dp else 0.dp,
                                                    if (isSelected) Color.White else Color.Transparent
                                                ),
                                                RoundedCornerShape(3.dp)
                                            )
                                            .clickable {
                                                selectedHeatmapMovie = if (isSelected) null else node
                                            }
                                            .testTag("heatmap_node_${node.movieId}")
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Node tooltip card showing which movie is selected
                    AnimatedVisibility(
                        visible = selectedHeatmapMovie != null,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        val mNode = selectedHeatmapMovie
                        if (mNode != null) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1819)),
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = mNode.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "${mNode.recommendationCount} PRESCRIPTIONS",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Primary Genre: ${mNode.genre}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF8E8E93)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (mNode.recommendationCount == 0) {
                                            "This movie remains in standard storage. Formulate more symptoms matching its genre (${mNode.genre}) to awaken it."
                                        } else {
                                            "This movie is an active pharmaceutical substance, serving as medicine in your profile."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFCCCCCC)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- TOP PRESCRIBED REMEDIES ---
        if (state.topPrescribedMovies.isNotEmpty()) {
            item {
                Text(
                    text = "TOP RECURRENT PRESCRIPTIONS",
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
            items(state.topPrescribedMovies) { itemStat ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
                    border = BorderStroke(1.dp, Color(0xFF2D2D2D))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = itemStat.movie.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${itemStat.movie.releaseYear} • ${itemStat.movie.genres.joinToString()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF8E8E93)
                            )
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = BurgundyAccent)
                        ) {
                            Text(
                                text = "${itemStat.count}x Prescribed",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(30.dp)) }
    }
}

@Composable
fun MetricGridItem(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(100.dp)
            .testTag("metric_${title.lowercase().replace(" ", "_")}"),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        border = BorderStroke(1.dp, Color(0xFF2E2E2E))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )

            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF8E8E93),
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun GenreDistributionRow(
    stat: com.example.ui.viewmodel.GenreStat,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("genre_stat_${stat.genreName.lowercase().replace(" ", "_")}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stat.genreName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = "${stat.percentage}% (${stat.count})",
                style = MaterialTheme.typography.labelSmall,
                color = GoldAccent,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        LinearProgressIndicator(
            progress = { stat.percentage.toFloat() / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = BurgundyAccent,
            trackColor = Color(0xFF2A2A2A)
        )
    }
}

// Helpers
private fun getArchetypeDescription(archetype: String): String {
    return when (archetype) {
        "The Midnight Shaman" -> "You operate in the eerie shadows of psychological horrors and thrills, extracting vital truths from raw fear."
        "The Stardust Voyager" -> "Your soul sails through high cosmic science fiction, questioning spatial limits, time bends, and human synthetic definitions."
        "The Romantic Realist" -> "You seek human connection in deep romantic dramas, appreciating emotional details and realistic structural bonds."
        "The Cryptic Investigator" -> "You dismantle mysteries and thrillers in real time, treating celluloid structures as intellectual riddles."
        "The Melodic Escapist" -> "You allow music and melodic soundscapes to guide your heart, floating into safe visual symphonies."
        "The Curated Connoisseur" -> "You maintain a highly specific library of masterpieces, viewing films as rare pieces of vintage collector items."
        "The Visionary Academic" -> "You seek structural beauty, political subtexts, and director methodologies under high academic critique."
        else -> "You are a versatile, curious spectator of the silver arts, exploring multiple timelines with wide, spiritual interest."
    }
}
