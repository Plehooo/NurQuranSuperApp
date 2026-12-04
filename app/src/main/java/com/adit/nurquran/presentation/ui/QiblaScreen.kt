package com.adit.nurquran.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.adit.nurquran.data.local.PrayerLocationPrefs

@Composable
fun QiblaScreen(viewModel: com.adit.nurquran.presentation.HomeViewModel, padding: PaddingValues) {
    val context = LocalContext.current
    val location = PrayerLocationPrefs.read(context)
    Column(
        modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        SectionTitle("Kompas Kiblat", location?.label ?: "Atur lokasi dari Beranda")
        Spacer(Modifier.height(24.dp))
        if (location == null) {
            Text("Lokasi belum tersedia. Tentukan lokasi terlebih dahulu.", color = Color(0xFFE7E7DC))
        } else {
            QiblaCompass(latitude = location.latitude, longitude = location.longitude)
        }
        Spacer(Modifier.height(18.dp))
        Text("Arah kompas memakai sensor rotasi perangkat. Jauhkan HP dari benda bermagnet dan kalibrasi sensor bila arah tidak stabil.", color = Color(0xFFB9CCC4))
    }
}
