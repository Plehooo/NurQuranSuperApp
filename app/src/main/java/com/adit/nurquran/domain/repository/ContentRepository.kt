package com.adit.nurquran.domain.repository

import com.adit.nurquran.data.local.HadithEntity
import com.adit.nurquran.data.local.QuranFtsEntity
import com.adit.nurquran.data.local.QuranVerseEntity
import com.adit.nurquran.data.local.RitualEntity
import kotlinx.coroutines.flow.Flow

interface ContentRepository {
    fun observeQuran(): Flow<List<QuranVerseEntity>>
    fun observeHadiths(query: String, bookId: Int?): Flow<List<HadithEntity>>
    fun observeRituals(category: String?): Flow<List<RitualEntity>>
    suspend fun searchQuran(query: String): List<QuranFtsEntity>
    suspend fun refreshFromBackend(): Result<Unit>
}
