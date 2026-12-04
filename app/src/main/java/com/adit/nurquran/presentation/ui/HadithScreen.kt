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
import androidx.compose.material3.OutlinedTextField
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

private val hadithBooks = listOf(
    0 to "Semua", 1 to "Bukhari", 2 to "Muslim", 3 to "Abu Dawud",
    4 to "Tirmidzi", 5 to "Nasai", 6 to "Ibnu Majah",
    7 to "Ahmad", 8 to "Malik", 9 to "Darimi"
)

@Composable
fun HadithScreen(viewModel: HomeViewModel, padding: PaddingValues) {
    val query by viewModel.hadithQuery.collectAsState()
    val selected by viewModel.selectedBook.collectAsState()
    val currentFlow = remember(query, selected) { viewModel.observeHadiths(query, selected) }
    val hadiths by currentFlow.collectAsState(initial = emptyList())

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionTitle("Ensiklopedia Hadits", "Sembilan koleksi • teks, perawi, bab, dan derajat")
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { viewModel.setHadithFilter(it, selected) },
                label = { Text("Cari kata, nomor, atau topik") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                hadithBooks.forEach { (id, title) ->
                    AssistChip(
                        onClick = { viewModel.setHadithFilter(query, id.takeIf { it != 0 }) },
                        label = { Text(title) }
                    )
                }
            }
        }
        if (hadiths.isEmpty()) {
            item { GlassCard { Text("Belum ada data hadits. Impor dataset dari sumber kitab yang terverifikasi dan berizin.", color = Color(0xFFE7E7DC)) } }
        }
        items(hadiths, key = { it.id }) { item ->
            GlassCard {
                Text("${item.bookName} • No. ${item.hadithNumber}", color = MaterialTheme.colorScheme.primary)
                Text(item.arabic, style = MaterialTheme.typography.titleLarge, color = Color(0xFFF6E9C8))
                Text(item.translation, color = Color(0xFFE7E7DC))
                Spacer(Modifier.height(8.dp))
                Text("Perawi: ${item.narrator.ifBlank { "Belum dicantumkan" }}", color = Color(0xFF9BD0B2))
                if (item.sanad.isNotBlank()) Text("Sanad: ${item.sanad}", color = Color(0xFF9BD0B2))
                Text("Bab: ${item.chapter.ifBlank { "Belum dicantumkan" }} • Derajat: ${item.grade.ifBlank { "Perlu verifikasi" }}", color = Color(0xFF9BD0B2))
            }
        }
    }
}
