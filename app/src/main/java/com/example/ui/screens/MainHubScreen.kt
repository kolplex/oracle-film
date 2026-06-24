package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.BurgundyAccent
import com.example.ui.viewmodel.AnalyticsViewModel
import com.example.ui.viewmodel.ChatViewModel
import com.example.ui.viewmodel.DiscoveryViewModel
import com.example.ui.viewmodel.PharmacyViewModel
import com.example.ui.viewmodel.VaultViewModel

@Composable
fun MainHubScreen(
    pharmacyViewModel: PharmacyViewModel,
    chatViewModel: ChatViewModel,
    vaultViewModel: VaultViewModel,
    analyticsViewModel: AnalyticsViewModel,
    discoveryViewModel: DiscoveryViewModel,
    onNavigateToDetail: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedScreenIndex by remember { mutableStateOf(0) }

    val navigationItems = listOf(
        NavigationTabData("Pharmacy", Icons.Default.LocalPharmacy, "tab_pharmacy"),
        NavigationTabData("Oracle Chat", Icons.Default.AutoAwesome, "tab_chat"),
        NavigationTabData("Discovery", Icons.Default.Diamond, "tab_discovery"),
        NavigationTabData("Vault", Icons.Default.FolderSpecial, "tab_vault"),
        NavigationTabData("Metrics", Icons.Default.Analytics, "tab_metrics")
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF0F0F0F),
                tonalElevation = 8.dp,
                modifier = Modifier.testTag("main_bottom_nav")
            ) {
                navigationItems.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedScreenIndex == index,
                        onClick = { selectedScreenIndex = index },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = if (selectedScreenIndex == index) Color.Black else Color(0xFF8E8E93)
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.Black,
                            selectedTextColor = GoldAccent,
                            indicatorColor = GoldAccent,
                            unselectedTextColor = Color(0xFF8E8E93)
                        ),
                        modifier = Modifier.testTag(tab.testTag)
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0F0A0D), // Soft cosmic night top
                            Color(0xFF121212)  // Velvet black body
                        )
                    )
                )
                .padding(paddingValues)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                for (i in 0..4) {
                    val isSelected = selectedScreenIndex == i
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(if (isSelected) Modifier else Modifier.size(0.dp).graphicsLayer { alpha = 0f })
                    ) {
                        when (i) {
                            0 -> PharmacyScreen(
                                viewModel = pharmacyViewModel,
                                onNavigateToDetail = onNavigateToDetail
                            )
                            1 -> OracleChatScreen(
                                viewModel = chatViewModel
                            )
                            2 -> DiscoveryScreen(
                                viewModel = discoveryViewModel,
                                onNavigateToDetail = onNavigateToDetail
                            )
                            3 -> VaultScreen(
                                viewModel = vaultViewModel,
                                onNavigateToDetail = onNavigateToDetail
                            )
                            else -> AnalyticsScreen(
                                viewModel = analyticsViewModel
                            )
                        }
                    }
                }
            }
        }
    }
}

data class NavigationTabData(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val testTag: String
)
