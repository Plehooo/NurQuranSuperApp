package com.adit.nurquran.presentation.ui

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.adit.nurquran.data.local.QuranVerseEntity
import com.adit.nurquran.presentation.HomeViewModel
import com.adit.nurquran.service.AdhanPlaybackService

@Composable
fun QuranScreen(viewModel: HomeViewModel, padding: PaddingValues) {
    val context = LocalContext.current
    val verses by viewModel.quran.collectAsState()
    val results by viewModel.quranResults.collectAsState()
    var query by remember { mutableStateOf("") }
    val rows = results?.map {
        QuranVerseEntity(it.rowId / 1000, it.rowId % 1000, 0, it.surahName, it.arabic, it.transliteration, it.translation)
    } ?: verses

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionTitle("Al-Qur'an", "Mushaf offline • 30 juz • penanda bacaan")
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it; viewModel.searchQuran(it) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Cari ayat, kata, atau terjemahan") }
            )
        }
        if (rows.isEmpty()) {
            item {
                GlassCard {
                    Text("Dataset Al-Qur'an belum dipasang. Tambahkan quran_seed.json yang telah diverifikasi ke folder assets.", color = Color(0xFFE7E7DC))
                }
            }
        }
        items(rows, key = { "${it.surahNumber}-${it.ayahNumber}-${it.surahName}" }) { verse ->
            GlassCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${verse.surahName} • Ayat ${verse.ayahNumber}", color = MaterialTheme.colorScheme.primary)
                    Row {
                        androidx.compose.material3.IconButton(onClick = {
                            viewModel.bookmark(verse.surahNumber, verse.ayahNumber)
                        }) { Icon(Icons.Default.BookmarkAdd, contentDescription = "Bookmark") }
                        androidx.compose.material3.IconButton(onClick = {
                            if (verse.audioUrl.isNotBlank()) {
                                val intent = Intent(context, AdhanPlaybackService::class.java).apply {
                                    action = AdhanPlaybackService.ACTION_PLAY_URI
                                    putExtra(AdhanPlaybackService.EXTRA_MEDIA_URI, verse.audioUrl)
                                    putExtra(AdhanPlaybackService.EXTRA_MEDIA_TITLE, "Murottal ${verse.surahName} ayat ${verse.ayahNumber}")
                                }
                                ContextCompat.startForegroundService(context, intent)
                            }
                        }) { Icon(Icons.Default.PlayArrow, contentDescription = "Putar audio") }
                    }
                }
                Text(verse.arabic, style = MaterialTheme.typography.headlineSmall, color = Color(0xFFF6E9C8))
                if (verse.transliteration.isNotBlank()) Text(verse.transliteration, color = Color(0xFF9BD0B2))
                Spacer(Modifier.height(6.dp))
                Text(verse.translation, color = Color(0xFFE7E7DC))
            }
        }
    }
}
