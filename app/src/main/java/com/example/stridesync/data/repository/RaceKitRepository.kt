package com.example.stridesync.data.repository

import com.example.stridesync.data.dao.RaceKitDao
import com.example.stridesync.data.model.KitCollectionStatus
import com.example.stridesync.data.model.RaceKit
import kotlinx.coroutines.flow.Flow

class RaceKitRepository(private val raceKitDao: RaceKitDao) {

    fun getAllKitsForEvent(eventId: Long): Flow<List<RaceKit>> =
        raceKitDao.getAllKitsForEvent(eventId)

    fun getKitsByStatus(eventId: Long, status: KitCollectionStatus): Flow<List<RaceKit>> =
        raceKitDao.getKitsByStatus(eventId, status)

    suspend fun getKitByParticipant(participantId: Long): RaceKit? =
        raceKitDao.getKitByParticipant(participantId)

    fun getKitByParticipantFlow(participantId: Long): Flow<RaceKit?> =
        raceKitDao.getKitByParticipantFlow(participantId)

    suspend fun insert(raceKit: RaceKit): Long =
        raceKitDao.insertRaceKit(raceKit)

    suspend fun update(raceKit: RaceKit) =
        raceKitDao.updateRaceKit(raceKit)

    suspend fun updateStatus(kitId: Long, status: KitCollectionStatus, staffId: String) =
        raceKitDao.updateKitStatus(kitId, status.name, System.currentTimeMillis(), staffId)

    suspend fun updateTrackingNumber(kitId: Long, trackingNumber: String) {
        raceKitDao.updateTrackingNumber(kitId, trackingNumber)
    }

    suspend fun delete(raceKit: RaceKit) =
        raceKitDao.deleteRaceKit(raceKit)
}