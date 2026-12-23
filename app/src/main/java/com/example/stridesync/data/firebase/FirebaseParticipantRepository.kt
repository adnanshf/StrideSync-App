package com.example.stridesync.data.firebase

import com.example.stridesync.data.model.*
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseParticipantRepository {

    private val db  = FirebaseFirestore.getInstance()
    private val col = db.collection("participants")

    private fun docToParticipant(data: Map<String, Any?>, id: String): Participant? {
        return try {
            Participant(
                participantId = (data["participantId"] as? Long) ?: id.toLongOrNull() ?: 0L,
                eventId = (data["eventId"] as? Long) ?: 0L,
                userId = data["userId"] as? String ?: "",   // legacy docs stored 0 (Long) -> treated as unassigned
                fullName = data["fullName"] as? String ?: "",
                icOrPassport = data["icOrPassport"] as? String ?: "",
                email = data["email"] as? String ?: "",
                phoneNumber = data["phoneNumber"] as? String ?: "",
                gender = try { Gender.valueOf(data["gender"] as? String ?: "MALE") } catch (e: Exception) { Gender.MALE },
                dateOfBirthMillis = (data["dateOfBirthMillis"] as? Long) ?: 0L,
                nationality = data["nationality"] as? String ?: "",
                selectedCategory = data["selectedCategory"] as? String ?: "",
                registrationPrice = (data["registrationPrice"] as? Double) ?: 0.0,
                apparelSize = try { ApparelSize.valueOf(data["apparelSize"] as? String ?: "M") } catch (e: Exception) { ApparelSize.M },
                emergencyContactName = data["emergencyContactName"] as? String ?: "",
                emergencyContactPhone = data["emergencyContactPhone"] as? String ?: "",
                emergencyContactRelation = data["emergencyContactRelation"] as? String ?: "",
                paymentStatus = try { PaymentStatus.valueOf(data["paymentStatus"] as? String ?: "PENDING") } catch (e: Exception) { PaymentStatus.PENDING },
                paymentProofUri = data["paymentProofUri"] as? String ?: "",
                registrationTimestampMillis = (data["registrationTimestampMillis"] as? Long) ?: System.currentTimeMillis(),
                bibNumber = data["bibNumber"] as? String,
                kitDeliveryMethod = try { KitDeliveryMethod.valueOf(data["kitDeliveryMethod"] as? String ?: "SELF_COLLECT") } catch (e: Exception) { KitDeliveryMethod.SELF_COLLECT },
                deliveryAddress = data["deliveryAddress"] as? String ?: "",
                deliveryPostcode = data["deliveryPostcode"] as? String ?: "",
                deliveryCity = data["deliveryCity"] as? String ?: "",
                deliveryState = data["deliveryState"] as? String ?: "",
                deliveryFee = (data["deliveryFee"] as? Double) ?: 0.0
            )
        } catch (e: Exception) { null }
    }

    fun getByEvent(eventId: Long): Flow<List<Participant>> = callbackFlow {
        val listener = col.whereEqualTo("eventId", eventId)
            .addSnapshotListener { snap, error ->
                if (error != null) { trySend(emptyList()); return@addSnapshotListener }
                val list = snap?.documents?.mapNotNull { doc ->
                    docToParticipant(doc.data ?: emptyMap(), doc.id)
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    fun getByUser(userId: String): Flow<List<Participant>> = callbackFlow {
        if (userId.isBlank()) { trySend(emptyList()); close(); return@callbackFlow }
        val listener = col.whereEqualTo("userId", userId)
            .addSnapshotListener { snap, error ->
                if (error != null) { trySend(emptyList()); return@addSnapshotListener }
                val list = snap?.documents?.mapNotNull { doc ->
                    docToParticipant(doc.data ?: emptyMap(), doc.id)
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    fun searchByEvent(eventId: Long, query: String): Flow<List<Participant>> = callbackFlow {
        val listener = col.whereEqualTo("eventId", eventId)
            .addSnapshotListener { snap, error ->
                if (error != null) { trySend(emptyList()); return@addSnapshotListener }
                val list = snap?.documents?.mapNotNull { doc ->
                    docToParticipant(doc.data ?: emptyMap(), doc.id)
                }?.filter {
                    it.fullName.contains(query, ignoreCase = true) ||
                            it.icOrPassport.contains(query, ignoreCase = true)
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun insert(participant: Participant): String {
        return try {
            val id = System.currentTimeMillis()
            val p = participant.copy(participantId = id)
            val map = hashMapOf(
                "participantId" to p.participantId,
                "eventId" to p.eventId,
                "userId" to p.userId,
                "fullName" to p.fullName,
                "icOrPassport" to p.icOrPassport,
                "email" to p.email,
                "phoneNumber" to p.phoneNumber,
                "gender" to p.gender.name,
                "dateOfBirthMillis" to p.dateOfBirthMillis,
                "nationality" to p.nationality,
                "selectedCategory" to p.selectedCategory,
                "registrationPrice" to p.registrationPrice,
                "apparelSize" to p.apparelSize.name,
                "emergencyContactName" to p.emergencyContactName,
                "emergencyContactPhone" to p.emergencyContactPhone,
                "emergencyContactRelation" to p.emergencyContactRelation,
                "paymentStatus" to p.paymentStatus.name,
                "paymentProofUri" to p.paymentProofUri,
                "registrationTimestampMillis" to p.registrationTimestampMillis,
                "bibNumber" to p.bibNumber,
                "kitDeliveryMethod" to p.kitDeliveryMethod.name,
                "deliveryAddress" to p.deliveryAddress,
                "deliveryPostcode" to p.deliveryPostcode,
                "deliveryCity" to p.deliveryCity,
                "deliveryState" to p.deliveryState,
                "deliveryFee" to p.deliveryFee
            )
            col.document(id.toString()).set(map).await()
            id.toString()
        } catch (e: Exception) { "" }
    }

    suspend fun update(participant: Participant) {
        try {
            val map = hashMapOf(
                "participantId" to participant.participantId,
                "eventId" to participant.eventId,
                "userId" to participant.userId,
                "fullName" to participant.fullName,
                "icOrPassport" to participant.icOrPassport,
                "email" to participant.email,
                "phoneNumber" to participant.phoneNumber,
                "gender" to participant.gender.name,
                "dateOfBirthMillis" to participant.dateOfBirthMillis,
                "nationality" to participant.nationality,
                "selectedCategory" to participant.selectedCategory,
                "registrationPrice" to participant.registrationPrice,
                "apparelSize" to participant.apparelSize.name,
                "emergencyContactName" to participant.emergencyContactName,
                "emergencyContactPhone" to participant.emergencyContactPhone,
                "emergencyContactRelation" to participant.emergencyContactRelation,
                "paymentStatus" to participant.paymentStatus.name,
                "paymentProofUri" to participant.paymentProofUri,
                "bibNumber" to participant.bibNumber,
                "kitDeliveryMethod" to participant.kitDeliveryMethod.name,
                "deliveryAddress" to participant.deliveryAddress,
                "deliveryPostcode" to participant.deliveryPostcode,
                "deliveryCity" to participant.deliveryCity,
                "deliveryState" to participant.deliveryState,
                "deliveryFee" to participant.deliveryFee
            )
            col.document(participant.participantId.toString()).set(map).await()
        } catch (e: Exception) { /* ignore */ }
    }

    suspend fun delete(participant: Participant) {
        try { col.document(participant.participantId.toString()).delete().await() }
        catch (e: Exception) { /* ignore */ }
    }

    suspend fun getCount(eventId: Long): Int {
        return try { col.whereEqualTo("eventId", eventId).get().await().size() }
        catch (e: Exception) { 0 }
    }
}