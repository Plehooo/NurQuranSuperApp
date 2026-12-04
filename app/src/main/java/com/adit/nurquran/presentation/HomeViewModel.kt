package com.adit.nurquran.presentation

import android.app.Application
import android.app.AlarmManager
import android.content.Context
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.adit.nurquran.NurQuranApplication
import com.adit.nurquran.data.local.BookmarkEntity
import com.adit.nurquran.data.local.PrayerLocationPrefs
import com.adit.nurquran.data.location.DeviceLocationProvider
import com.adit.nurquran.data.remote.ContentApi
import com.adit.nurquran.data.local.QuranFtsEntity
import com.adit.nurquran.domain.model.PrayerSchedule
import com.adit.nurquran.service.PrayerAlarmScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val graph = (application as NurQuranApplication).graph
    private val context: Context = application.applicationContext
    private val locationProvider = DeviceLocationProvider(context)

    val quran = graph.contentRepository.observeQuran()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val hadiths = graph.contentRepository.observeHadiths("", null)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val rituals = graph.contentRepository.observeRituals(null)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val tasbihCount = graph.userPreferences.tasbihCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    private val _prayerTimes = MutableStateFlow<List<PrayerSchedule>>(emptyList())
    val prayerTimes: StateFlow<List<PrayerSchedule>> = _prayerTimes.asStateFlow()
    private val _locationLabel = MutableStateFlow(PrayerLocationPrefs.read(context)?.label ?: "Lokasi belum dipilih")
    val locationLabel: StateFlow<String> = _locationLabel.asStateFlow()
    private val _quranResults = MutableStateFlow<List<QuranFtsEntity>?>(null)
    val quranResults: StateFlow<List<QuranFtsEntity>?> = _quranResults.asStateFlow()
    private val _hadithQuery = MutableStateFlow("")
    val hadithQuery: StateFlow<String> = _hadithQuery.asStateFlow()
    private val _selectedBook = MutableStateFlow<Int?>(null)
    val selectedBook: StateFlow<Int?> = _selectedBook.asStateFlow()
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init { refreshPrayerTimes() }

    fun refreshPrayerTimes() {
        val saved = PrayerLocationPrefs.read(context) ?: run { _prayerTimes.value = emptyList(); return }
        _locationLabel.value = saved.label
        viewModelScope.launch {
            _prayerTimes.value = runCatching { graph.prayerRepository.today(saved.latitude, saved.longitude) }
                .getOrDefault(emptyList())
        }
    }

    fun saveManualLocation(latitudeText: String, longitudeText: String, label: String) {
        val lat = latitudeText.toDoubleOrNull()
        val lon = longitudeText.toDoubleOrNull()
        if (lat == null || lon == null || lat !in -90.0..90.0 || lon !in -180.0..180.0) {
            _message.value = "Koordinat tidak valid"; return
        }
        PrayerLocationPrefs.save(context, lat, lon, label.ifBlank { "Lokasi manual" })
        refreshPrayerTimes()
        val scheduled = PrayerAlarmScheduler.scheduleNext(context)
        _message.value = if (scheduled) "Lokasi tersimpan dan alarm berikutnya dijadwalkan" else "Lokasi tersimpan. Beri izin Alarms & reminders untuk mengaktifkan azan otomatis."
    }

    fun useDeviceLocation() {
        viewModelScope.launch {
            runCatching { locationProvider.current() }
                .onSuccess { location ->
                    if (location == null) _message.value = "Lokasi belum tersedia. Coba lagi di area terbuka."
                    else saveManualLocation(location.latitude.toString(), location.longitude.toString(), "Lokasi perangkat")
                }
                .onFailure { _message.value = it.message ?: "Gagal mengambil lokasi" }
        }
    }

    fun scheduleAzan(): Boolean {
        val saved = PrayerLocationPrefs.read(context)
        if (saved == null) { _message.value = "Pilih lokasi terlebih dahulu"; return false }
        val ok = PrayerAlarmScheduler.scheduleNext(context)
        _message.value = if (ok) "Pengingat azan berikutnya telah dijadwalkan" else "Izin exact alarm belum aktif. Buka Alarms & reminders di Pengaturan Android."
        return ok
    }

    fun searchQuran(query: String) {
        if (query.isBlank()) { _quranResults.value = null; return }
        viewModelScope.launch { _quranResults.value = graph.contentRepository.searchQuran(query) }
    }

    fun setHadithFilter(query: String, bookId: Int?) {
        _hadithQuery.value = query
        _selectedBook.value = bookId
        // Room query is exposed by an independently filtered Flow in the UI via method below.
    }

    fun observeHadiths(query: String = _hadithQuery.value, bookId: Int? = _selectedBook.value) =
        graph.contentRepository.observeHadiths(query, bookId)

    fun observeRituals(category: String?) = graph.contentRepository.observeRituals(category)

    fun bookmark(surah: Int, ayah: Int) {
        viewModelScope.launch { graph.database.contentDao().addBookmark(BookmarkEntity(surah, ayah)) }
    }

    fun incrementTasbih() { viewModelScope.launch { graph.userPreferences.incrementTasbih() } }
    fun resetTasbih() { viewModelScope.launch { graph.userPreferences.resetTasbih() } }

    fun refreshBackend() {
        viewModelScope.launch {
            val result = graph.contentRepository.refreshFromBackend()
            _message.value = result.fold({ "Sinkronisasi selesai" }, { "Sinkronisasi gagal: ${it.message}" })
        }
    }

    fun consumeMessage() { _message.value = null }
}
