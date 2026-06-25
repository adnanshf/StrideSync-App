package com.example.stridesync.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class ViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(EventViewModel::class.java) ->
                EventViewModel() as T
            modelClass.isAssignableFrom(ParticipantViewModel::class.java) ->
                ParticipantViewModel() as T
            modelClass.isAssignableFrom(RaceKitViewModel::class.java) ->
                RaceKitViewModel() as T
            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel() as T
            else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
        }
    }
}