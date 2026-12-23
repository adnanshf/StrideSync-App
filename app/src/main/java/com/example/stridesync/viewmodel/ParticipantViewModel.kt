package com.example.stridesync.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stridesync.data.firebase.FirebaseEventRepository
import com.example.stridesync.data.firebase.FirebaseParticipantRepository
import com.example.stridesync.data.model.Participant
import com.example.stridesync.util.CsvExporter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ParticipantViewModel : ViewModel() {

    private val participantRepo = FirebaseParticipantRepository()
    private val eventRepo       = FirebaseEventRepository()

    private val _selectedEventId = MutableStateFlow(-1L)
    private val _searchQuery     = MutableStateFlow("")

    val searchQuery: StateFlow<String> = _searchQuery

    @OptIn(ExperimentalCoroutinesApi::class)
    val participants: StateFlow<List<Participant>> = combine(
        _selectedEventId, _searchQuery
    ) { id, q -> Pair(id, q) }
        .flatMapLatest { (id, q) ->
            if (id == -1L) flowOf(emptyList())
            else if (q.isBlank()) participantRepo.getByEvent(id)
            else participantRepo.searchByEvent(id, q)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectEvent(eventId: Long) { _selectedEventId.value = eventId }
    fun setSearchQuery(q: String)  { _searchQuery.value = q }

    fun registerParticipant(participant: Participant) = viewModelScope.launch {
        val count = participantRepo.getCount(participant.eventId)
        participantRepo.insert(participant)
    }

    fun updateParticipant(participant: Participant) = viewModelScope.launch {
        participantRepo.update(participant)
    }

    fun deleteParticipant(participant: Participant) = viewModelScope.launch {
        participantRepo.delete(participant)
    }

    fun getParticipantsByUser(userId: String) = participantRepo.getByUser(userId)

    // CR-001: CSV text for the admin export button
    fun buildParticipantCsv(list: List<Participant>): String = CsvExporter.toCsv(list)
}