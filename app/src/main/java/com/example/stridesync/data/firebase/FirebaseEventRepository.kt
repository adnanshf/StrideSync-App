package com.example.stridesync.data.firebase

import com.example.stridesync.data.model.Event
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseEventRepository {

    private val db  = FirebaseFirestore.getInstance()
    private val col = db.collection("events")

    fun getAllActiveEvents(): Flow<List<Event>> = callbackFlow {
        val listener = col.whereEqualTo("active", true)
            .addSnapshotListener { snap, error ->
                if (error != null) { trySend(emptyList()); return@addSnapshotListener }
                val events = snap?.documents?.mapNotNull { doc ->
                    try {
                        Event(
                            eventId = doc.getLong("eventId") ?: 0L,
                            title = doc.getString("title") ?: "",
                            description = doc.getString("description") ?: "",
                            location = doc.getString("location") ?: "",
                            eventDateMillis = doc.getLong("eventDateMillis") ?: 0L,
                            registrationDeadlineMillis = doc.getLong("registrationDeadlineMillis") ?: 0L,
                            maxParticipants = doc.getLong("maxParticipants")?.toInt() ?: 0,
                            isActive = doc.getBoolean("active") ?: true,
                            categoriesJson = doc.getString("categoriesJson") ?: "[]",
                            duitnowId = doc.getString("duitnowId") ?: "",
                            qrCodeImagePath = doc.getString("qrCodeImagePath") ?: "",
                            paymentNotes = doc.getString("paymentNotes") ?: ""
                        )
                    } catch (e: Exception) { null }
                } ?: emptyList()
                trySend(events)
            }
        awaitClose { listener.remove() }
    }

    fun getAllEvents(): Flow<List<Event>> = callbackFlow {
        val listener = col.addSnapshotListener { snap, error ->
            if (error != null) { trySend(emptyList()); return@addSnapshotListener }
            val events = snap?.documents?.mapNotNull { doc ->
                try {
                    Event(
                        eventId = doc.getLong("eventId") ?: 0L,
                        title = doc.getString("title") ?: "",
                        description = doc.getString("description") ?: "",
                        location = doc.getString("location") ?: "",
                        eventDateMillis = doc.getLong("eventDateMillis") ?: 0L,
                        registrationDeadlineMillis = doc.getLong("registrationDeadlineMillis") ?: 0L,
                        maxParticipants = doc.getLong("maxParticipants")?.toInt() ?: 0,
                        isActive = doc.getBoolean("active") ?: true,
                        categoriesJson = doc.getString("categoriesJson") ?: "[]",
                        duitnowId = doc.getString("duitnowId") ?: "",
                        qrCodeImagePath = doc.getString("qrCodeImagePath") ?: "",
                        paymentNotes = doc.getString("paymentNotes") ?: ""
                    )
                } catch (e: Exception) { null }
            } ?: emptyList()
            trySend(events)
        }
        awaitClose { listener.remove() }
    }

    suspend fun addEvent(event: Event): Long {
        return try {
            val id = System.currentTimeMillis()
            val map = hashMapOf(
                "eventId" to id,
                "title" to event.title,
                "description" to event.description,
                "location" to event.location,
                "eventDateMillis" to event.eventDateMillis,
                "registrationDeadlineMillis" to event.registrationDeadlineMillis,
                "maxParticipants" to event.maxParticipants,
                "active" to true,
                "categoriesJson" to event.categoriesJson,
                "duitnowId" to event.duitnowId,
                "qrCodeImagePath" to event.qrCodeImagePath,
                "paymentNotes" to event.paymentNotes
            )
            col.document(id.toString()).set(map).await()
            id
        } catch (e: Exception) { -1L }
    }

    suspend fun updateEvent(event: Event) {
        try { col.document(event.eventId.toString()).set(event).await() }
        catch (e: Exception) { /* ignore */ }
    }

    suspend fun deactivateEvent(eventId: Long) {
        try { col.document(eventId.toString()).update("active", false).await() }
        catch (e: Exception) { /* ignore */ }
    }

    suspend fun deleteEvent(eventId: Long) {
        try { col.document(eventId.toString()).delete().await() }
        catch (e: Exception) { /* ignore */ }
    }
}