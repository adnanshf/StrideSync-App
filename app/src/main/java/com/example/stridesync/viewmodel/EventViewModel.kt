package com.example.stridesync.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stridesync.data.firebase.FirebaseEventRepository
import com.example.stridesync.data.model.Event
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EventViewModel : ViewModel() {

    private val repository = FirebaseEventRepository()

    val activeEvents: StateFlow<List<Event>> = repository.getAllActiveEvents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allEvents: StateFlow<List<Event>> = repository.getAllEvents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addEvent(event: Event) = viewModelScope.launch {
        repository.addEvent(event)
    }

    fun updateEvent(event: Event) = viewModelScope.launch {
        repository.updateEvent(event)
    }

    fun deactivateEvent(id: Long) = viewModelScope.launch {
        repository.deactivateEvent(id)
    }

    fun deleteEvent(event: Event) = viewModelScope.launch {
        repository.deleteEvent(event.eventId)
    }
}