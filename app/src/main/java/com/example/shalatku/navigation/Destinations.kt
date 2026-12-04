package com.example.shalatku.navigation

import kotlinx.serialization.Serializable

// Top-level destinations
@Serializable
object Home

@Serializable
object Tracker

@Serializable
object Tasbih

@Serializable
object Log

// Secondary destination
@Serializable
data class PrayerDetail(val name: String)