package com.example.stridesync.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stridesync.data.firebase.FirebaseKitRepository
import com.example.stridesync.data.model.KitCollectionStatus
import com.example.stridesync.data.model.RaceKit
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class RaceKitViewModel : ViewModel() {

    private val repository = FirebaseKitRepository()
    private val _selectedEventId = MutableStateFlow(-1L)

    @OptIn(ExperimentalCoroutinesApi::class)
    val allKits: StateFlow<List<RaceKit>> = _selectedEventId
        .flatMapLatest { id ->
            if (id == -1L) flowOf(emptyList())
            else repository.getAllKitsForEvent(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val pendingKits: StateFlow<List<RaceKit>> = allKits
        .map { kits -> kits.filter { it.collectionStatus == KitCollectionStatus.ISSUED } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectEvent(eventId: Long) { _selectedEventId.value = eventId }

    fun issueKit(raceKit: RaceKit, eventId: Long) = viewModelScope.launch {
        repository.insert(raceKit, eventId)
    }

    fun updateKitStatus(kitId: Long, status: KitCollectionStatus, staffId: String = "admin") =
        viewModelScope.launch {
            repository.updateStatus(kitId, status, staffId)
        }

    fun updateTrackingInfo(kitId: Long, tracking: String, notes: String) =
        viewModelScope.launch {
            repository.updateTrackingInfo(kitId, tracking, notes)
        }

    fun deleteKit(raceKit: RaceKit) = viewModelScope.launch {
        repository.delete(raceKit)
    }

    fun getKitForParticipant(participantId: Long) =
        repository.getKitByParticipantFlow(participantId)
}