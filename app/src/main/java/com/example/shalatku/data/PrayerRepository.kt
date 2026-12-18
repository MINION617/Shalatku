package com.example.shalatku.data

import com.example.shalatku.Prayer
import com.example.shalatku.samplePrayers
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PrayerRepository {

    suspend fun getPrayers(): List<Prayer> =
        withContext(Dispatchers.IO) {
            delay(2000L)
            samplePrayers
        }

    suspend fun getPrayersWithFailure(): List<Prayer> =
        withContext(Dispatchers.IO) {
            delay(1000L)
            throw IOException("No connection")
        }

    suspend fun getPrayersFromApi(latitude: Double, longitude: Double): List<Prayer> =
        withContext(Dispatchers.IO) {
            val today = SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date())
            val t = AladhanClient.api.getTimings(today, latitude, longitude).data.timings
            listOf(
                Prayer(name = "Subuh", time = t["Fajr"] ?: "--:--"),
                Prayer(name = "Dzuhur", time = t["Dhuhr"] ?: "--:--"),
                Prayer(name = "Ashar", time = t["Asr"] ?: "--:--"),
                Prayer(name = "Maghrib", time = t["Maghrib"] ?: "--:--"),
                Prayer(name = "Isya", time = t["Isha"] ?: "--:--"),
            )
        }

    suspend fun getQiblaDirection(latitude: Double, longitude: Double): Double =
        withContext(Dispatchers.IO) {
            AladhanClient.api.getQibla(latitude, longitude).data.direction
        }

    suspend fun getReminder(): String =
        withContext(Dispatchers.IO) {
            RetrofitClient.api.getReminder(1).title
        }
}
