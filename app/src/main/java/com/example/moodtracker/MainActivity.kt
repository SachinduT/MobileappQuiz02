package com.example.moodtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.moodtracker.data.MoodEntry
import com.example.moodtracker.ui.components.AddNoteDialog
import com.example.moodtracker.ui.components.MoodHistory
import com.example.moodtracker.ui.components.MoodSelector
import com.example.moodtracker.ui.components.WeeklyReportScreen
import com.example.moodtracker.ui.theme.MoodTrackerTheme
import com.example.moodtracker.viewmodel.MoodViewModel

class MainActivity : ComponentActivity() {
    private val moodViewModel: MoodViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MoodTrackerTheme {
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "main") {
                    composable("main") {
                        var editingEntry by remember { mutableStateOf<MoodEntry?>(null) }

                        editingEntry?.let { entry ->
                            AddNoteDialog(
                                initialNote = entry.note ?: "",
                                onDismiss = { editingEntry = null },
                                onSave = { note ->
                                    moodViewModel.updateNoteForEntry(entry.id, note)
                                    editingEntry = null
                                }
                            )
                        }

                        Scaffold(
                            topBar = {
                                TopAppBar(
                                    title = { Text("Daily Mood Tracker") },
                                    colors = TopAppBarDefaults.topAppBarColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        titleContentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                )
                            }
                        ) { padding ->
                            val moodHistory by moodViewModel.moodHistory.collectAsState()
                            val moodEmojiMap = moodViewModel.availableMoods.associate { it.name to it.emoji }

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(padding)
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "Select your mood:",
                                    style = MaterialTheme.typography.headlineSmall,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )

                                MoodSelector(
                                    availableMoods = moodViewModel.availableMoods,
                                    onMoodSelected = { mood -> moodViewModel.addMoodEntry(mood) }
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Button(onClick = { navController.navigate("report") }) {
                                    Text(text = "View Weekly Report")
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = "Mood History",
                                    style = MaterialTheme.typography.headlineSmall,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )

                                MoodHistory(
                                    moodEntries = moodHistory,
                                    onDelete = { moodViewModel.removeMoodEntry(it) },
                                    onEntryClick = { entryId ->
                                        editingEntry = moodHistory.find { it.id == entryId }
                                    },
                                    moodEmojiMap = moodEmojiMap
                                )
                            }
                        }
                    }
                    composable("report") {
                        WeeklyReportScreen(moodFrequency = moodViewModel.getWeeklyMoodFrequency())
                    }
                }
            }
        }
    }
}
