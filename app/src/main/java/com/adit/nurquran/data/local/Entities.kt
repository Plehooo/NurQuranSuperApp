package com.adit.nurquran.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "quran_verses",
    primaryKeys = ["surahNumber", "ayahNumber"],
    indices = [Index(value = ["surahNumber", "ayahNumber"], unique = true)]
)
data class QuranVerseEntity(
    val surahNumber: Int,
    val ayahNumber: Int,
    val juzNumber: Int,
    val surahName: String,
    val arabic: String,
    val transliteration: String,
    val translation: String,
    val tajwidSegmentsJson: String = "[]",
    val audioUrl: String = ""
)

@Fts4
@Entity(tableName = "quran_fts")
data class QuranFtsEntity(
    @PrimaryKey @ColumnInfo(name = "rowid") val rowId: Int,
    @ColumnInfo(name = "surah_name") val surahName: String,
    val arabic: String,
    val transliteration: String,
    val translation: String
)

@Entity(
    tableName = "hadiths",
    indices = [Index("bookId"), Index("hadithNumber"), Index(value = ["bookId", "hadithNumber"], unique = true)]
)
data class HadithEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookId: Int,
    val bookName: String,
    val hadithNumber: String,
    val arabic: String,
    val translation: String,
    val grade: String,
    val narrator: String,
    val sanad: String = "",
    val chapter: String
)

@Entity(tableName = "bookmarks", primaryKeys = ["surahNumber", "ayahNumber"])
data class BookmarkEntity(
    val surahNumber: Int,
    val ayahNumber: Int,
    val createdAt: Long = System.currentTimeMillis(),
    val note: String = ""
)

@Entity(tableName = "rituals", indices = [Index("category")])
data class RitualEntity(
    @PrimaryKey val id: String,
    val category: String,
    val title: String,
    val arabic: String,
    val transliteration: String,
    val translation: String,
    val source: String
)
