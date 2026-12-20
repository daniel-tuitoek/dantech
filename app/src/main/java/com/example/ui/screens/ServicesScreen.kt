package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.model.ComplexityTier
import com.example.model.RegionTier
import com.example.model.RepairCatalog
import com.example.model.RepairService
import com.example.model.ShopCatalog
import com.example.ui.components.EmptyIllustratedState
import com.example.ui.components.RegionalRateBanner
import com.example.ui.components.TierBadge
import com.example.ui.components.complexityColor
import com.example.ui.theme.BrandNeonGreen
import com.example.ui.theme.DantechTextStyles
import com.example.ui.theme.DeepPanelNavy
import com.example.ui.theme.HighVoltageAmber

@Composable
fun ServicesScreen(
    region: RegionTier,
    distanceKm: Int,
    selectedTierFilter: ComplexityTier?,
    searchQuery: String = "",
    services: List<RepairService>,
    activeServiceId: String?,
    onOpenRegionPicker: () -> Unit,
    onDistanceChange: (Int) -> Unit,
    onSelectTierFilter: (ComplexityTier?) -> Unit,
    onSearchQueryChange: (String) -> Unit = {},
    onClearFilters: () -> Unit = {},
    onInspectService: (RepairService) -> Unit,
    onGoToQuote: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val activeService = activeServiceId?.let { RepairCatalog.byId(it) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Electrical Repairs & Upgrades",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "From minor domestic circuits to three-phase industrial panels, priced live for your Kenya region.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                RegionalRateBanner(
                    region = region,
                    distanceKm = distanceKm,
                    onChangeRegion = onOpenRegionPicker,
                    onDistanceChange = onDistanceChange
                )
            }

            if (activeService != null) {
                item {
                    val activeTotal = region.calculateServiceTotalKes(activeService.baseLabourKes, distanceKm).totalServiceKes
                    Surface(
                        onClick = onGoToQuote,
                        shape = MaterialTheme.shapes.medium,
                        color = DeepPanelNavy,
                        border = BorderStroke(1.dp, BrandNeonGreen.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("services_selected_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = BrandNeonGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Attached: ${activeService.title}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = androidx.compose.ui.graphics.Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = ShopCatalog.formatKes(activeTotal),
                                    style = DantechTextStyles.priceSmall,
                                    color = HighVoltageAmber
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Go to quote",
                                tint = BrandNeonGreen,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.label_search_services),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier.testTag("services_clear_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = stringResource(R.string.cd_clear_search)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("services_search_input")
                )
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        FilterChip(
                            selected = selectedTierFilter == null,
                            onClick = { onSelectTierFilter(null) },
                            label = { Text("All (${RepairCatalog.services.size})") },
                            modifier = Modifier.testTag("filter_tier_all")
                        )
                    }
                    items(ComplexityTier.entries, key = { it.level }) { tier ->
                        val accent = complexityColor(tier)
                        FilterChip(
                            selected = selectedTierFilter == tier,
                            onClick = {
                                onSelectTierFilter(if (selectedTierFilter == tier) null else tier)
                            },
                            label = { Text(tier.shortLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent.copy(alpha = 0.16f),
                                selectedLabelColor = accent
                            ),
                            modifier = Modifier.testTag("filter_tier_${tier.level}")
                        )
                    }
                }
            }

            if (services.isEmpty()) {
                item {
                    EmptyIllustratedState(
                        title = stringResource(R.string.empty_services_title),
                        subtitle = stringResource(R.string.empty_services_subtitle),
                        contentDescription = stringResource(R.string.cd_empty_quote),
                        action = {
                            OutlinedButton(
                                onClick = onClearFilters,
                                modifier = Modifier.testTag("services_reset_filters_button")
                            ) {
                                Text("Clear Filters")
                            }
                        }
                    )
                }
            } else {
                items(services, key = { it.id }) { service ->
                    val isSelected = service.id == activeServiceId
                    val breakdown = region.calculateServiceTotalKes(service.baseLabourKes, distanceKm)
                    val accent = complexityColor(service.tier)

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                        else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else accent.copy(alpha = 0.24f)
                        ),
                        shadowElevation = if (isSelected) 2.dp else 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable { onInspectService(service) }
                            .testTag("service_card_${service.id.lowercase()}")
                    ) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(142.dp)
                                    .background(accent)
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        TierBadge(tier = service.tier)
                                        ComplexityBars(level = service.tier.level, accent = accent)
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (isSelected) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.CheckCircle,
                                                        contentDescription = "In quote",
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Text(
                                                        text = "Selected",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Schedule,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = service.estimatedTime,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = service.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = service.shortSummary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column {
                                        Text(
                                            text = "Base ${ShopCatalog.formatKes(service.baseLabourKes)} × ${region.multiplier}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "Labour ${ShopCatalog.formatKes(breakdown.adjustedLabourKes)} + Call-out",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = ShopCatalog.formatKes(breakdown.totalServiceKes),
                                            style = DantechTextStyles.priceMedium,
                                            color = accent
                                        )
                                        Text(
                                            text = if (service.tier.requiresSurveyNote) "Est. incl. call-out" else "Est. total",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun ComplexityBars(
    level: Int,
    accent: androidx.compose.ui.graphics.Color
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        repeat(4) { index ->
            val filled = index < level
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height((5 + index * 2).dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (filled) accent else accent.copy(alpha = 0.22f))
            )
        }
    }
}

