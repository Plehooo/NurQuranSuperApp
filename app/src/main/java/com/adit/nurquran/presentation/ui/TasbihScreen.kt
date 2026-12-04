package com.adit.nurquran.presentation.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.adit.nurquran.presentation.HomeViewModel

@Composable
fun TasbihScreen(viewModel: HomeViewModel, padding: PaddingValues) {
    val count by viewModel.tasbihCount.collectAsState()
    val haptic = LocalHapticFeedback.current
    Column(
        modifier = Modifier.fillMaxSize().padding(padding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        SectionTitle("Tasbih Digital", "Counter tersimpan otomatis di perangkat")
        Spacer(Modifier.height(24.dp))
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(260.dp).clickable {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            viewModel.incrementTasbih()
        }) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(Color(0xFF2D554D), style = Stroke(width = 14.dp.toPx()))
                drawArc(
                    color = Color(0xFFD5B56A), startAngle = -90f,
                    sweepAngle = (count % 100).toFloat() * 3.6f,
                    useCenter = false, style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(count.toString(), style = MaterialTheme.typography.displayMedium, color = Color(0xFFF6E9C8))
                Text("ketukan", color = Color(0xFFB9CCC4))
            }
        }
        Spacer(Modifier.height(22.dp))
        Button(onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            viewModel.incrementTasbih()
        }) { Text("Tambah Dzikir") }
        Spacer(Modifier.height(8.dp))
        Button(onClick = viewModel::resetTasbih) { Text("Reset") }
        Spacer(Modifier.height(24.dp))
        Text("Sentuh lingkaran untuk menghitung", color = Color(0xFFB9CCC4))
    }
}
