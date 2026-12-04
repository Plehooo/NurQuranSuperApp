package com.adit.nurquran.presentation.ui

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.adit.nurquran.domain.model.PrayerSchedule
import com.adit.nurquran.presentation.HomeViewModel

@Composable
fun HomeScreen(viewModel: HomeViewModel, padding: PaddingValues) {
    val context = LocalContext.current
    val prayers by viewModel.prayerTimes.collectAsState()
    val location by viewModel.locationLabel.collectAsState()
    val message by viewModel.message.collectAsState()
    var lat by rememberSaveable { mutableStateOf("") }
    var lon by rememberSaveable { mutableStateOf("") }
    var label by rememberSaveable { mutableStateOf("") }

    val audioLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            context.getSharedPreferences("nurquran_settings", Context.MODE_PRIVATE).edit()
                .putString("adhan_uri", uri.toString()).apply()
        }
    }
    val locationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result[Manifest.permission.ACCESS_FINE_LOCATION] == true || result[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            viewModel.useDeviceLocation()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("NurQuran", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                Text("Teman ibadah harian • Al-Qur'an, sholat, dan dzikir", color = Color(0xFFB9CCC4))
            }
        }
        item {
            GlassCard {
                SectionTitle("Jadwal sholat", location)
                Spacer(Modifier.height(12.dp))
                if (prayers.isEmpty()) {
                    Text("Atur lokasi untuk menghitung jadwal sholat secara offline.", color = Color(0xFFD9E6DF))
                } else {
                    prayers.forEach { PrayerTimeRow(it) }
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B6B58))
                ) {
                    androidx.compose.material3.Icon(Icons.Default.LocationOn, null)
                    Text(" Deteksi lokasi")
                }
            }
        }
        item {
            GlassCard {
                SectionTitle("Aktifkan azan otomatis", "Memerlukan notifikasi, lokasi, dan izin Alarms & reminders")
                Spacer(Modifier.height(10.dp))
                Button(onClick = { audioLauncher.launch(arrayOf("audio/*")) }) {
                    androidx.compose.material3.Icon(Icons.Default.MusicNote, null)
                    Text(" Pilih file audio azan")
                }
                Spacer(Modifier.height(8.dp))
                Button(onClick = {
                    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                            data = Uri.parse("package:${context.packageName}")
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                    } else viewModel.scheduleAzan()
                }) {
                    androidx.compose.material3.Icon(Icons.Default.NotificationsActive, null)
                    Text(" Jadwalkan azan berikutnya")
                }
                if (!message.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(message!!, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
        item {
            GlassCard {
                SectionTitle("Atur lokasi manual", "Masukkan koordinat kota atau lokasi pilihan")
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Nama lokasi") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = lat, onValueChange = { lat = it }, label = { Text("Latitude") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = lon, onValueChange = { lon = it }, label = { Text("Longitude") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Spacer(Modifier.height(8.dp))
                Button(onClick = { viewModel.saveManualLocation(lat, lon, label) }) { Text("Simpan lokasi") }
            }
        }
        item {
            GlassCard {
                SectionTitle("Konten offline", "Dataset dimasukkan melalui file JSON terverifikasi")
                Text("Al-Qur'an 30 juz • Hadits 9 kitab • Tahlil • Yasin • Ratib • Doa harian", color = Color(0xFFD9E6DF))
                Spacer(Modifier.height(8.dp))
                Button(onClick = viewModel::refreshBackend) { Text("Sinkronkan dari backend") }
            }
        }
    }
}

@Composable
private fun PrayerTimeRow(prayer: PrayerSchedule) {
    val time = com.adit.nurquran.domain.usecase.PrayerCalculator.format(prayer.timestamp)
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(prayer.label, color = Color(0xFFE9F1EC))
        Text(time, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
    }
}
