package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Cable
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ElectricalServices
import androidx.compose.material.icons.outlined.Factory
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Plumbing
import androidx.compose.material.icons.outlined.Power
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SolarPower
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ComplexityTier
import com.example.model.RegionTier
import com.example.model.ShopCatalog
import com.example.ui.theme.CatBreakerColor
import com.example.ui.theme.CatCableColor
import com.example.ui.theme.CatConduitColor
import com.example.ui.theme.CatIndustrialColor
import com.example.ui.theme.CatLightColor
import com.example.ui.theme.CatSolarColor
import com.example.ui.theme.CatSpecialColor
import com.example.ui.theme.CatSwitchColor
import com.example.ui.theme.CatToolsColor
import com.example.ui.theme.DantechTextStyles
import com.example.ui.theme.DarkCatBreakerColor
import com.example.ui.theme.DarkCatCableColor
import com.example.ui.theme.DarkCatConduitColor
import com.example.ui.theme.DarkCatIndustrialColor
import com.example.ui.theme.DarkCatLightColor
import com.example.ui.theme.DarkCatSolarColor
import com.example.ui.theme.DarkCatSpecialColor
import com.example.ui.theme.DarkCatSwitchColor
import com.example.ui.theme.DarkCatToolsColor
import com.example.ui.theme.DarkTierAdvancedColor
import com.example.ui.theme.DarkTierComplexColor
import com.example.ui.theme.DarkTierModerateColor
import com.example.ui.theme.DarkTierSimpleColor
import com.example.ui.theme.BrandNeonGreen
import com.example.ui.theme.HighVoltageAmber
import com.example.ui.theme.LocalDantechDarkTheme
import com.example.ui.theme.OnBrandNeonGreen
import com.example.ui.theme.TierAdvancedColor
import com.example.ui.theme.TierComplexColor
import com.example.ui.theme.TierModerateColor
import com.example.ui.theme.TierSimpleColor

@Composable
fun complexityColor(tier: ComplexityTier): Color {
    val isDark = LocalDantechDarkTheme.current
    return when (tier) {
        ComplexityTier.SIMPLE -> if (isDark) DarkTierSimpleColor else TierSimpleColor
        ComplexityTier.MODERATE -> if (isDark) DarkTierModerateColor else TierModerateColor
        ComplexityTier.ADVANCED -> if (isDark) DarkTierAdvancedColor else TierAdvancedColor
        ComplexityTier.COMPLEX -> if (isDark) DarkTierComplexColor else TierComplexColor
    }
}

@Composable
fun categoryColor(code: String): Color {
    val isDark = LocalDantechDarkTheme.current
    return when (code) {
        "CBL" -> if (isDark) DarkCatCableColor else CatCableColor
        "SWT" -> if (isDark) DarkCatSwitchColor else CatSwitchColor
        "BRK" -> if (isDark) DarkCatBreakerColor else CatBreakerColor
        "LGT" -> if (isDark) DarkCatLightColor else CatLightColor
        "SOL" -> if (isDark) DarkCatSolarColor else CatSolarColor
        "CND" -> if (isDark) DarkCatConduitColor else CatConduitColor
        "IND" -> if (isDark) DarkCatIndustrialColor else CatIndustrialColor
        "SPL" -> if (isDark) DarkCatSpecialColor else CatSpecialColor
        "TLS" -> if (isDark) DarkCatToolsColor else CatToolsColor
        else -> MaterialTheme.colorScheme.primary
    }
}

fun categoryIcon(code: String): ImageVector = when (code) {
    "CBL" -> Icons.Outlined.Cable
    "SWT" -> Icons.Outlined.Power
    "BRK" -> Icons.Outlined.Shield
    "LGT" -> Icons.Outlined.Lightbulb
    "SOL" -> Icons.Outlined.SolarPower
    "CND" -> Icons.Outlined.Plumbing
    "IND" -> Icons.Outlined.Factory
    "SPL" -> Icons.Outlined.WaterDrop
    "TLS" -> Icons.Outlined.Build
    else -> Icons.Outlined.ElectricalServices
}

