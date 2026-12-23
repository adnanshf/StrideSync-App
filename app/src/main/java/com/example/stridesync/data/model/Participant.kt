package com.example.stridesync.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class RaceCategory { KM_5, KM_10, KM_21, CUSTOM }
enum class ApparelSize  { XS, S, M, L, XL, XXL }
enum class Gender       { MALE, FEMALE, OTHER }
enum class PaymentStatus { PENDING, VERIFIED, REJECTED }
enum class KitDeliveryMethod { SELF_COLLECT, POSTAGE }

@Entity(
    tableName = "participants",
    foreignKeys = [
        ForeignKey(
            entity = Event::class,
            parentColumns = ["eventId"],
            childColumns = ["eventId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["eventId"])]
)
data class Participant(
    @PrimaryKey(autoGenerate = true)
    val participantId: Long = 0,
    val eventId: Long,
    val userId: String = "",   // Firebase Auth UID of the runner who registered
    val fullName: String,
    val icOrPassport: String,
    val email: String,
    val phoneNumber: String,
    val gender: Gender,
    val dateOfBirthMillis: Long,
    val nationality: String,
    val selectedCategory: String,
    val registrationPrice: Double = 0.0,
    val apparelSize: ApparelSize,
    val emergencyContactName: String,
    val emergencyContactPhone: String,
    val emergencyContactRelation: String,
    val paymentStatus: PaymentStatus = PaymentStatus.PENDING,
    val paymentProofUri: String = "",
    val registrationTimestampMillis: Long = System.currentTimeMillis(),
    val bibNumber: String? = null,
    val kitDeliveryMethod: KitDeliveryMethod = KitDeliveryMethod.SELF_COLLECT,
    val deliveryAddress: String = "",
    val deliveryPostcode: String = "",
    val deliveryCity: String = "",
    val deliveryState: String = "",
    val deliveryFee: Double = 0.0
)