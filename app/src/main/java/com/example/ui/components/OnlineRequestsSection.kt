package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Engineering
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Reply
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CloudServiceRequest
import com.example.data.RequestStatus
import com.example.model.ShopCatalog
import com.example.ui.RequestsUiState
import com.example.ui.theme.BrandNeonGreen
import com.example.ui.theme.BrandSolarGold
import com.example.ui.theme.DantechTextStyles
import com.example.ui.theme.OnBrandNeonGreen
import com.example.ui.theme.OnBrandSolarGold
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun OnlineRequestsContent(
    state: RequestsUiState,
    isAdmin: Boolean,
    onStartNewQuote: () -> Unit,
    onSendFollowUp: (requestId: String, message: String) -> Unit,
    onCancelRequest: (requestId: String, orderRef: String) -> Unit,
    onDeleteRequest: (requestId: String, orderRef: String) -> Unit,
    onSendAdminResponse: (
        requestId: String,
        orderRef: String,
        status: String,
        adminResponse: String,
        technicianName: String,
        scheduledWindow: String,
        confirmedTotalKes: Long,
        onDone: () -> Unit
    ) -> Unit
) {
    val context = LocalContext.current
    var followUpTarget by remember { mutableStateOf<CloudServiceRequest?>(null) }
    var respondTarget by remember { mutableStateOf<CloudServiceRequest?>(null) }
    var cancelTarget by remember { mutableStateOf<CloudServiceRequest?>(null) }
    var deleteTarget by remember { mutableStateOf<CloudServiceRequest?>(null) }
    var selectedStatusFilter by remember { mutableStateOf("All") }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }

    when (state) {
        RequestsUiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "Syncing live requests…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        is RequestsUiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "Unable to load online requests",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        is RequestsUiState.Success -> {
            val requests = state.items
            if (requests.isEmpty()) {
                EmptyIllustratedState(
                    title = if (isAdmin) stringResource(R.string.empty_dispatch_title)
                    else stringResource(R.string.empty_orders_title),
                    subtitle = if (isAdmin) stringResource(R.string.empty_dispatch_subtitle)
                    else stringResource(R.string.empty_orders_subtitle),
                    contentDescription = stringResource(R.string.cd_empty_quote),
                    action = if (isAdmin) null else {
                        {
                            Button(
                                onClick = onStartNewQuote,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrandNeonGreen,
                                    contentColor = OnBrandNeonGreen
                                )
                            ) {
                                Text("Build a Quote", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                )
            } else {
                val filterOptions = listOf("All", "Open", "Quoted", "Dispatched", "Completed", "Cancelled")
                val filteredRequests = requests.filter { req ->
                    when (selectedStatusFilter) {
                        "Open" -> req.status == RequestStatus.PENDING_SURVEY || req.status == RequestStatus.SCHEDULED
                        "Quoted" -> req.status == RequestStatus.QUOTED
                        "Dispatched" -> req.status == RequestStatus.DISPATCHED || req.status == RequestStatus.IN_PROGRESS
                        "Completed" -> req.status == RequestStatus.COMPLETED
                        "Cancelled" -> req.status == RequestStatus.CANCELLED
                        else -> true
                    }
                }
                val openCount = requests.count {
                    it.status == RequestStatus.PENDING_SURVEY || it.status == RequestStatus.SCHEDULED
                }
                val activeDispatchCount = requests.count {
                    it.status == RequestStatus.QUOTED ||
                        it.status == RequestStatus.DISPATCHED ||
                        it.status == RequestStatus.IN_PROGRESS
                }
                val confirmedSum = requests.sumOf {
                    if (it.status != RequestStatus.CANCELLED) it.confirmedTotalKes else 0L
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isAdmin) BrandSolarGold.copy(alpha = 0.14f)
                            else BrandNeonGreen.copy(alpha = 0.12f),
                            border = BorderStroke(
                                1.dp,
                                if (isAdmin) BrandSolarGold.copy(alpha = 0.45f)
                                else BrandNeonGreen.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isAdmin) Icons.Rounded.SupportAgent else Icons.Rounded.CloudDone,
                                    contentDescription = null,
                                    tint = if (isAdmin) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isAdmin) {
                                        "Admin Dispatch Mode · ${requests.size} live client request(s)"
                                    } else {
                                        "${stringResource(R.string.label_online_sync_badge)} · Updates appear instantly"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    if (isAdmin) {
                        item {
                            DispatchSummaryStrip(
                                openCount = openCount,
                                quotedOrDispatchedCount = activeDispatchCount,
                                confirmedValueKes = confirmedSum
                            )
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            filterOptions.forEach { option ->
                                FilterChip(
                                    selected = selectedStatusFilter == option,
                                    onClick = { selectedStatusFilter = option },
                                    label = { Text(option) },
                                    modifier = Modifier.testTag("requests_filter_${option.lowercase()}")
                                )
                            }
                        }
                    }

                    if (filteredRequests.isEmpty()) {
                        item {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "No $selectedStatusFilter requests",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    TextButton(onClick = { selectedStatusFilter = "All" }) {
                                        Text("Show all (${requests.size})")
                                    }
                                }
                            }
                        }
                    } else {
                        items(filteredRequests, key = { it.id.ifBlank { it.orderRef } }) { req ->
                            CloudRequestCard(
                                req = req,
                                isAdmin = isAdmin,
                                dateLabel = req.createdAt?.toDate()?.let { dateFormat.format(it) } ?: "Sending…",
                                onFollowUp = { followUpTarget = req },
                                onCallClient = { openDialer(context, req.clientPhone) },
                                onShareReceipt = {
                                    sharePlainText(
                                        context = context,
                                        subject = "Dantech Request ${req.orderRef}",
                                        body = buildRequestReceiptText(req)
                                    )
                                },
                                onCancel = { cancelTarget = req },
                                onDelete = { deleteTarget = req },
                                onRespond = { respondTarget = req }
                            )
                        }
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }

    followUpTarget?.let { req ->
        FollowUpDialog(
            request = req,
            onDismiss = { followUpTarget = null },
            onSend = { msg ->
                onSendFollowUp(req.id, msg)
                followUpTarget = null
            }
        )
    }

    respondTarget?.let { req ->
        AdminRespondDialog(
            request = req,
            onDismiss = { respondTarget = null },
            onSubmit = { status, message, technician, window, confirmedTotal ->
                onSendAdminResponse(
                    req.id,
                    req.orderRef,
                    status,
                    message,
                    technician,
                    window,
                    confirmedTotal
                ) { respondTarget = null }
            }
        )
    }
    cancelTarget?.let { req ->
        ConfirmDestructiveRequestDialog(
            title = stringResource(R.string.dialog_cancel_title),
            body = stringResource(R.string.dialog_cancel_body),
            confirmLabel = stringResource(R.string.label_cancel_request),
            confirmTestTag = "confirm_cancel_request_button",
            onConfirm = {
                onCancelRequest(req.id, req.orderRef)
                cancelTarget = null
            },
            onDismiss = { cancelTarget = null }
        )
    }

    deleteTarget?.let { req ->
        ConfirmDestructiveRequestDialog(
            title = stringResource(R.string.dialog_delete_title),
            body = stringResource(R.string.dialog_delete_body),
            confirmLabel = stringResource(R.string.label_confirm),
            confirmTestTag = "confirm_delete_request_button",
            onConfirm = {
                onDeleteRequest(req.id, req.orderRef)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
private fun CloudRequestCard(
    req: CloudServiceRequest,
    isAdmin: Boolean,
    dateLabel: String,
    onFollowUp: () -> Unit,
    onCallClient: () -> Unit,
    onShareReceipt: () -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit,
    onRespond: () -> Unit
) {
    val isCompleted = req.status == RequestStatus.COMPLETED
    val isCancelled = req.status == RequestStatus.CANCELLED
    val isTerminal = isCompleted || isCancelled

    val statusBadgeBg = when (req.status) {
        RequestStatus.DISPATCHED, RequestStatus.IN_PROGRESS, RequestStatus.COMPLETED -> BrandNeonGreen.copy(alpha = 0.22f)
        RequestStatus.QUOTED, RequestStatus.PENDING_SURVEY -> BrandSolarGold.copy(alpha = 0.22f)
        RequestStatus.CANCELLED -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.tertiaryContainer
    }
    val statusBadgeFg = when (req.status) {
        RequestStatus.DISPATCHED, RequestStatus.IN_PROGRESS, RequestStatus.COMPLETED -> MaterialTheme.colorScheme.primary
        RequestStatus.QUOTED, RequestStatus.PENDING_SURVEY -> MaterialTheme.colorScheme.secondary
        RequestStatus.CANCELLED -> MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.onTertiaryContainer
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cloud_request_card_${req.orderRef.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = req.orderRef,
                        style = DantechTextStyles.priceMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = statusBadgeBg,
                        contentColor = statusBadgeFg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isCancelled) Icons.Rounded.Cancel else Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = req.status,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (isAdmin || !isCompleted) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_request_${req.orderRef.lowercase()}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Delete request",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            RequestStatusTimeline(status = req.status)

            req.serviceTitle?.takeIf { it.isNotBlank() }?.let { title ->
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = "${req.clientName} · ${req.clientPhone}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (isAdmin && req.clientEmail.isNotBlank()) {
                Text(
                    text = req.clientEmail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = "${req.siteLocation} (${req.regionLabel})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (req.itemsSummary.isNotBlank()) {
                Text(
                    text = "Items: ${req.itemsSummary}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (req.faultNotes.isNotBlank()) {
                Text(
                    text = "Notes: ${req.faultNotes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (req.clientFollowUp.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Column {
                            Text(
                                text = "Client follow-up",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = req.clientFollowUp,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Admin / Technician Response Box
            val hasResponse = req.adminResponse.isNotBlank() ||
                req.technicianName.isNotBlank() ||
                req.scheduledWindow.isNotBlank() ||
                req.confirmedTotalKes > 0L

            if (hasResponse) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BrandNeonGreen.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, BrandNeonGreen.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SupportAgent,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Dantech Dispatch Response",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (req.adminResponse.isNotBlank()) {
                            Text(
                                text = req.adminResponse,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (req.technicianName.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Engineering,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Technician: ${req.technicianName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        if (req.scheduledWindow.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Window: ${req.scheduledWindow}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        if (req.confirmedTotalKes > 0L) {
                            Text(
                                text = "Confirmed Total: ${ShopCatalog.formatKes(req.confirmedTotalKes.toInt())}",
                                style = DantechTextStyles.priceSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            BreakdownLine(
                label = "Labour + Call-out" + if (req.mileageFeeKes > 0L) " + Mileage" else "",
                value = ShopCatalog.formatKes((req.labourFeeKes + req.callOutFeeKes + req.mileageFeeKes).toInt())
            )
            BreakdownLine(
                label = "Shop Parts (${req.itemCount} pcs)",
                value = ShopCatalog.formatKes(req.partsSubtotalKes.toInt())
            )
            BreakdownLine(
                label = if (req.confirmedTotalKes > 0L) "Initial Estimate" else "Total Estimate",
                value = ShopCatalog.formatKes(req.grandTotalKes.toInt()),
                highlight = req.confirmedTotalKes == 0L
            )

            // Action row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isAdmin) {
                    Button(
                        onClick = onRespond,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandSolarGold,
                            contentColor = OnBrandSolarGold
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_respond_button_${req.orderRef.lowercase()}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Reply,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.label_respond_dispatch),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onCallClient,
                        modifier = Modifier.testTag("call_client_${req.orderRef.lowercase()}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Phone,
                            contentDescription = stringResource(R.string.label_call_client),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onShareReceipt,
                        modifier = Modifier.testTag("share_receipt_${req.orderRef.lowercase()}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = stringResource(R.string.label_share_receipt),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                } else if (!isTerminal) {
                    OutlinedButton(
                        onClick = onFollowUp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("follow_up_button_${req.orderRef.lowercase()}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.label_send_follow_up),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onShareReceipt,
                        modifier = Modifier.testTag("share_receipt_${req.orderRef.lowercase()}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = stringResource(R.string.label_share_receipt),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    TextButton(
                        onClick = onCancel,
                        modifier = Modifier.testTag("cancel_request_button_${req.orderRef.lowercase()}")
                    ) {
                        Text(
                            text = "Cancel",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = onShareReceipt,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("share_receipt_${req.orderRef.lowercase()}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share Summary")
                    }
                }
            }
        }
    }
}

@Composable
private fun FollowUpDialog(
    request: CloudServiceRequest,
    onDismiss: () -> Unit,
    onSend: (String) -> Unit
) {
    var message by remember(request.id) { mutableStateOf(request.clientFollowUp) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Message Dispatch · ${request.orderRef}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Share gate instructions, preferred time, or extra fault details.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { if (it.length <= 1000) message = it },
                    label = { Text("Your message") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("follow_up_message_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSend(message) },
                enabled = message.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandNeonGreen,
                    contentColor = OnBrandNeonGreen
                ),
                modifier = Modifier.testTag("confirm_follow_up_button")
            ) {
                Text("Send", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun AdminRespondDialog(
    request: CloudServiceRequest,
    onDismiss: () -> Unit,
    onSubmit: (
        status: String,
        message: String,
        technician: String,
        window: String,
        confirmedTotal: Long
    ) -> Unit
) {
    var status by remember(request.id) { mutableStateOf(request.status) }
    var responseText by remember(request.id) { mutableStateOf(request.adminResponse) }
    var techName by remember(request.id) { mutableStateOf(request.technicianName) }
    var windowText by remember(request.id) { mutableStateOf(request.scheduledWindow) }
    var totalInput by remember(request.id) {
        mutableStateOf(
            if (request.confirmedTotalKes > 0L) request.confirmedTotalKes.toString()
            else request.grandTotalKes.toString()
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Dispatch Response · ${request.orderRef}") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Status",
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RequestStatus.adminEditable.forEach { option ->
                        FilterChip(
                            selected = status == option,
                            onClick = { status = option },
                            label = { Text(option) }
                        )
                    }
                }
                OutlinedTextField(
                    value = responseText,
                    onValueChange = { if (it.length <= 1500) responseText = it },
                    label = { Text("Response message to client") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_response_text_input")
                )
                OutlinedTextField(
                    value = techName,
                    onValueChange = { if (it.length <= 120) techName = it },
                    label = { Text("Assigned Technician") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_tech_name_input")
                )
                OutlinedTextField(
                    value = windowText,
                    onValueChange = { if (it.length <= 120) windowText = it },
                    label = { Text("Arrival Window (e.g. Today 2:00 PM)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_window_input")
                )
                OutlinedTextField(
                    value = totalInput,
                    onValueChange = { input ->
                        totalInput = input.filter { it.isDigit() }.take(9)
                    },
                    label = { Text("Confirmed Total (KES)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_total_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedTotal = totalInput.toLongOrNull() ?: 0L
                    onSubmit(status, responseText, techName, windowText, parsedTotal)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandNeonGreen,
                    contentColor = OnBrandNeonGreen
                ),
                modifier = Modifier.testTag("admin_submit_response_button")
            ) {
                Text("Send Response", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
