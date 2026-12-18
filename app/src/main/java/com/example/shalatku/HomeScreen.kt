package com.example.shalatku
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    prayers: List<Prayer>,
    isLoading: Boolean,
    errorMessage: String?,
    reminder: String?,
    qiblaDirection: Double?,
    onLoad: () -> Unit,
    onLoadWithError: () -> Unit,
    onCancel: () -> Unit,
    onLoadQibla: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text("Shalatku", style = MaterialTheme.typography.headlineMedium)
            Text("Today's prayer times", style = MaterialTheme.typography.bodyMedium)
        }
        item {
            if (isLoading) {
                CircularProgressIndicator()
            }
            errorMessage?.let { msg ->
                Text("Error: $msg", color = MaterialTheme.colorScheme.error)
            }
            reminder?.let { r ->
                Text(r, style = MaterialTheme.typography.bodySmall)
            }
            qiblaDirection?.let { degrees ->
                Text("Arah kiblat: ${degrees.roundToInt()}° dari utara sejati")
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onLoad) { Text("Load") }
                Button(onClick = onLoadWithError) { Text("Load (fail)") }
                Button(onClick = onCancel) { Text("Cancel") }
            }
        }
        item {
            Button(onClick = onLoadQibla) { Text("Arah kiblat") }
        }
        items(prayers) { prayer ->
            PrayerCard(prayer)
        }
    }
}

@Composable
fun PrayerCard(prayer: Prayer) {
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(prayer.name, style = MaterialTheme.typography.titleMedium)
            Text(prayer.time, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeLoadingPreview() {
    HomeScreen(
        prayers = samplePrayers,
        isLoading = true,
        errorMessage = null,
        reminder = null,
        qiblaDirection = null,
        onLoad = {},
        onLoadWithError = {},
        onCancel = {},
        onLoadQibla = {}
    )
}

@Preview(showBackground = true)
@Composable
fun HomeErrorPreview() {
    HomeScreen(
        prayers = samplePrayers,
        isLoading = false,
        errorMessage = "No connection",
        reminder = null,
        qiblaDirection = null,
        onLoad = {},
        onLoadWithError = {},
        onCancel = {},
        onLoadQibla = {}
    )
}