fun categoryImageRes(code: String): Int = when (code) {
    "CBL" -> R.drawable.img_cat_cables
    "SWT" -> R.drawable.img_cat_switches
    "BRK" -> R.drawable.img_cat_breakers
    "LGT" -> R.drawable.img_cat_lighting
    "SOL" -> R.drawable.img_cat_solar
    "CND" -> R.drawable.img_cat_conduits
    "IND" -> R.drawable.img_cat_industrial
    "SPL" -> R.drawable.img_cat_spares
    "TLS" -> R.drawable.img_cat_tools
    else -> R.drawable.img_dantech_hero
}

@Composable
fun RegionPillButton(
    region: RegionTier,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    darkSurface: Boolean = false
) {
    val containerColor = if (darkSurface) {
        Color.White.copy(alpha = 0.16f)
    } else {
        MaterialTheme.colorScheme.secondaryContainer
    }
    val contentColor = if (darkSurface) {
        Color.White
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }
    val borderColor = if (darkSurface) {
        HighVoltageAmber.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.secondary.copy(alpha = 0.40f)
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.testTag("region_selector_pill")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.LocationOn,
                contentDescription = "Selected service region",
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "${region.shortName} · ${region.multiplier}×",
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                imageVector = Icons.Outlined.KeyboardArrowDown,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun TierBadge(
    tier: ComplexityTier,
    modifier: Modifier = Modifier
) {
    val color = complexityColor(tier)
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.13f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.32f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = tier.shortLabel,
                style = MaterialTheme.typography.labelMedium,
                color = color,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun RegionalRateBanner(
    region: RegionTier,
    distanceKm: Int,
    onChangeRegion: () -> Unit,
    onDistanceChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = Color.Transparent,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            MaterialTheme.colorScheme.surfaceContainerLow
                        )
                    )
                )
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = region.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${region.multiplier}× labour · Call-out ${ShopCatalog.formatKes(region.callOutFeeKes)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Surface(
                    onClick = onChangeRegion,
                    shape = RoundedCornerShape(10.dp),
                    color = BrandNeonGreen,
                    contentColor = OnBrandNeonGreen,
                    modifier = Modifier.testTag("change_region_button")
                ) {
                    Text(
                        text = "Change",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            if (region == RegionTier.TIER_C) {
                Spacer(modifier = Modifier.height(10.dp))
                val mileageFee = region.calculateMileageFeeKes(distanceKm)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Distance: $distanceKm km",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (mileageFee == 0) "Within 10 km free zone"
                        else "+${ShopCatalog.formatKes(mileageFee)} mileage",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (mileageFee == 0) MaterialTheme.colorScheme.tertiary
                        else MaterialTheme.colorScheme.secondary
                    )
                }
                Slider(
                    value = distanceKm.toFloat(),
                    onValueChange = { onDistanceChange(it.toInt()) },
                    valueRange = 0f..120f,
                    steps = 23,
                    modifier = Modifier.testTag("distance_km_slider")
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegionPickerSheet(
    selectedRegion: RegionTier,
    onSelectRegion: (RegionTier) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Select Service Region",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Dantech adjusts call-out fees and labour rates automatically based on Kenya regional cost tiers.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))

            RegionTier.entries.forEach { tier ->
                val isSelected = tier == selectedRegion
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onSelectRegion(tier) }
                        .testTag("region_option_${tier.id.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceContainerHighest
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Text(
                                    text = tier.id.last().toString(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tier.shortName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${tier.multiplier}× rate",
                                    style = DantechTextStyles.priceSmall,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.secondary
                                )
                            }
                            Text(
                                text = tier.hubsExample,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Call-out: ${ShopCatalog.formatKes(tier.callOutFeeKes)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (tier.mileageRatePerKmKes > 0) {
                                    Text(
                                        text = "+KES ${tier.mileageRatePerKmKes}/km >${tier.mileageFreeKm}km",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Formula: Call-out + Mileage + (Base Labour × Multiplier) + Parts",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun EmptyIllustratedState(
    title: String,
    subtitle: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    showIllustration: Boolean = true,
    action: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (showIllustration) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = Color.White,
                tonalElevation = 1.dp,
                modifier = Modifier.size(156.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_empty_quote),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.padding(8.dp)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (action != null) {
            Spacer(modifier = Modifier.height(20.dp))
            action()
        }
    }
}
