package com.example.stridesync.util

import com.example.stridesync.data.model.Participant

/**
 * CR-001: Converts a list of participants into CSV text that opens in
 * Excel or Google Sheets. Personal fields such as IC/passport are left out.
 */
object CsvExporter {

    private val HEADER = listOf(
        "Full Name", "Email", "Phone", "Category", "Apparel Size",
        "Payment Status", "Bib Number", "Kit Delivery", "Registered (ms)"
    )

    fun toCsv(participants: List<Participant>): String {
        val sb = StringBuilder()
        sb.append(HEADER.joinToString(",")).append("\n")
        participants.forEach { p ->
            val row = listOf(
                p.fullName,
                p.email,
                p.phoneNumber,
                p.selectedCategory,
                p.apparelSize.name,
                p.paymentStatus.name,
                p.bibNumber ?: "",
                p.kitDeliveryMethod.name,
                p.registrationTimestampMillis.toString()
            )
            sb.append(row.joinToString(",") { escape(it) }).append("\n")
        }
        return sb.toString()
    }

    /** Wraps a value in quotes when it contains a comma, quote or line break. */
    private fun escape(value: String): String =
        if (value.contains(',') || value.contains('"') || value.contains('\n'))
            "\"" + value.replace("\"", "\"\"") + "\""
        else value
}
