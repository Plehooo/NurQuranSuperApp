package com.adit.nurquran.presentation.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.adit.nurquran.presentation.HomeViewModel

private data class AppDestination(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
fun NurQuranApp(viewModel: HomeViewModel) {
    val destinations = listOf(
        AppDestination("Beranda", Icons.Default.Home),
        AppDestination("Qur'an", Icons.Default.MenuBook),
        AppDestination("Sholat", Icons.Default.AccessTime),
        AppDestination("Kiblat", Icons.Default.Explore),
        AppDestination("Kitab", Icons.Default.Tune),
        AppDestination("Dzikir", Icons.Default.Spa)
    )
    var selected by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF0A2422)) {
                destinations.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selected == index,
                        onClick = { selected = index },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { padding ->
        when (selected) {
            0 -> HomeScreen(viewModel, padding)
            1 -> QuranScreen(viewModel, padding)
            2 -> PrayerScreen(viewModel, padding)
            3 -> QiblaScreen(viewModel, padding)
            4 -> LibraryScreen(viewModel, padding)
            else -> TasbihScreen(viewModel, padding)
        }
    }
}
