package com.adit.nurquran.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ContentDao {
    @Query("SELECT * FROM quran_verses ORDER BY surahNumber, ayahNumber")
    fun observeQuran(): Flow<List<QuranVerseEntity>>

    @Query("SELECT * FROM quran_verses WHERE surahNumber = :surah ORDER BY ayahNumber")
    fun observeSurah(surah: Int): Flow<List<QuranVerseEntity>>

    @Query("SELECT rowid, surah_name, arabic, transliteration, translation FROM quran_fts WHERE quran_fts MATCH :query LIMIT 100")
    suspend fun searchQuran(query: String): List<QuranFtsEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuran(rows: List<QuranVerseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuranFts(rows: List<QuranFtsEntity>)

    @Transaction
    suspend fun insertQuranWithIndex(rows: List<QuranVerseEntity>) {
        insertQuran(rows)
        insertQuranFts(rows.map {
            QuranFtsEntity(
                rowId = it.surahNumber * 1000 + it.ayahNumber,
                surahName = it.surahName,
                arabic = it.arabic,
                transliteration = it.transliteration,
                translation = it.translation
            )
        })
    }

    @Query("SELECT * FROM hadiths WHERE (:bookId IS NULL OR bookId = :bookId) AND (translation LIKE '%' || :query || '%' OR arabic LIKE '%' || :query || '%' OR hadithNumber LIKE '%' || :query || '%' OR chapter LIKE '%' || :query || '%' OR narrator LIKE '%' || :query || '%' OR sanad LIKE '%' || :query || '%') ORDER BY bookId, id LIMIT 250")
    fun observeHadiths(query: String, bookId: Int?): Flow<List<HadithEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHadiths(rows: List<HadithEntity>)

    @Query("SELECT * FROM rituals WHERE (:category IS NULL OR category = :category) ORDER BY category, id")
    fun observeRituals(category: String?): Flow<List<RitualEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRituals(rows: List<RitualEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE surahNumber = :surah AND ayahNumber = :ayah")
    suspend fun removeBookmark(surah: Int, ayah: Int)

    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT COUNT(*) FROM quran_verses")
    suspend fun quranCount(): Int

    @Query("SELECT COUNT(*) FROM hadiths")
    suspend fun hadithCount(): Int
}
