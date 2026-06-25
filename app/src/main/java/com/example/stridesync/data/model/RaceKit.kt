package com.example.stridesync.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class KitCollectionStatus {
    NOT_ISSUED,      // Kit not yet prepared
    ISSUED,          // Kit prepared by admin, waiting for distribution
    OUT_FOR_DELIVERY,// Posted/courier sent
    READY_TO_COLLECT,// Available at collection counter
    COLLECTED,       // Runner confirmed received
    UNCLAIMED        // Event day passed, not collected
}

@Entity(
    tableName = "race_kits",
    foreignKeys = [
        ForeignKey(
            entity = Participant::class,
            parentColumns = ["participantId"],
            childColumns = ["participantId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["participantId"], unique = true)]
)
data class RaceKit(
    @PrimaryKey(autoGenerate = true)
    val kitId: Long = 0,
    val participantId: Long,
    val bibNumber: String,
    val apparelSize: ApparelSize,
    val collectionStatus: KitCollectionStatus = KitCollectionStatus.ISSUED,
    val collectionTimestampMillis: Long? = null,
    val collectedByStaffId: String? = null,
    val trackingNumber: String = "",    // For postage
    val adminNotes: String = ""
)