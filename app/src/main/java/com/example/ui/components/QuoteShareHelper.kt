package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.data.CartItemEntity
import com.example.data.CloudServiceRequest
import com.example.model.QuoteBreakdown
import com.example.model.RepairService
import com.example.model.ShopCatalog
import java.text.SimpleDateFormat
import java.util.Locale

fun buildQuoteShareText(
    breakdown: QuoteBreakdown,
    selectedService: RepairService?,
    cartItems: List<CartItemEntity>,
    clientName: String,
    siteLocation: String,
    faultNotes: String
): String {
    val lines = mutableListOf<String>()
    lines += "DANTECH ELECTRICAL — ESTIMATE SUMMARY"
    lines += "Region: ${breakdown.region.title} (${breakdown.region.multiplier}× labour)"
    if (clientName.isNotBlank()) lines += "Client: ${clientName.trim()}"
    if (siteLocation.isNotBlank()) lines += "Site: ${siteLocation.trim()}"
    lines += ""

    selectedService?.let { srv ->
        lines += "Repair Service: ${srv.title} (${srv.tier.shortLabel})"
        breakdown.serviceBreakdown?.let { sb ->
            lines += "  • Call-out & Inspection: ${ShopCatalog.formatKes(sb.callOutFeeKes)}"
            if (sb.mileageFeeKes > 0) {
                lines += "  • Upcountry Mileage (${sb.distanceKm} km): ${ShopCatalog.formatKes(sb.mileageFeeKes)}"
            }
            lines += "  • Adjusted Labour: ${ShopCatalog.formatKes(sb.adjustedLabourKes)}"
        }
        lines += ""
    }

    if (cartItems.isNotEmpty()) {
        lines += "Parts List (${breakdown.totalPartUnits} pcs):"
        cartItems.forEach { item ->
            lines += "  • ${item.quantity}× ${item.productName} (${item.skuId}) — ${ShopCatalog.formatKes(item.lineTotalKes)}"
        }
        lines += "  Parts Subtotal: ${ShopCatalog.formatKes(breakdown.partsSubtotalKes)}"
        lines += ""
    }

    if (faultNotes.isNotBlank()) {
        lines += "Notes: ${faultNotes.trim()}"
        lines += ""
    }

    lines += "TOTAL ESTIMATE: ${ShopCatalog.formatKes(breakdown.grandTotalKes)}"
    if (selectedService?.tier?.requiresSurveyNote == true) {
        lines += "Note: Final quote confirmed after on-site technical survey."
    }
    return lines.joinToString("\n")
}

fun buildRequestReceiptText(req: CloudServiceRequest): String {
    val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    val submittedAt = req.createdAt?.toDate()?.let { dateFormat.format(it) } ?: "Pending sync"
    val lines = mutableListOf<String>()
    lines += "DANTECH ELECTRICAL — REQUEST ${req.orderRef}"
    lines += "Status: ${req.status}"
    lines += "Date: $submittedAt"
    lines += "Client: ${req.clientName} (${req.clientPhone})"
    lines += "Site: ${req.siteLocation} · ${req.regionLabel}"
    lines += ""
    req.serviceTitle?.takeIf { it.isNotBlank() }?.let { lines += "Service: $it" }
    if (req.itemsSummary.isNotBlank()) lines += "Items: ${req.itemsSummary}"
    if (req.faultNotes.isNotBlank()) lines += "Notes: ${req.faultNotes}"
    lines += ""
    lines += "Labour + Call-out: ${ShopCatalog.formatKes((req.labourFeeKes + req.callOutFeeKes + req.mileageFeeKes).toInt())}"
    lines += "Parts Subtotal (${req.itemCount} pcs): ${ShopCatalog.formatKes(req.partsSubtotalKes.toInt())}"
    lines += "Initial Estimate: ${ShopCatalog.formatKes(req.grandTotalKes.toInt())}"
    if (req.confirmedTotalKes > 0L) {
        lines += "Confirmed Total: ${ShopCatalog.formatKes(req.confirmedTotalKes.toInt())}"
    }
    if (req.technicianName.isNotBlank()) lines += "Technician: ${req.technicianName}"
    if (req.scheduledWindow.isNotBlank()) lines += "Arrival Window: ${req.scheduledWindow}"
    if (req.adminResponse.isNotBlank()) lines += "Dispatch Note: ${req.adminResponse}"
    return lines.joinToString("\n")
}

fun sharePlainText(context: Context, subject: String, body: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
    }
    val chooser = Intent.createChooser(sendIntent, subject).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching {
        context.startActivity(chooser)
    }.onFailure {
        Toast.makeText(context, "No sharing app available on this device.", Toast.LENGTH_SHORT).show()
    }
}

fun openDialer(context: Context, phoneNumber: String) {
    val cleanPhone = phoneNumber.filter { it.isDigit() || it == '+' }
    if (cleanPhone.length < 4) {
        Toast.makeText(context, "Phone number is not valid to dial.", Toast.LENGTH_SHORT).show()
        return
    }
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanPhone")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching {
        context.startActivity(intent)
    }.onFailure {
        Toast.makeText(context, "No phone dialer app found.", Toast.LENGTH_SHORT).show()
    }
}
