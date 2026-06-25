package com.example.stridesync.data.repository

import com.example.stridesync.data.dao.ParticipantDao
import com.example.stridesync.data.model.Participant
import kotlinx.coroutines.flow.Flow

class ParticipantRepository(private val participantDao: ParticipantDao) {
    fun getByEvent(eventId: Long): Flow<List<Participant>> =
        participantDao.getParticipantsByEvent(eventId)

    fun search(eventId: Long, query: String): Flow<List<Participant>> =
        participantDao.searchParticipants(eventId, query)

    fun getByUser(userId: Long): Flow<List<Participant>> =
        participantDao.getParticipantsByUser(userId)

    suspend fun getCount(eventId: Long): Int =
        participantDao.getParticipantCount(eventId)

    suspend fun insert(participant: Participant): Long =
        participantDao.insertParticipant(participant)

    suspend fun update(participant: Participant) =
        participantDao.updateParticipant(participant)

    suspend fun assignBib(id: Long, bib: String) =
        participantDao.assignBibNumber(id, bib)

    suspend fun delete(participant: Participant) =
        participantDao.deleteParticipant(participant)

    suspend fun getById(id: Long): Participant? =
        participantDao.getParticipantById(id)
}