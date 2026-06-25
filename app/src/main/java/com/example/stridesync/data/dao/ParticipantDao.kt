package com.example.stridesync.data.dao

import androidx.room.*
import com.example.stridesync.data.model.Participant
import kotlinx.coroutines.flow.Flow

@Dao
interface ParticipantDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertParticipant(participant: Participant): Long

    @Query("SELECT * FROM participants WHERE eventId = :eventId ORDER BY fullName ASC")
    fun getParticipantsByEvent(eventId: Long): Flow<List<Participant>>

    @Query("""
        SELECT * FROM participants 
        WHERE eventId = :eventId 
        AND (fullName LIKE '%' || :query || '%' 
        OR icOrPassport LIKE '%' || :query || '%')
    """)
    fun searchParticipants(eventId: Long, query: String): Flow<List<Participant>>

    @Query("SELECT COUNT(*) FROM participants WHERE eventId = :eventId")
    suspend fun getParticipantCount(eventId: Long): Int

    @Query("SELECT * FROM participants WHERE participantId = :id")
    suspend fun getParticipantById(id: Long): Participant?

    @Query("SELECT * FROM participants WHERE userId = :userId")
    fun getParticipantsByUser(userId: Long): Flow<List<Participant>>

    @Update
    suspend fun updateParticipant(participant: Participant)

    @Query("UPDATE participants SET bibNumber = :bib WHERE participantId = :id")
    suspend fun assignBibNumber(id: Long, bib: String)

    @Delete
    suspend fun deleteParticipant(participant: Participant)

    @Query("DELETE FROM participants WHERE participantId = :id")
    suspend fun deleteParticipantById(id: Long)
}