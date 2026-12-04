package com.example.shalatku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.shalatku.navigation.Home
import com.example.shalatku.navigation.PrayerDetail
import com.example.shalatku.navigation.Tasbih
import com.example.shalatku.navigation.Tracker
import com.example.shalatku.ui.screens.PrayerDetailScreen
import com.example.shalatku.ui.theme.ShalatkuTheme

// Alias: route `Log` bentrok namanya dengan android.util.Log. Makenya alias karena nama route di Destinations.kt tetap sesuai instruksi dan perbaikannya cukup di satu file ini.
import com.example.shalatku.navigation.Log as LogRoute

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShalatkuTheme {
                ShalatkuApp()
            }
        }
    }
}

@Composable
fun ShalatkuApp(viewModel: SalatKuViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // Satu NavController untuk seluruh app: mengatur NavigationBar dan layar PrayerDetail
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    // Layar yang sedang aktif, dipakai untuk menyalakan item bar dan menyembunyikan bar
    val destination = entry?.destination
    // Bar disembunyikan hanya di PrayerDetail (secondary destination). Terus make `!= true` supaya bar tetap tampil saat destination masih null di awal.
    val showBottomBar = destination?.hasRoute<PrayerDetail>() != true

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = destination?.hasRoute<Home>() == true,
                        onClick = { navController.navigateToTopLevel(Home) },
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = destination?.hasRoute<Tracker>() == true,
                        onClick = { navController.navigateToTopLevel(Tracker) },
                        icon = { Icon(Icons.Default.CheckCircle, contentDescription = null) },
                        label = { Text("Tracker") }
                    )
                    NavigationBarItem(
                        selected = destination?.hasRoute<Tasbih>() == true,
                        onClick = { navController.navigateToTopLevel(Tasbih) },
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        label = { Text("Tasbih") }
                    )
                    NavigationBarItem(
                        selected = destination?.hasRoute<LogRoute>() == true,
                        onClick = { navController.navigateToTopLevel(LogRoute) },
                        icon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                        label = { Text("Log") }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Home,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<Home> {
                HomeScreen(
                    prayers = uiState.prayers,
                    prayerTimes = uiState.prayerTimes,
                    onRefreshPrayerTimes = viewModel::loadPrayerTimes
                )
            }
            composable<Tracker> {
                TrackerScreen(
                    prayers = uiState.prayers,
                    donePrayers = uiState.donePrayers,
                    doneCount = uiState.doneCount,
                    onToggle = viewModel::togglePrayer,
                    onClear = viewModel::clearPrayers,
                    onPrayerClick = { name -> navController.navigate(PrayerDetail(name)) }
                )
            }
            composable<Tasbih> {
                TasbihScreen(
                    count = uiState.tasbihCount,
                    rounds = uiState.completedRounds,
                    roundSize = uiState.roundSize,
                    roundOptions = viewModel.roundOptions,
                    onIncrement = viewModel::incrementTasbih,
                    onReset = viewModel::resetTasbih,
                    onRoundSizeChange = viewModel::setRoundSize
                )
            }
            composable<LogRoute> {
                LogScreen(cells = sampleLog)
            }
            // Secondary destination: dibuka dari Tracker dengan navigate() biasa (bukan navigateToTopLevel),
            // supaya Back kembali ke Tracker
            composable<PrayerDetail> { backStackEntry ->
                val route = backStackEntry.toRoute<PrayerDetail>()
                PrayerDetailScreen(
                    prayer = getPrayerByName(uiState, route.name),
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

fun getPrayerByName(uiState: SalatKuUiState, name: String): Prayer? =
    uiState.prayers.find { it.name == name }

// Helper untuk pindah antar tab (top-level destination)
private fun NavController.navigateToTopLevel(route: Any) {
    navigate(route) {
        // Potong back stack sampai Home supaya tab tidak menumpuk, dan simpan state tab yang ditinggalkan
        popUpTo(Home) { saveState = true }
        // Tap tab yang sedang aktif tidak membuat salinan baru
        launchSingleTop = true
        // Pulihkan state tab saat dibuka lagi
        restoreState = true
    }
}