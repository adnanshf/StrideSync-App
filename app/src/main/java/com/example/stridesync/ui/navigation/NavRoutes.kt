package com.example.stridesync.ui.navigation

object NavRoutes {
    const val LOGIN            = "login"
    const val SIGN_UP          = "sign_up"
    const val EVENT_DASHBOARD  = "event_dashboard"
    const val REGISTRATION     = "registration/{eventId}"
    const val ADMIN_CONTROLLER = "admin/{eventId}"
    const val KIT_TRACKER      = "kit_tracker/{eventId}"
    const val USER_MANAGEMENT  = "user_management"
    const val MY_REGISTRATIONS = "my_registrations"
    const val MY_KIT = "my_kit"

    fun registration(eventId: Long)    = "registration/$eventId"
    fun adminController(eventId: Long) = "admin/$eventId"
    fun kitTracker(eventId: Long)      = "kit_tracker/$eventId"
}