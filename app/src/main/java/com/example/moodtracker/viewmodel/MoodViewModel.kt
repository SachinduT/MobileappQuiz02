package com.example.moodtracker.viewmodel

import androidx.lifecycle.ViewModel
import com.example.moodtracker.data.Mood
import com.example.moodtracker.data.MoodEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MoodViewModel : ViewModel() {

    private val _moodHistory = MutableStateFlow<List<MoodEntry>>(emptyList())
    val moodHistory: StateFlow<List<MoodEntry>> = _moodHistory.asStateFlow()

    val availableMoods = listOf(
        Mood("Happy", "😊"),
        Mood("Sad", "😢"),
        Mood("Neutral", "😐"),
        Mood("Excited", "😃"),
        Mood("Tired", "😴"),
        Mood("Okay", "🙂"),
        Mood("Bad", "😠"),
        Mood("Awful", "🤢")
    )

    fun addMoodEntry(mood: Mood) {
        val newEntry = MoodEntry(
            id = System.currentTimeMillis(),
            mood = mood.name,
            timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()),
            note = null
        )
        _moodHistory.value = _moodHistory.value + newEntry
    }

    fun updateNoteForEntry(entryId: Long, note: String) {
        val currentHistory = _moodHistory.value
        val updatedHistory = currentHistory.map {
            if (it.id == entryId) {
                it.copy(note = if (note.isNotBlank()) note else null)
            } else {
                it
            }
        }
        _moodHistory.value = updatedHistory
    }

    fun removeMoodEntry(id: Long) {
        _moodHistory.value = _moodHistory.value.filter { it.id != id }
    }

    fun getWeeklyMoodFrequency(): Map<String, Int> {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -7)
        val sevenDaysAgo = calendar.time

        val recentEntries = _moodHistory.value.filter {
            val entryDate = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).parse(it.timestamp)
            entryDate?.after(sevenDaysAgo) ?: false
        }

        return availableMoods.associate { mood ->
            mood.name to recentEntries.count { it.mood == mood.name }
        }
    }
}
