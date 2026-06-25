package com.example.stridesync.data.firebase

import com.example.stridesync.data.model.ApparelSize
import com.example.stridesync.data.model.KitCollectionStatus
import com.example.stridesync.data.model.RaceKit
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseKitRepository {

    private val db  = FirebaseFirestore.getInstance()
    private val col = db.collection("race_kits")

    private fun docToKit(data: Map<String, Any?>, id: String): RaceKit? {
        return try {
            RaceKit(
                kitId = (data["kitId"] as? Long) ?: id.toLongOrNull() ?: 0L,
                participantId = (data["participantId"] as? Long) ?: 0L,
                bibNumber = data["bibNumber"] as? String ?: "",
                apparelSize = try { ApparelSize.valueOf(data["apparelSize"] as? String ?: "M") }
                catch (e: Exception) { ApparelSize.M },
                collectionStatus = try { KitCollectionStatus.valueOf(data["collectionStatus"] as? String ?: "ISSUED") }
                catch (e: Exception) { KitCollectionStatus.ISSUED },
                collectionTimestampMillis = data["collectionTimestampMillis"] as? Long,
                collectedByStaffId = data["collectedByStaffId"] as? String,
                trackingNumber = data["trackingNumber"] as? String ?: "",
                adminNotes = data["adminNotes"] as? String ?: ""
            )
        } catch (e: Exception) { null }
    }

    fun getAllKitsForEvent(eventId: Long): Flow<List<RaceKit>> = callbackFlow {
        val listener = col.whereEqualTo("eventId", eventId)
            .addSnapshotListener { snap, error ->
                if (error != null) { trySend(emptyList()); return@addSnapshotListener }
                val list = snap?.documents?.mapNotNull { doc ->
                    docToKit(doc.data ?: emptyMap(), doc.id)
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    fun getKitByParticipantFlow(participantId: Long): Flow<RaceKit?> = callbackFlow {
        val listener = col.whereEqualTo("participantId", participantId)
            .addSnapshotListener { snap, error ->
                if (error != null) { trySend(null); return@addSnapshotListener }
                val kit = snap?.documents?.firstOrNull()?.let { doc ->
                    docToKit(doc.data ?: emptyMap(), doc.id)
                }
                trySend(kit)
            }
        awaitClose { listener.remove() }
    }

    suspend fun insert(raceKit: RaceKit, eventId: Long) {
        try {
            val id = System.currentTimeMillis()
            val map = hashMapOf(
                "kitId" to id,
                "eventId" to eventId,
                "participantId" to raceKit.participantId,
                "bibNumber" to raceKit.bibNumber,
                "apparelSize" to raceKit.apparelSize.name,
                "collectionStatus" to raceKit.collectionStatus.name,
                "collectionTimestampMillis" to raceKit.collectionTimestampMillis,
                "collectedByStaffId" to raceKit.collectedByStaffId,
                "trackingNumber" to raceKit.trackingNumber,
                "adminNotes" to raceKit.adminNotes
            )
            col.document(id.toString()).set(map).await()
        } catch (e: Exception) { /* ignore */ }
    }

    suspend fun updateStatus(kitId: Long, status: KitCollectionStatus, staffId: String) {
        try {
            col.document(kitId.toString()).update(
                mapOf(
                    "collectionStatus" to status.name,
                    "collectionTimestampMillis" to System.currentTimeMillis(),
                    "collectedByStaffId" to staffId
                )
            ).await()
        } catch (e: Exception) { /* ignore */ }
    }

    suspend fun updateTrackingInfo(kitId: Long, tracking: String, notes: String) {
        try {
            col.document(kitId.toString()).update(
                mapOf("trackingNumber" to tracking, "adminNotes" to notes)
            ).await()
        } catch (e: Exception) { /* ignore */ }
    }

    suspend fun delete(raceKit: RaceKit) {
        try { col.document(raceKit.kitId.toString()).delete().await() }
        catch (e: Exception) { /* ignore */ }
    }
}