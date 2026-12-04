package com.adit.nurquran

import android.app.Application
import com.adit.nurquran.data.local.AppDatabase
import com.adit.nurquran.data.local.AssetSeedImporter
import com.adit.nurquran.data.local.UserPreferences
import com.adit.nurquran.data.remote.ApiFactory
import com.adit.nurquran.data.repository.ContentRepositoryImpl
import com.adit.nurquran.data.repository.PrayerRepositoryImpl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NurQuranApplication : Application() {
    lateinit var graph: AppGraph
        private set

    override fun onCreate() {
        super.onCreate()
        graph = AppGraph(this)
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            AssetSeedImporter(this@NurQuranApplication, graph.database.contentDao()).importAvailableSeeds()
        }
    }
}

class AppGraph(application: Application) {
    val database = AppDatabase.get(application)
    private val api = ApiFactory.createOrNull()
    val contentRepository = ContentRepositoryImpl(database.contentDao(), api)
    val prayerRepository = PrayerRepositoryImpl(api)
    val userPreferences = UserPreferences(application)
}
