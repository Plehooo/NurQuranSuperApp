package com.adit.nurquran.data.repository

import com.adit.nurquran.data.local.ContentDao
import com.adit.nurquran.data.local.HadithEntity
import com.adit.nurquran.data.local.QuranFtsEntity
import com.adit.nurquran.data.local.QuranVerseEntity
import com.adit.nurquran.data.local.RitualEntity
import com.adit.nurquran.data.remote.ContentApi
import com.adit.nurquran.domain.repository.ContentRepository
import kotlinx.coroutines.flow.Flow

class ContentRepositoryImpl(
    private val dao: ContentDao,
    private val api: ContentApi?
) : ContentRepository {
    override fun observeQuran(): Flow<List<QuranVerseEntity>> = dao.observeQuran()
    override fun observeHadiths(query: String, bookId: Int?): Flow<List<HadithEntity>> =
        dao.observeHadiths(query, bookId)
    override fun observeRituals(category: String?): Flow<List<RitualEntity>> =
        dao.observeRituals(category)

    override suspend fun searchQuran(query: String): List<QuranFtsEntity> {
        val safeQuery = query.trim().split(Regex("\\s+")).filter(String::isNotBlank)
            .joinToString(" AND ") { "\"${it.replace("\"", "" )}\"*" }
        if (safeQuery.isBlank()) return emptyList()
        return runCatching { dao.searchQuran(safeQuery) }.getOrDefault(emptyList())
    }

    override suspend fun refreshFromBackend(): Result<Unit> = runCatching {
        val service = requireNotNull(api) { "Backend belum dikonfigurasi" }
        val quran = service.getQuranVerses().map {
            QuranVerseEntity(it.surahNumber, it.ayahNumber, it.juzNumber, it.surahName,
                it.arabic, it.transliteration, it.translation, it.tajwidSegmentsJson, it.audioUrl)
        }
        val hadiths = service.getHadiths().map {
            HadithEntity(bookId = it.bookId, bookName = it.bookName,
                hadithNumber = it.hadithNumber, arabic = it.arabic,
                translation = it.translation, grade = it.grade,
                narrator = it.narrator, sanad = it.sanad, chapter = it.chapter)
        }
        if (quran.isNotEmpty()) dao.insertQuranWithIndex(quran)
        if (hadiths.isNotEmpty()) dao.insertHadiths(hadiths)
    }
}
