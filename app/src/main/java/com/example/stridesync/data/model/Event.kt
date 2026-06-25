package com.example.stridesync.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "events")
data class Event(
    @PrimaryKey(autoGenerate = true)
    val eventId: Long = 0,
    val title: String,
    val description: String,
    val location: String,
    val eventDateMillis: Long,
    val registrationDeadlineMillis: Long,
    val maxParticipants: Int,
    val isActive: Boolean = true,
    val bannerColor: String = "#FF6200EE",
    val categoriesJson: String = "[]",
    val duitnowId: String = "",
    val qrCodeImagePath: String = "",
    val paymentNotes: String = ""
)