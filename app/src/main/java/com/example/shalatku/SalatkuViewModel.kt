package com.example.shalatku
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shalatku.data.AppLocation
import com.example.shalatku.data.PrayerLogDao
import com.example.shalatku.data.PrayerLogEntry
import com.example.shalatku.data.PrayerRepository
import com.example.shalatku.data.SalatKuSettingsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SalatKuViewModel(
    private val dao: PrayerLogDao,
    private val settingsRepository: SalatKuSettingsRepository,
    private val repository: PrayerRepository = PrayerRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SalatKuUiState())
    val uiState: StateFlow<SalatKuUiState> = _uiState.asStateFlow()
    private var loadJob: Job? = null

    private val today: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    init {
        viewModelScope.launch {
            dao.observeByDate(today).collect { entries ->
                val done = entries.filter { it.isDone }.map { it.prayerName }
                _uiState.update { it.copy(donePrayers = done) }
            }
        }
        viewModelScope.launch {
            settingsRepository.roundSize.collect { size ->
                _uiState.update { it.copy(roundSize = size) }
            }
        }
    }

    //Tasbih
    val roundOptions: List<Int> = listOf(33, 99, 100)

    fun incrementTasbih() {
        _uiState.update { state ->
            val next = state.tasbihCount + 1
            if (next == state.roundSize) {
                state.copy(tasbihCount = 0, completedRounds = state.completedRounds + 1)
            } else {
                state.copy(tasbihCount = next)
            }
        }
    }
    fun resetTasbih() {
        _uiState.update { it.copy(tasbihCount = 0, completedRounds = 0) }
    }
    fun setRoundSize(size: Int) {
        //hitungan direset, putaran selesai tetap
        _uiState.update { it.copy(roundSize = size, tasbihCount = 0) }
        viewModelScope.launch { settingsRepository.setRoundSize(size) }
    }

    //Tracker
    fun togglePrayer(name: String) {
        val isCurrentlyDone = name in _uiState.value.donePrayers
        viewModelScope.launch {
            dao.upsert(PrayerLogEntry(prayerName = name, date = today, isDone = !isCurrentlyDone))
        }
    }
    fun clearPrayers() {
        viewModelScope.launch { dao.clearDate(today) }
    }

    //Home
    fun selectDay(index: Int) {
        _uiState.update { it.copy(selectedDay = index) }
    }

    fun loadPrayers(shouldFail: Boolean = false) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                coroutineScope {
                    val prayersDeferred = async {
                        if (shouldFail) repository.getPrayersWithFailure()
                        else repository.getPrayersFromApi(AppLocation.LATITUDE, AppLocation.LONGITUDE)
                    }
                    val reminderDeferred = async { repository.getReminder() }
                    val prayers = prayersDeferred.await()
                    val reminder = reminderDeferred.await()
                    _uiState.update {
                        it.copy(prayers = prayers, reminder = reminder, isLoading = false)
                    }
                }
            } catch (e: IOException) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun loadQibla() {
        viewModelScope.launch {
            try {
                val direction = repository.getQiblaDirection(
                    AppLocation.LATITUDE, AppLocation.LONGITUDE
                )
                _uiState.update { it.copy(qiblaDirection = direction, errorMessage = null) }
            } catch (e: IOException) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun cancelLoading() {
        loadJob?.cancel()
        _uiState.update { it.copy(isLoading = false) }
    }

    private var loadCount = 0

    fun loadPrayerTimes() {
        if (_uiState.value.prayerTimes is PrayerTimesUiState.Loading) return

        loadCount++
        val shouldFail = loadCount % 2 == 0

        _uiState.update { it.copy(prayerTimes = PrayerTimesUiState.Loading) }

        viewModelScope.launch {
            delay(1500)
            _uiState.update {
                it.copy(
                    prayerTimes = if (shouldFail) {
                        PrayerTimesUiState.Error("Gagal memuat jadwal salat")
                    } else {
                        PrayerTimesUiState.Success(samplePrayers)
                    }
                )
            }
        }
    }
}