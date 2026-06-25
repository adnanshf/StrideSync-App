package com.example.stridesync

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.rememberNavController
import com.example.stridesync.ui.navigation.AppNavGraph
import com.example.stridesync.ui.theme.StrideSyncTheme
import com.example.stridesync.viewmodel.AuthViewModel
import com.example.stridesync.viewmodel.EventViewModel
import com.example.stridesync.viewmodel.ParticipantViewModel
import com.example.stridesync.viewmodel.RaceKitViewModel
import com.example.stridesync.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {

    private lateinit var eventViewModel: EventViewModel
    private lateinit var participantViewModel: ParticipantViewModel
    private lateinit var raceKitViewModel: RaceKitViewModel
    private lateinit var authViewModel: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val factory = ViewModelFactory()
        eventViewModel       = ViewModelProvider(this, factory)[EventViewModel::class.java]
        participantViewModel = ViewModelProvider(this, factory)[ParticipantViewModel::class.java]
        raceKitViewModel     = ViewModelProvider(this, factory)[RaceKitViewModel::class.java]
        authViewModel        = ViewModelProvider(this, factory)[AuthViewModel::class.java]

        setContent {
            StrideSyncTheme {
                val navController = rememberNavController()
                AppNavGraph(
                    navController        = navController,
                    eventViewModel       = eventViewModel,
                    participantViewModel = participantViewModel,
                    raceKitViewModel     = raceKitViewModel,
                    authViewModel        = authViewModel
                )
            }
        }
    }
}