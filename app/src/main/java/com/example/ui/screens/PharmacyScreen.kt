package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.BurgundyAccent
import com.example.ui.viewmodel.PharmacyUiState
import com.example.ui.viewmodel.PharmacyViewModel
import com.example.ui.viewmodel.PrescribedMovie
import com.example.data.model.Movie

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PharmacyScreen(
    viewModel: PharmacyViewModel,
    onNavigateToDetail: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val customSymptoms by viewModel.customSymptoms.collectAsState()
    val selectedSymptoms by viewModel.selectedSymptoms.collectAsState()
    val focusManager = LocalFocusManager.current

    val preselectedTags = listOf(
        "Feeling stressed? • Mental Burnout Protocol",
        "Need inspiration? • Creative Drought Treatment",
        "Feeling lonely? • Emotional Isolation Remedy",
        "Want a good cry? • Catharsis Protocol",
        "Questioning life? • Existential Dread Probe",
        "Feeling heartbroken? • Aching Heart Remedy",
        "Need to focus? • Deep Focus Elixir",
        "Feeling down? • Melancholy Antidote",
        "Need excitement? • Thrill Deprivation Treatment",
        "Want to escape? • Cosmic Wanderlust Infusion",
        "Feeling bored? • Divine Boredom Therapy"
    )

    var hasSavedCurrent by remember { mutableStateOf(false) }

    // Reset saved lock when state changes back to idle/new success
    LaunchedEffect(uiState) {
        if (uiState !is PharmacyUiState.Success) {
            hasSavedCurrent = false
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
            AnimatedContent(
                targetState = uiState,
                transitionSpec = {
                    fadeIn().togetherWith(fadeOut())
                },
                label = "PharmacyStates"
            ) { state ->
                when (state) {
                    is PharmacyUiState.Idle -> {
                        LazyColumn(
                            modifier = Modifier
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
                                        imageVector = Icons.Default.LocalPharmacy,
                                        contentDescription = "Pharmacy",
                                        tint = GoldAccent,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "CINEMATIC PHARMACY",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = GoldAccent,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.5.sp
                                    )
                                }

                                Text(
                                    text = "Select active mood ingredients or describe how you feel to formulate instant targeted film prescriptions.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF999999),
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }

                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF161415)),
                                    border = BorderStroke(1.dp, Color(0xFF262324))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp)
                                    ) {
                                        Text(
                                            text = "ACTIVE INGREDIENTS • MOOD FACTORS",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = GoldAccent,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))

                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            preselectedTags.forEach { tag ->
                                                val isSelected = selectedSymptoms.contains(tag)
                                                val parts = tag.split(" • ")
                                                val plainLabel = parts.getOrNull(0) ?: tag
                                                val protocolLabel = parts.getOrNull(1) ?: ""

                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(if (isSelected) Color(0xFF4C0815) else Color(0xFF201C1D))
                                                        .border(
                                                            BorderStroke(
                                                                1.dp,
                                                                if (isSelected) GoldAccent else Color(0xFF332F30)
                                                            ),
                                                            RoundedCornerShape(10.dp)
                                                        )
                                                        .clickable { viewModel.toggleSymptom(tag) }
                                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                                        .testTag("symptom_chip_$tag")
                                                ) {
                                                    Column {
                                                        Text(
                                                            text = plainLabel,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isSelected) Color.White else Color(0xFFE5DDD5)
                                                        )
                                                        if (protocolLabel.isNotEmpty()) {
                                                            Spacer(modifier = Modifier.height(2.dp))
                                                            Text(
                                                                text = protocolLabel.uppercase(),
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontSize = 9.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = if (isSelected) GoldAccent else Color(0xFF8E8E93),
                                                                letterSpacing = 0.5.sp
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                                    border = BorderStroke(1.dp, Color(0xFF2A2A2A))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp)
                                    ) {
                                        Text(
                                            text = "SPECIFIC MOOD DETAILS (OPTIONAL)",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = GoldAccent,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))

                                        OutlinedTextField(
                                            value = customSymptoms,
                                            onValueChange = { viewModel.updateCustomSymptoms(it) },
                                            placeholder = {
                                                Text(
                                                    "Describe your exact feelings or thoughts, e.g. 'Feeling detached, need high visual scale and mind-bending mysteries'",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = Color(0xFF666666)
                                                )
                                            },
                                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(110.dp)
                                                .testTag("custom_symptoms_input"),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = GoldAccent,
                                                unfocusedBorderColor = Color(0xFF2E2E2E),
                                                focusedContainerColor = Color(0xFF121212),
                                                unfocusedContainerColor = Color(0xFF121212)
                                            ),
                                            shape = RoundedCornerShape(8.dp),
                                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                                        )
                                    }
                                }
                            }

                            item {
                                Button(
                                    onClick = {
                                        focusManager.clearFocus()
                                        viewModel.diagnose()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("diagnose_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.Black
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "PRESCRIBE CINEMATIC REMEDY",
                                        color = Color.Black,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(30.dp))
                            }
                        }
                    }

                    is PharmacyUiState.Loading -> {
                        val loadingStatus by viewModel.loadingStatus.collectAsState()
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(color = GoldAccent)
                                Spacer(modifier = Modifier.height(20.dp))
                                Text(
                                    text = "FORMULATING CINEMATIC PRESCRIPTION...",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoldAccent,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp
                                )
                                Text(
                                    text = loadingStatus,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFE5A93B),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 6.dp)
                                )
                            }
                        }
                    }

                    is PharmacyUiState.Success -> {
                        var revealPrescription by remember(state) { mutableStateOf(false) }

                        AnimatedContent(
                            targetState = revealPrescription,
                            transitionSpec = {
                                fadeIn().togetherWith(fadeOut())
                            },
                            label = "SuccessReveal"
                        ) { isRevealed ->
                            if (!isRevealed) {
                                // DIAGNOSIS ONLY CARD - REVEAL FIRST EXPERIENCE
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 20.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    item {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.AutoAwesome,
                                                contentDescription = null,
                                                tint = GoldAccent,
                                                modifier = Modifier.size(36.dp)
                                            )
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Text(
                                                text = "DIAGNOSIS FORMULATED",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = GoldAccent,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 2.sp
                                            )
                                            Text(
                                                text = "The Oracle has diagnosed your emotional footprint:",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.Gray,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(top = 2.dp)
                                            )
                                        }
                                    }

                                    item {
                                        Card(
                                            modifier = Modifier.fillMaxWidth().testTag("diagnosis_first_card"),
                                            colors = CardDefaults.cardColors(containerColor = Color(0xFF161314)),
                                            border = BorderStroke(1.dp, Color(0xFF6D071A))
                                        ) {
                                            Column(modifier = Modifier.padding(20.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "ORACLE ANALYSIS & DIAGNOSIS",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = GoldAccent,
                                                        fontWeight = FontWeight.Bold,
                                                        letterSpacing = 1.5.sp
                                                    )
                                                    IconButton(
                                                        onClick = {
                                                            viewModel.savePrescription(state)
                                                            hasSavedCurrent = true
                                                        },
                                                        enabled = !hasSavedCurrent,
                                                        modifier = Modifier.testTag("save_prescription_first_button")
                                                    ) {
                                                        Icon(
                                                            imageVector = if (hasSavedCurrent) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                            contentDescription = "Save Prescription",
                                                            tint = if (hasSavedCurrent) GoldAccent else Color.White
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(10.dp))

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.Center,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(modifier = Modifier.weight(1f).height(1.dp).background(Color(0xFF4C0815)))
                                                    Icon(
                                                        imageVector = Icons.Default.AutoAwesome,
                                                        contentDescription = null,
                                                        tint = GoldAccent,
                                                        modifier = Modifier.size(18.dp).padding(horizontal = 4.dp)
                                                    )
                                                    Box(modifier = Modifier.weight(1f).height(1.dp).background(Color(0xFF4C0815)))
                                                }

                                                Spacer(modifier = Modifier.height(14.dp))

                                                Text(
                                                    text = state.diagnosis,
                                                    style = MaterialTheme.typography.bodyLarge.copy(
                                                        fontFamily = FontFamily.Serif,
                                                        lineHeight = 26.sp,
                                                        letterSpacing = 0.3.sp,
                                                        fontStyle = FontStyle.Italic
                                                    ),
                                                    color = Color(0xFFE5DDD5) // Parchment paper tone
                                                )

                                                Spacer(modifier = Modifier.height(14.dp))
                                                Text(
                                                    text = "Prescribed for: ${state.symptoms}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color(0xFF8E8E93),
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }

                                    item {
                                        Button(
                                            onClick = { revealPrescription = true },
                                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(54.dp)
                                                .testTag("reveal_prescription_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.AutoAwesome,
                                                contentDescription = "Reveal Remedies",
                                                tint = Color.Black
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = "REVEAL DYNAMIC RECAPS & REMEDIES",
                                                color = Color.Black,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 1.sp
                                            )
                                        }
                                    }

                                    item {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp),
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            TextButton(
                                                onClick = { viewModel.resetPharmacy() }
                                            ) {
                                                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("CHOOSE NEW MOODS", color = GoldAccent, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(30.dp))
                                    }
                                }
                            } else {
                                // REVEAL REMEDIES LIST VIEW
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 20.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    item {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = CardDefaults.cardColors(containerColor = Color(0xFF161314)),
                                            border = BorderStroke(1.dp, Color(0xFF3C0A11))
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(
                                                            imageVector = Icons.Default.AutoAwesome,
                                                            contentDescription = null,
                                                            tint = GoldAccent,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text(
                                                            text = "MYSTICAL DIAGNOSIS ACTIVE",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = GoldAccent,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                    
                                                    TextButton(
                                                        onClick = { revealPrescription = false },
                                                        contentPadding = PaddingValues(0.dp)
                                                    ) {
                                                        Text("Read Full", color = GoldAccent, style = MaterialTheme.typography.labelSmall)
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = state.diagnosis,
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        fontFamily = FontFamily.Serif,
                                                        lineHeight = 18.sp,
                                                        fontStyle = FontStyle.Italic
                                                    ),
                                                    color = Color(0xFFCCCCCC),
                                                    maxLines = 3,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }

                                    item {
                                        Text(
                                            text = "PRIMARY PRESCRIPTION",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = GoldAccent,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp,
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        )
                                    }

                                    items(state.prescribedMovies) { prescribed ->
                                        PrescribedMovieCard(
                                            prescribed = prescribed,
                                            onClick = { onNavigateToDetail(prescribed.movie.id) }
                                         )
                                    }

                                    if (state.alternativeRemedies.isNotEmpty()) {
                                        item {
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Text(
                                                text = "ALTERNATIVE REMEDIES (EXPANDED SPECTRUM)",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = GoldAccent,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 1.5.sp,
                                                modifier = Modifier.padding(vertical = 4.dp)
                                            )
                                            Text(
                                                text = "Broader auxiliary suggestions aligned with your diagnostic criteria.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFF999999),
                                                modifier = Modifier.padding(bottom = 12.dp)
                                            )
                                            LazyRow(
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                items(state.alternativeRemedies) { movie ->
                                                    AlternativeRemedyListItem(
                                                        movie = movie,
                                                        onClick = { onNavigateToDetail(movie.id) }
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    item {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 12.dp),
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            OutlinedButton(
                                                onClick = { viewModel.resetPharmacy() },
                                                border = BorderStroke(1.dp, GoldAccent),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldAccent),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(48.dp)
                                                    .testTag("pharmacy_remix_button")
                                            ) {
                                                Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    "CHOOSE NEW MOODS",
                                                    fontWeight = FontWeight.Bold,
                                                    letterSpacing = 1.sp
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(30.dp))
                                    }
                                }
                            }
                        }
                    }

                    is PharmacyUiState.Error -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = "Error",
                                    tint = Color.Red,
                                    modifier = Modifier.size(56.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                Button(
                                    onClick = { viewModel.resetPharmacy() },
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("RETRY DIAGNOSIS", color = Color.Black, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PrescribedMovieCard(
    prescribed: PrescribedMovie,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val movie = prescribed.movie
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("prescribed_movie_card_${movie.id}"),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        border = BorderStroke(1.dp, Color(0xFF2D2D2D))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = movie.fullPosterUrl,
                contentDescription = "${movie.title} Poster",
                modifier = Modifier
                    .width(80.dp)
                    .height(120.dp)
                    .clip(RoundedCornerShape(6.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Rating",
                        tint = GoldAccent,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = String.format("%.1f", movie.voteAverage),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = movie.releaseYear,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF8E8E93)
                    )
                }

                Text(
                    text = prescribed.reason,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCCCCCC),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Open Details",
                tint = Color(0xFF8E8E93)
            )
        }
    }
}

@Composable
fun AlternativeRemedyListItem(
    movie: Movie,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(130.dp)
            .clickable(onClick = onClick)
            .testTag("alternative_remedy_item_${movie.id}"),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF141112)),
        border = BorderStroke(1.dp, Color(0xFF232021))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                AsyncImage(
                    model = movie.fullPosterUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                            )
                        )
                )
            }

            Column(
                modifier = Modifier.padding(8.dp)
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
                        color = Color(0xFF8E8E93)
                    )
                    Spacer(modifier = Modifier.weight(1f))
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
