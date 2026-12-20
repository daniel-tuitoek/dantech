package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.RequestStatus
import com.example.ui.theme.BrandNeonGreen
import com.example.ui.theme.BrandSolarGold

@Composable
fun RequestStatusTimeline(
    status: String,
    modifier: Modifier = Modifier
) {
    if (status == RequestStatus.CANCELLED) return

    val steps = listOf("Received", "Quoted", "Dispatched", "Done")
    val activeStep = when (status) {
        RequestStatus.PENDING_SURVEY, RequestStatus.SCHEDULED -> 0
        RequestStatus.QUOTED -> 1
        RequestStatus.DISPATCHED, RequestStatus.IN_PROGRESS -> 2
        RequestStatus.COMPLETED -> 3
        else -> 0
    }

    val activeColor = if (status == RequestStatus.PENDING_SURVEY || status == RequestStatus.QUOTED) {
        BrandSolarGold
    } else {
        BrandNeonGreen
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            steps.forEachIndexed { index, _ ->
                val isReached = index <= activeStep
                Box(
                    modifier = Modifier
                        .size(if (index == activeStep) 12.dp else 9.dp)
                        .clip(CircleShape)
                        .background(
                            if (isReached) activeColor
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                )
                if (index < steps.lastIndex) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.5.dp)
                            .background(
                                if (index < activeStep) activeColor
                                else MaterialTheme.colorScheme.outlineVariant
                            )
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            steps.forEachIndexed { index, label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (index == activeStep) FontWeight.Bold else FontWeight.Normal,
                    color = if (index <= activeStep) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun DispatchSummaryStrip(
    openCount: Int,
    quotedOrDispatchedCount: Int,
    confirmedValueKes: Long,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SummaryMetricTile(
            label = "Open",
            value = openCount.toString(),
            accent = BrandSolarGold,
            modifier = Modifier.weight(1f)
        )
        SummaryMetricTile(
            label = "Active",
            value = quotedOrDispatchedCount.toString(),
            accent = BrandNeonGreen,
            modifier = Modifier.weight(1f)
        )
        SummaryMetricTile(
            label = "Confirmed",
            value = "KES ${com.example.model.ShopCatalog.formatNumber(confirmedValueKes.toInt())}",
            accent = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1.4f)
        )
    }
}

@Composable
private fun SummaryMetricTile(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ConfirmDestructiveRequestDialog(
    title: String,
    body: String,
    confirmLabel: String,
    confirmTestTag: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(body) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.testTag(confirmTestTag)
            ) {
                Text(confirmLabel, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.label_keep))
            }
        }
    )
}
