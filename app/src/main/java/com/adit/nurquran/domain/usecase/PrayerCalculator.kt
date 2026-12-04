package com.adit.nurquran.domain.usecase

import com.adit.nurquran.domain.model.PrayerSchedule
import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.data.DateComponents
import com.batoulapps.adhan.Madhab
import com.batoulapps.adhan.PrayerTimes
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object PrayerCalculator {
    /** Default regional preset; verify it against the official local schedule before release. */
    fun forDate(latitude: Double, longitude: Double, calendar: Calendar = Calendar.getInstance()): List<PrayerSchedule> {
        require(latitude in -90.0..90.0 && longitude in -180.0..180.0)
        val params = CalculationMethod.SINGAPORE.parameters
        params.madhab = Madhab.SHAFI
        val date = DateComponents(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        val result = PrayerTimes(Coordinates(latitude, longitude), date, params)
        return listOf(
            PrayerSchedule("fajr", "Subuh", result.fajr.time),
            PrayerSchedule("dhuhr", "Dzuhur", result.dhuhr.time),
            PrayerSchedule("asr", "Asar", result.asr.time),
            PrayerSchedule("maghrib", "Maghrib", result.maghrib.time),
            PrayerSchedule("isha", "Isya", result.isha.time)
        )
    }

    fun next(latitude: Double, longitude: Double, now: Long = System.currentTimeMillis()): PrayerSchedule? {
        val today = Calendar.getInstance()
        val candidates = buildList {
            addAll(forDate(latitude, longitude, today))
            today.add(Calendar.DAY_OF_YEAR, 1)
            addAll(forDate(latitude, longitude, today))
        }
        return candidates.firstOrNull { it.timestamp > now + 1_000L }
    }

    fun format(timestamp: Long): String = SimpleDateFormat("HH:mm", Locale("id", "ID")).apply {
        timeZone = TimeZone.getDefault()
    }.format(Date(timestamp))
}
