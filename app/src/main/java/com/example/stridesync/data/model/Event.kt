package com.example.stridesync.data.model

data class Event(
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