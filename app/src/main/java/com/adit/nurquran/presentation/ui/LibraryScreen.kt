package com.adit.nurquran.presentation.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.adit.nurquran.presentation.HomeViewModel

private val ritualCategories = listOf("Semua", "tahlil", "yasin", "istighosah", "ratib_al_haddad", "doa_harian")

@Composable
fun LibraryScreen(viewModel: HomeViewModel, padding: PaddingValues) {
    var category by remember { mutableStateOf<String?>(null) }
    var showHadith by remember { mutableStateOf(false) }
    if (showHadith) {
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.OutlinedButton(onClick = { showHadith = false }) { Text("Wirid") }
                androidx.compose.material3.OutlinedButton(onClick = { showHadith = true }) { Text("Hadits 9 Imam") }
            }
            HadithScreen(viewModel, PaddingValues(0.dp))
        }
        return
    }
    val flow = remember(category) { viewModel.observeRituals(category) }
    val rituals by flow.collectAsState(initial = emptyList())
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.OutlinedButton(onClick = { showHadith = false }) { Text("Wirid") }
                androidx.compose.material3.OutlinedButton(onClick = { showHadith = true }) { Text("Hadits 9 Imam") }
            }
            SectionTitle("Kitab & Wirid", "Tahlil • Yasin • Istighosah • Ratib Al-Haddad • doa harian")
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ritualCategories.forEach { key ->
                    AssistChip(onClick = { category = key.takeUnless { it == "Semua" } }, label = { Text(key.replace('_', ' ').uppercase()) })
                }
            }
        }
        if (rituals.isEmpty()) item {
            GlassCard {
                Text("Konten belum tersedia", color = MaterialTheme.colorScheme.primary)
                Text("Masukkan rituals_seed.json berisi teks yang sudah ditashih/diperiksa dan memiliki rujukan sumber.", color = Color(0xFFE7E7DC))
            }
        }
        items(rituals, key = { it.id }) { ritual ->
            GlassCard {
                Text(ritual.title, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
                Text(ritual.arabic, style = MaterialTheme.typography.headlineSmall, color = Color(0xFFF6E9C8))
                if (ritual.transliteration.isNotBlank()) Text(ritual.transliteration, color = Color(0xFF9BD0B2))
                Text(ritual.translation, color = Color(0xFFE7E7DC))
                Text("Sumber: ${ritual.source}", color = Color(0xFF9BD0B2), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
