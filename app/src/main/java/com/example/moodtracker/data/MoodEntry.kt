package com.example.moodtracker.data

data class MoodEntry(
    val id: Long,
    val mood: String,
    val timestamp: String,
    val note: String? = null
)
