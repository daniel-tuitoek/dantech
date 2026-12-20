package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.ElectricalServices
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CloudServiceRequest
import com.example.data.RequestStatus
import com.example.model.ComplexityTier
import com.example.model.RegionTier
import com.example.model.RepairCatalog
import com.example.model.ShopCatalog
import com.example.ui.components.RegionPillButton
import com.example.ui.components.categoryColor
import com.example.ui.components.categoryImageRes
import com.example.ui.components.complexityColor
import com.example.ui.theme.BrandNeonGreen
import com.example.ui.theme.BrandSolarGold
import com.example.ui.theme.DantechTextStyles
import com.example.ui.theme.DeepPanelNavy
import com.example.ui.theme.DeepPanelRoyal
import com.example.ui.theme.DeepPanelSlate
import com.example.ui.theme.ElectricCyanAccent
import com.example.ui.theme.HighVoltageAmber

@Composable
fun HomeScreen(
    region: RegionTier,
    totalSkuCount: Int,
    categoryCounts: Map<String, Int>,
    orderCount: Int,
    activeQuoteTotalKes: Int = 0,
    activeQuoteItemsCount: Int = 0,
    hasSelectedService: Boolean = false,
    latestActiveRequest: CloudServiceRequest? = null,
    openRequestCount: Int = 0,
    onOpenRegionPicker: () -> Unit,
    onNavigateToServices: (ComplexityTier?) -> Unit,
    onNavigateToShop: (String?) -> Unit,
    onNavigateToActiveQuote: () -> Unit = {},
    onNavigateToOrders: () -> Unit,
    onOpenWebsite: () -> Unit = {},
    isAdmin: Boolean = false,
    onSignOut: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val displaySkuCount = if (totalSkuCount > 0) ShopCatalog.formatNumber(totalSkuCount) else "81"
    val totalJobsCount = RepairCatalog.services.size

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 12.dp)
                        .height(252.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(DeepPanelNavy)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_dantech_hero),
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        DeepPanelNavy.copy(alpha = 0.96f),
                                        DeepPanelRoyal.copy(alpha = 0.84f),
                                        DeepPanelSlate.copy(alpha = 0.36f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    HighVoltageAmber.copy(alpha = 0.30f),
                                                    ElectricCyanAccent.copy(alpha = 0.18f)
                                                )
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = HighVoltageAmber,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Text(
                                    text = if (isAdmin) "DANTECH · ADMIN" else "DANTECH",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RegionPillButton(
                                    region = region,
                                    onClick = onOpenRegionPicker,
                                    darkSurface = true
                                )
                                if (onSignOut != null) {
                                    IconButton(
                                        onClick = onSignOut,
                                        modifier = Modifier.testTag("home_sign_out_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                                            contentDescription = stringResource(R.string.cd_sign_out),
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = stringResource(R.string.hero_title),
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White
                            )
                            Text(
                                text = stringResource(R.string.hero_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth(0.84f)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                onClick = { onNavigateToServices(null) },
                                shape = RoundedCornerShape(12.dp),
                                color = HighVoltageAmber,
                                contentColor = DeepPanelNavy,
                                modifier = Modifier.testTag("hero_book_repair_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Get Regional Estimate",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Actions
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        icon = Icons.Outlined.ElectricalServices,
                        label = stringResource(R.string.action_book_repair),
                        badge = "$totalJobsCount Jobs",
                        accentColor = MaterialTheme.colorScheme.primary,
                        onClick = { onNavigateToServices(null) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_book")
                    )
                    QuickActionTile(
                        icon = Icons.Outlined.Storefront,
                        label = stringResource(R.string.action_browse_shop),
                        badge = "$displaySkuCount",
                        accentColor = MaterialTheme.colorScheme.tertiary,
                        onClick = { onNavigateToShop(null) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_shop")
                    )
                    QuickActionTile(
                        icon = Icons.Outlined.Calculate,
                        label = stringResource(R.string.action_pricing_guide),
                        badge = "${region.multiplier}×",
                        accentColor = MaterialTheme.colorScheme.secondary,
                        onClick = onOpenRegionPicker,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_rates")
                    )
                    QuickActionTile(
                        icon = Icons.Outlined.ReceiptLong,
                        label = stringResource(R.string.action_my_orders),
                        badge = if (orderCount > 0) "$orderCount" else "View",
                        accentColor = categoryColor("SWT"),
                        onClick = onNavigateToOrders,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_orders")
                    )
                }
            }

            // Live Request / Dispatch Status Strip
            if (latestActiveRequest != null || (isAdmin && openRequestCount > 0)) {
                item {
                    val accent = if (isAdmin) BrandSolarGold else BrandNeonGreen
                    Surface(
                        onClick = onNavigateToOrders,
                        shape = MaterialTheme.shapes.medium,
                        color = accent.copy(alpha = 0.13f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("home_live_request_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SupportAgent,
                                    contentDescription = null,
                                    tint = if (isAdmin) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isAdmin) {
                                        "$openRequestCount active dispatch request(s)"
                                    } else {
                                        "${latestActiveRequest?.orderRef} · ${latestActiveRequest?.status}"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = when {
                                        isAdmin -> "Tap to review, assign technicians & respond live."
                                        !latestActiveRequest?.scheduledWindow.isNullOrBlank() ->
                                            "Window: ${latestActiveRequest?.scheduledWindow}"
                                        !latestActiveRequest?.technicianName.isNullOrBlank() ->
                                            "Assigned: ${latestActiveRequest?.technicianName}"
                                        latestActiveRequest?.status == RequestStatus.PENDING_SURVEY ->
                                            "Awaiting on-site survey confirmation from Dantech."
                                        else -> "Live tracking enabled · tap for dispatch updates."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Open requests",
                                tint = if (isAdmin) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Active Quote Ready Strip
            if (activeQuoteItemsCount > 0 || hasSelectedService) {
                item {
                    Surface(
                        onClick = onNavigateToActiveQuote,
                        shape = MaterialTheme.shapes.medium,
                        color = DeepPanelNavy,
                        contentColor = Color.White,
                        border = BorderStroke(1.dp, BrandNeonGreen.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("home_active_quote_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BrandNeonGreen.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ReceiptLong,
                                    contentDescription = null,
                                    tint = BrandNeonGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.label_active_quote_ready),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                val partsText = buildList {
                                    if (hasSelectedService) add("1 service")
                                    if (activeQuoteItemsCount > 0) add("$activeQuoteItemsCount part(s)")
                                }.joinToString(" + ")
                                Text(
                                    text = "$partsText · ${ShopCatalog.formatKes(activeQuoteTotalKes)}",
                                    style = DantechTextStyles.priceSmall,
                                    color = HighVoltageAmber
                                )
                            }
                            Text(
                                text = "Open",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = BrandNeonGreen
                            )
                        }
                    }
                }
            }

            // 4 Repair Complexity Tiers (Simple -> Complex)
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.section_complexity_tiers),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Live labour range for ${region.shortName} (excl. call-out)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "See all",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onNavigateToServices(null) }
                                .padding(horizontal = 10.dp, vertical = 12.dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ComplexityTier.entries.forEach { tier ->
                            val accent = complexityColor(tier)
                            val minKes = region.calculateLabourKes(tier.baseRangeMinKes)
                            val maxKes = region.calculateLabourKes(tier.baseRangeMaxKes)
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
                                shadowElevation = 1.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.medium)
                                    .clickable { onNavigateToServices(tier) }
                                    .testTag("home_tier_card_${tier.level}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(5.dp)
                                            .height(74.dp)
                                            .background(accent)
                                    )
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 14.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(accent.copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "T${tier.level}",
                                                style = DantechTextStyles.priceMedium,
                                                color = accent
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = tier.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = tier.subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "${ShopCatalog.formatKes(minKes)} – ${ShopCatalog.formatKes(maxKes)}" +
                                                    if (tier.level >= 3) "+" else "",
                                                style = DantechTextStyles.priceSmall,
                                                color = accent
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = "Explore ${tier.title}",
                                            tint = accent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Core Systems Photography Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(R.string.section_featured_categories),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FeaturedSystemCard(
                            title = "Breakers & Protection",
                            subtitle = "Powermax, Schneider, Chint",
                            countLabel = "${categoryCounts["BRK"] ?: 0} items",
                            imageRes = R.drawable.img_cat_breakers,
                            contentDescription = "Breakers and consumer units",
                            onClick = { onNavigateToShop("BRK") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("featured_breakers_card")
                        )
                        FeaturedSystemCard(
                            title = "Cables & Wires",
                            subtitle = "EA Cables, HTG, Flex",
                            countLabel = "${categoryCounts["CBL"] ?: 0} items",
                            imageRes = R.drawable.img_cat_cables,
                            contentDescription = "Electrical cables and wires",
                            onClick = { onNavigateToShop("CBL") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("featured_cables_card")
                        )
                    }
                }
            }

            // Horizontal All Shop Categories Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Shop Catalog ($displaySkuCount SKUs)",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Browse",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onNavigateToShop(null) }
                                .padding(horizontal = 10.dp, vertical = 12.dp)
                        )
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(ShopCatalog.categories, key = { it.code }) { cat ->
                            val count = categoryCounts[cat.code] ?: 0
                            val catAccent = categoryColor(cat.code)
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, catAccent.copy(alpha = 0.24f)),
                                shadowElevation = 1.dp,
                                modifier = Modifier
                                    .width(146.dp)
                                    .clip(MaterialTheme.shapes.medium)
                                    .clickable { onNavigateToShop(cat.code) }
                                    .testTag("home_cat_${cat.code.lowercase()}")
                            ) {
                                Column {
                                    Image(
                                        painter = painterResource(id = categoryImageRes(cat.code)),
                                        contentDescription = "${cat.shortName} products",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(82.dp)
                                    )
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = cat.shortName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (count > 0) "$count SKUs" else cat.skuPrefix,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = catAccent
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Dantech Website Portal Card
            item {
                Surface(
                    onClick = onOpenWebsite,
                    shape = MaterialTheme.shapes.medium,
                    color = DeepPanelNavy,
                    contentColor = Color.White,
                    border = BorderStroke(1.dp, BrandNeonGreen.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("home_website_portal_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BrandNeonGreen.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Language,
                                contentDescription = null,
                                tint = BrandNeonGreen,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.website_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Preview the responsive Dantech web portal & price list offline.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = stringResource(R.string.action_open_website),
                            tint = HighVoltageAmber,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    badge: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.22f)),
        shadowElevation = 1.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FeaturedSystemCard(
    title: String,
    subtitle: String,
    countLabel: String,
    imageRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp)
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    DeepPanelNavy.copy(alpha = 0.45f)
                                )
                            )
                        )
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = DeepPanelNavy.copy(alpha = 0.88f),
                    contentColor = HighVoltageAmber,
                    border = BorderStroke(1.dp, HighVoltageAmber.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = countLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
