package com.adit.nurquran.data.repository

import com.adit.nurquran.data.remote.ContentApi
import com.adit.nurquran.domain.model.PrayerSchedule
import com.adit.nurquran.domain.usecase.PrayerCalculator
import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

interface PrayerRepository {
    suspend fun today(latitude: Double, longitude: Double): List<PrayerSchedule>
    fun next(latitude: Double, longitude: Double): PrayerSchedule?
}

class PrayerRepositoryImpl(private val api: ContentApi?) : PrayerRepository {
    override suspend fun today(latitude: Double, longitude: Double): List<PrayerSchedule> {
        val service = api
        if (service != null) {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val remote = runCatching { service.getPrayerDay(latitude, longitude, date) }.getOrNull()
            if (remote != null) {
                val parsed = listOf(
                    "fajr" to ("Subuh" to remote.fajr),
                    "dhuhr" to ("Dzuhur" to remote.dhuhr),
                    "asr" to ("Asar" to remote.asr),
                    "maghrib" to ("Maghrib" to remote.maghrib),
                    "isha" to ("Isya" to remote.isha)
                ).mapNotNull { (id, pair) ->
                    val (label, value) = pair
                    val parts = value.split(":")
                    if (parts.size != 2) return@mapNotNull null
                    val hour = parts[0].toIntOrNull() ?: return@mapNotNull null
                    val minute = parts[1].toIntOrNull() ?: return@mapNotNull null
                    if (hour !in 0..23 || minute !in 0..59) return@mapNotNull null
                    val calendar = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, hour)
                        set(Calendar.MINUTE, minute)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    PrayerSchedule(id, label, calendar.timeInMillis)
                }
                if (parsed.size == 5) return parsed
            }
        }
        return PrayerCalculator.forDate(latitude, longitude)
    }

    override fun next(latitude: Double, longitude: Double) = PrayerCalculator.next(latitude, longitude)
}
