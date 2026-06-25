package com.example.stridesync.data.repository

import com.example.stridesync.data.dao.EventDao
import com.example.stridesync.data.model.Event
import kotlinx.coroutines.flow.Flow

class EventRepository(private val eventDao: EventDao) {
    val allActiveEvents: Flow<List<Event>> = eventDao.getAllActiveEvents()
    val allEvents: Flow<List<Event>>       = eventDao.getAllEvents()

    suspend fun insert(event: Event): Long  = eventDao.insertEvent(event)
    suspend fun update(event: Event)        = eventDao.updateEvent(event)
    suspend fun deactivate(id: Long)        = eventDao.deactivateEvent(id)
    suspend fun delete(event: Event)        = eventDao.deleteEvent(event)
    suspend fun getById(id: Long): Event?   = eventDao.getEventById(id)
}