package com.adit.nurquran.data.local

import android.content.Context

data class SavedPrayerLocation(val latitude: Double, val longitude: Double, val label: String)

object PrayerLocationPrefs {
    private const val PREFS = "nurquran_settings"
    private const val KEY_LAT = "latitude"
    private const val KEY_LON = "longitude"
    private const val KEY_LABEL = "location_label"

    fun save(context: Context, latitude: Double, longitude: Double, label: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_LAT, latitude.toString())
            .putString(KEY_LON, longitude.toString())
            .putString(KEY_LABEL, label)
            .apply()
    }

    fun read(context: Context): SavedPrayerLocation? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val lat = prefs.getString(KEY_LAT, null)?.toDoubleOrNull() ?: return null
        val lon = prefs.getString(KEY_LON, null)?.toDoubleOrNull() ?: return null
        return SavedPrayerLocation(lat, lon, prefs.getString(KEY_LABEL, "Lokasi tersimpan") ?: "Lokasi tersimpan")
    }
}
