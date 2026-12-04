package com.adit.nurquran.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Contract for an app-owned backend. It deliberately does not call an unauthenticated
 * legacy endpoint or contain a private API credential in the APK.
 */
interface ContentApi {
    @GET("v1/quran/verses")
    suspend fun getQuranVerses(): List<QuranVerseDto>

    @GET("v1/hadith/collections")
    suspend fun getHadiths(): List<HadithDto>

    /** Backend should proxy an authorized Kemenag SIHAT integration and return local HH:mm times. */
    @GET("v1/prayer/day")
    suspend fun getPrayerDay(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("date") date: String
    ): PrayerDayDto
}

data class QuranVerseDto(
    @SerializedName("surahNumber") val surahNumber: Int,
    @SerializedName("ayahNumber") val ayahNumber: Int,
    @SerializedName("juzNumber") val juzNumber: Int,
    @SerializedName("surahName") val surahName: String,
    @SerializedName("arabic") val arabic: String,
    @SerializedName("transliteration") val transliteration: String = "",
    @SerializedName("translation") val translation: String,
    @SerializedName("tajwidSegmentsJson") val tajwidSegmentsJson: String = "[]",
    @SerializedName("audioUrl") val audioUrl: String = ""
)

data class HadithDto(
    @SerializedName("bookId") val bookId: Int,
    @SerializedName("bookName") val bookName: String,
    @SerializedName("hadithNumber") val hadithNumber: String,
    @SerializedName("arabic") val arabic: String,
    @SerializedName("translation") val translation: String,
    @SerializedName("grade") val grade: String = "",
    @SerializedName("narrator") val narrator: String = "",
    @SerializedName("sanad") val sanad: String = "",
    @SerializedName("chapter") val chapter: String = ""
)


data class PrayerDayDto(
    @SerializedName("fajr") val fajr: String,
    @SerializedName("dhuhr") val dhuhr: String,
    @SerializedName("asr") val asr: String,
    @SerializedName("maghrib") val maghrib: String,
    @SerializedName("isha") val isha: String,
    @SerializedName("source") val source: String = ""
)
