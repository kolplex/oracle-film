package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.BurgundyAccent
import com.example.ui.viewmodel.OnboardingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onOnboardingComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedGenres by viewModel.selectedGenres.collectAsState()
    val stepIndex by viewModel.currentGreetingIndex.collectAsState()

    val availableGenres = listOf(
        "Action", "Adventure", "Animation", "Comedy", "Crime",
        "Documentary", "Drama", "Fantasy", "Horror", "Music",
        "Mystery", "Romance", "Science Fiction", "Thriller", "War"
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color(0xFF070506)
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Full Screen Cinematic Backdrop (Blade Runner 2049 Sunrise / Sci-fi glow)
            AsyncImage(
                model = "https://image.tmdb.org/t/p/w1280/ilR6g7936r6d2G2b0zS06Hm67KX.jpg",
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                alpha = 0.5f // Blended with custom background colors
            )

            // Netflix/MUBI style dark cinematic gradient masking
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x77070506),
                                Color(0xDD070506),
                                Color(0xFF070506)
                            )
                        )
                    )
            )

            // Decorative gold/red ambient blur colors at bottom/mid
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                BurgundyAccent.copy(alpha = 0.15f),
                                Color.Transparent
                            ),
                            radius = 600f
                        )
                    )
            )

            AnimatedContent(
                targetState = stepIndex,
                transitionSpec = {
                    fadeIn().togetherWith(fadeOut())
                },
                label = "OnboardingSteps",
                modifier = Modifier.fillMaxSize()
            ) { step ->
                when (step) {
                    0 -> OnboardingWelcomeStep(onNext = { viewModel.nextStep() })
                    1 -> OnboardingGenresStep(
                        availableGenres = availableGenres,
                        selectedGenres = selectedGenres,
                        onGenreToggle = { viewModel.toggleGenre(it) },
                        onNext = { viewModel.nextStep() }
                    )
                    else -> OnboardingFinalizeStep(
                        selectedCount = selectedGenres.size,
                        onComplete = {
                            viewModel.completeOnboarding(onOnboardingComplete)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun OnboardingDictionaryCard(plainText: String, protocolText: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF141112), RoundedCornerShape(10.dp))
            .border(
                BorderStroke(
                    1.dp,
                    Color(0xFF262123)
                ),
                RoundedCornerShape(10.dp)
            )
            .padding(vertical = 14.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF23171B)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = GoldAccent,
                modifier = Modifier.size(18.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(14.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = plainText,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = protocolText,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF8E8E93),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
        
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = GoldAccent.copy(alpha = 0.5f),
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
fun OnboardingWelcomeStep(
    onNext: () -> Unit
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Spacer(modifier = Modifier.height(30.dp))

            // Premium Apothecary Badge
            Row(
                modifier = Modifier
                    .background(Color(0xFF141112), RoundedCornerShape(50.dp))
                    .border(BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)), RoundedCornerShape(50.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(GoldAccent)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "CINEMATIC COGNITIVE RX PROTOCOL",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Main Brand Title
            Text(
                text = "FILM ORACLE",
                style = MaterialTheme.typography.displayMedium,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 8.sp,
                textAlign = TextAlign.Center
            )

            Text(
                text = "The AI-Powered Emotional Pharmacy",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                ),
                color = GoldAccent,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
                textAlign = TextAlign.Center
            )

            // Divider line
            Box(
                modifier = Modifier
                    .width(60.dp)
                    .height(1.dp)
                    .background(GoldAccent.copy(alpha = 0.6f))
                    .padding(bottom = 20.dp)
            )
            
            Spacer(modifier = Modifier.height(8.dp))

            // Structured content block in place of long paragraph
            Row(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .background(Color(0xFF0F0D0E), RoundedCornerShape(12.dp))
                    .border(BorderStroke(1.dp, Color(0xFF1E191B)), RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = GoldAccent,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Tell the Oracle how you feel in plain language. We translate emotional states into bespoke filmic remedies designed for mental calibration.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFE5DDD5),
                    lineHeight = 20.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Visual layout of features/dual-layer explanation
            Text(
                text = "EMOTIONAL CALIBRATION CHANNELS",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF8E8E93),
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OnboardingDictionaryCard(
                    plainText = "Exhausted or Burning Out?",
                    protocolText = "MENTAL REJUVENATION THERAPY",
                    icon = Icons.Default.LocalPharmacy
                )
                OnboardingDictionaryCard(
                    plainText = "Stuck in a Creative Rut?",
                    protocolText = "COGNITIVE SPARKS PROTOCOL",
                    icon = Icons.Default.AutoAwesome
                )
                OnboardingDictionaryCard(
                    plainText = "Struggling with Boredom?",
                    protocolText = "AESTHETIC WONDER CURE",
                    icon = Icons.Default.Recommend
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = onNext,
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .widthIn(min = 240.dp)
                    .height(52.dp)
                    .testTag("onboarding_welcome_next"),
                contentPadding = PaddingValues(horizontal = 24.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "COMMENCE PROTOCOL",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun OnboardingGenresStep(
    availableGenres: List<String>,
    selectedGenres: Set<String>,
    onGenreToggle: (String) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "CHOOSE YOUR PREFERRED GENRES",
            style = MaterialTheme.typography.titleMedium,
            color = GoldAccent,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )

        Text(
            text = "Select genres that align with your taste profile. This helps the Film Oracle generate custom recommendations tailored to your cinematic taste from day one.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFCCCCCC),
            modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(availableGenres) { genre ->
                val isSelected = selectedGenres.contains(genre)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onGenreToggle(genre) }
                        .testTag("genre_chip_$genre"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color(0xFF4C0815) else Color(0x441E1E1E)
                    ),
                    border = BorderStroke(
                        width = 1.2.dp,
                        color = if (isSelected) GoldAccent else Color(0x44FFFFFF)
                    )
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = genre.uppercase(),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else Color(0xFFBBBBBB),
                            letterSpacing = 0.5.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onNext,
            enabled = selectedGenres.isNotEmpty(),
            colors = ButtonDefaults.buttonColors(
                containerColor = GoldAccent,
                disabledContainerColor = Color(0xFF222222)
            ),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("onboarding_genres_next")
        ) {
            Text(
                text = if (selectedGenres.isEmpty()) "CHOOSE AT LEAST ONE GENRE" else "CONFIRM GENRE SELECTION",
                color = if (selectedGenres.isEmpty()) Color(0xFF8E8E93) else Color.Black,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
fun OnboardingFinalizeStep(
    selectedCount: Int,
    onComplete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Recommend,
            contentDescription = "Matched",
            modifier = Modifier
                .size(72.dp)
                .padding(bottom = 12.dp),
            tint = GoldAccent
        )

        Text(
            text = "PROFILE SETUP COMPLETED",
            style = MaterialTheme.typography.titleLarge,
            color = GoldAccent,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Your custom taste profile is ready.",
            style = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Serif),
            color = Color.White,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
            textAlign = TextAlign.Center
        )

        Text(
            text = "With your $selectedCount favorite genres established, the Film Oracle is ready to prescribe tailored movie remedies. As you view recommended movies and log your feedback, your personalized metrics & mood tracker will update dynamically.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFCCCCCC),
            textAlign = TextAlign.Center,
            lineHeight = 22.sp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .padding(bottom = 32.dp)
        )

        Button(
            onClick = onComplete,
            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .widthIn(min = 220.dp)
                .height(52.dp)
                .testTag("onboarding_complete_button")
        ) {
            Text(
                text = "ENTER FILM ORACLE",
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
    }
}
