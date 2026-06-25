package com.example.stridesync.data.dao

import androidx.room.*
import com.example.stridesync.data.model.KitCollectionStatus
import com.example.stridesync.data.model.RaceKit
import kotlinx.coroutines.flow.Flow

@Dao
interface RaceKitDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRaceKit(raceKit: RaceKit): Long

    @Query("SELECT * FROM race_kits WHERE participantId = :participantId")
    suspend fun getKitByParticipant(participantId: Long): RaceKit?

    @Query("SELECT * FROM race_kits WHERE participantId = :participantId")
    fun getKitByParticipantFlow(participantId: Long): Flow<RaceKit?>

    @Query("""
        SELECT rk.* FROM race_kits rk
        INNER JOIN participants p ON rk.participantId = p.participantId
        WHERE p.eventId = :eventId ORDER BY rk.bibNumber ASC
    """)
    fun getAllKitsForEvent(eventId: Long): Flow<List<RaceKit>>

    @Query("""
        SELECT rk.* FROM race_kits rk
        INNER JOIN participants p ON rk.participantId = p.participantId
        WHERE p.eventId = :eventId AND rk.collectionStatus = :status
    """)
    fun getKitsByStatus(eventId: Long, status: KitCollectionStatus): Flow<List<RaceKit>>

    @Update
    suspend fun updateRaceKit(raceKit: RaceKit)

    @Query("""
        UPDATE race_kits 
        SET collectionStatus = :status,
            collectionTimestampMillis = :timestampMillis,
            collectedByStaffId = :staffId
        WHERE kitId = :kitId
    """)
    suspend fun updateKitStatus(kitId: Long, status: String, timestampMillis: Long, staffId: String)

    @Query("UPDATE race_kits SET trackingNumber = :trackingNumber WHERE kitId = :kitId")
    suspend fun updateTrackingNumber(kitId: Long, trackingNumber: String)

    @Delete
    suspend fun deleteRaceKit(raceKit: RaceKit)

    @Query("DELETE FROM race_kits WHERE participantId = :participantId")
    suspend fun deleteKitByParticipant(participantId: Long)
}