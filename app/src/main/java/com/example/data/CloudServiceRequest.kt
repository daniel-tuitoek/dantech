package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudServiceRequest(
    @DocumentId
    val id: String = "",
    val userId: String = "",
    val clientEmail: String = "",
    val orderRef: String = "",
    val clientName: String = "",
    val clientPhone: String = "",
    val siteLocation: String = "",
    val regionTierId: String = "",
    val regionLabel: String = "",
    val distanceKm: Long = 0L,
    val serviceId: String? = null,
    val serviceTitle: String? = null,
    val callOutFeeKes: Long = 0L,
    val mileageFeeKes: Long = 0L,
    val labourFeeKes: Long = 0L,
    val partsSubtotalKes: Long = 0L,
    val grandTotalKes: Long = 0L,
    val itemCount: Long = 0L,
    val itemsSummary: String = "",
    val faultNotes: String = "",
    val status: String = RequestStatus.SCHEDULED,
    val clientFollowUp: String = "",
    val adminResponse: String = "",
    val technicianName: String = "",
    val scheduledWindow: String = "",
    val confirmedTotalKes: Long = 0L,
    @ServerTimestamp
    val createdAt: Timestamp? = null,
    @ServerTimestamp
    val updatedAt: Timestamp? = null,
    val respondedAt: Timestamp? = null
) {
    /**
     * Converts this request to a strict Firestore create map matching firestore.rules:
     * omits "id" and "respondedAt", strips nulls, and uses FieldValue.serverTimestamp().
     */
    fun toCreateMap(): Map<String, Any> {
        val map = mutableMapOf<String, Any>(
            "userId" to userId,
            "clientEmail" to clientEmail,
            "orderRef" to orderRef.take(40),
            "clientName" to clientName.take(120),
            "clientPhone" to clientPhone.take(30),
            "siteLocation" to siteLocation.take(240),
            "regionTierId" to regionTierId.take(40),
            "regionLabel" to regionLabel.take(80),
            "distanceKm" to distanceKm.coerceIn(0L, 1000L),
            "callOutFeeKes" to callOutFeeKes.coerceIn(0L, 10_000_000L),
            "mileageFeeKes" to mileageFeeKes.coerceIn(0L, 10_000_000L),
            "labourFeeKes" to labourFeeKes.coerceIn(0L, 50_000_000L),
            "partsSubtotalKes" to partsSubtotalKes.coerceIn(0L, 100_000_000L),
            "grandTotalKes" to grandTotalKes.coerceIn(0L, 150_000_000L),
            "itemCount" to itemCount.coerceIn(0L, 10_000L),
            "itemsSummary" to itemsSummary.take(1200),
            "faultNotes" to faultNotes.take(1500),
            "status" to if (status == RequestStatus.PENDING_SURVEY) RequestStatus.PENDING_SURVEY else RequestStatus.SCHEDULED,
            "clientFollowUp" to "",
            "adminResponse" to "",
            "technicianName" to "",
            "scheduledWindow" to "",
            "confirmedTotalKes" to 0L,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        serviceId?.takeIf { it.isNotBlank() }?.let { map["serviceId"] = it.take(80) }
        serviceTitle?.takeIf { it.isNotBlank() }?.let { map["serviceTitle"] = it.take(180) }
        return map
    }
}

object RequestStatus {
    const val PENDING_SURVEY = "Pending Survey"
    const val SCHEDULED = "Scheduled"
    const val QUOTED = "Quoted"
    const val DISPATCHED = "Dispatched"
    const val IN_PROGRESS = "In Progress"
    const val COMPLETED = "Completed"
    const val CANCELLED = "Cancelled"

    val all: List<String> = listOf(
        PENDING_SURVEY,
        SCHEDULED,
        QUOTED,
        DISPATCHED,
        IN_PROGRESS,
        COMPLETED,
        CANCELLED
    )

    val adminEditable: List<String> = listOf(
        PENDING_SURVEY,
        SCHEDULED,
        QUOTED,
        DISPATCHED,
        IN_PROGRESS,
        COMPLETED,
        CANCELLED
    )
}
