package com.example.stridesync.data.dao

import androidx.room.*
import com.example.stridesync.data.model.Event
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertEvent(event: Event): Long

    @Query("SELECT * FROM events WHERE isActive = 1 ORDER BY eventDateMillis ASC")
    fun getAllActiveEvents(): Flow<List<Event>>

    @Query("SELECT * FROM events ORDER BY eventDateMillis DESC")
    fun getAllEvents(): Flow<List<Event>>

    @Query("SELECT * FROM events WHERE eventId = :id")
    suspend fun getEventById(id: Long): Event?

    @Update
    suspend fun updateEvent(event: Event)

    @Query("UPDATE events SET isActive = 0 WHERE eventId = :id")
    suspend fun deactivateEvent(id: Long)

    @Delete
    suspend fun deleteEvent(event: Event)

    @Query("DELETE FROM events WHERE eventId = :id")
    suspend fun deleteEventById(id: Long)
}