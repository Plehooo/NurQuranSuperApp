package com.adit.nurquran.data.local

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AssetSeedImporter(
    private val context: Context,
    private val dao: ContentDao,
    private val gson: Gson = Gson()
) {
    suspend fun importAvailableSeeds() = withContext(Dispatchers.IO) {
        importList<QuranVerseEntity>("quran_seed.json")?.let { rows ->
            if (rows.isNotEmpty()) dao.insertQuranWithIndex(rows)
        }
        importList<HadithEntity>("hadith_seed.json")?.let { rows ->
            if (rows.isNotEmpty()) dao.insertHadiths(rows)
        }
        importList<RitualEntity>("rituals_seed.json")?.let { rows ->
            if (rows.isNotEmpty()) dao.insertRituals(rows)
        }
    }

    private inline fun <reified T> importList(fileName: String): List<T>? {
        return try {
            context.assets.open(fileName).bufferedReader(Charsets.UTF_8).use { reader ->
                val type = object : TypeToken<List<T>>() {}.type
                gson.fromJson<List<T>>(reader, type)
            }
        } catch (_: java.io.FileNotFoundException) {
            null
        } catch (_: Exception) {
            null
        }
    }
}
