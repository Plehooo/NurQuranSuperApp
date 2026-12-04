package com.adit.nurquran.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.adit.nurquran.domain.model.PrayerSchedule
import com.adit.nurquran.domain.usecase.PrayerCalculator
import com.adit.nurquran.presentation.HomeViewModel

@Composable
fun PrayerScreen(viewModel: HomeViewModel, padding: PaddingValues) {
    val prayers by viewModel.prayerTimes.collectAsState()
    val location by viewModel.locationLabel.collectAsState()
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionTitle("Jadwal Sholat", location)
            Spacer(Modifier.height(8.dp))
            Text("Perhitungan offline Adhan • Singapore preset • Madhhab Syafi'i. Cocokkan dengan jadwal resmi daerah.", color = Color(0xFFB9CCC4))
            Spacer(Modifier.height(10.dp))
            Button(onClick = { viewModel.scheduleAzan() }) { Text("Aktifkan pengingat berikutnya") }
        }
        if (prayers.isEmpty()) item { GlassCard { Text("Lokasi belum dipilih. Atur lokasi dari Beranda.") } }
        items(prayers) { prayer -> PrayerCard(prayer) }
    }
}

@Composable
private fun PrayerCard(prayer: PrayerSchedule) {
    GlassCard {
        Text(prayer.label, color = Color(0xFFD9E6DF))
        Text(PrayerCalculator.format(prayer.timestamp), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
    }
}
