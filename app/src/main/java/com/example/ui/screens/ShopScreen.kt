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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Sort
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SkuEntity
import com.example.model.ShopCatalog
import com.example.ui.ShopFilterState
import com.example.ui.ShopSortMode
import androidx.compose.material3.FilterChipDefaults
import com.example.ui.components.EmptyIllustratedState
import com.example.ui.components.categoryColor
import com.example.ui.components.categoryIcon
import com.example.ui.components.categoryImageRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BrandNeonGreen
import com.example.ui.theme.DantechTextStyles
import com.example.ui.theme.DeepPanelNavy
import com.example.ui.theme.HighVoltageAmber
import com.example.ui.theme.OnBrandNeonGreen

@Composable
fun ShopScreen(
    isSeeding: Boolean,
    totalSkuCount: Int,
    matchingSkuCount: Int,
    categoryCounts: Map<String, Int>,
    availableBrands: List<String>,
    filter: ShopFilterState,
    skus: List<SkuEntity>,
    cartQuantities: Map<String, Int>,
    cartTotalUnits: Int = 0,
    cartSubtotalKes: Int = 0,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (String?) -> Unit,
    onSelectBrand: (String?) -> Unit,
    onSelectSort: (ShopSortMode) -> Unit,
    onClearFilters: () -> Unit,
    onLoadMore: () -> Unit,
    onInspectSku: (SkuEntity) -> Unit,
    onAddSku: (SkuEntity) -> Unit,
    onUpdateCartQty: (String, Int) -> Unit,
    onViewQuote: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var sortExpanded by remember { mutableStateOf(false) }
    val hasActiveFilters = filter.query.isNotBlank() || filter.categoryCode != null || filter.brand != null

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
        ) {
            // Header + Search + Filters
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 12.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Dantech Parts Shop",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isSeeding) "Indexing catalog…"
                                else "${ShopCatalog.formatNumber(matchingSkuCount)} of ${ShopCatalog.formatNumber(totalSkuCount)} SKUs",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (hasActiveFilters) {
                                Text(
                                    text = "Reset",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable(onClick = onClearFilters)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                        .testTag("shop_quick_reset_filters")
                                )
                            }
                        }
                    }

                    Box {
                        Surface(
                            onClick = { sortExpanded = true },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.testTag("shop_sort_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Sort,
                                    contentDescription = "Sort products",
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Sort",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = sortExpanded,
                            onDismissRequest = { sortExpanded = false }
                        ) {
                            ShopSortMode.entries.forEach { mode ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = mode.label,
                                            fontWeight = if (filter.sortMode == mode) FontWeight.Bold else FontWeight.Normal,
                                            color = if (filter.sortMode == mode) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    onClick = {
                                        onSelectSort(mode)
                                        sortExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = filter.query,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.label_search_skus),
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
                        if (filter.query.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchChange("") },
                                modifier = Modifier.testTag("shop_clear_search_button")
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
                        .testTag("shop_search_input")
                )
            }

            // Category Filter Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = filter.categoryCode == null,
                        onClick = { onSelectCategory(null) },
                        label = { Text("All (${ShopCatalog.formatNumber(totalSkuCount)})") },
                        modifier = Modifier.testTag("shop_cat_all")
                    )
                }
                items(ShopCatalog.categories, key = { it.code }) { cat ->
                    val count = categoryCounts[cat.code] ?: 0
                    val catAccent = categoryColor(cat.code)
                    FilterChip(
                        selected = filter.categoryCode == cat.code,
                        onClick = {
                            onSelectCategory(if (filter.categoryCode == cat.code) null else cat.code)
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = categoryIcon(cat.code),
                                contentDescription = null,
                                tint = catAccent,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(if (count > 0) "${cat.shortName} ($count)" else cat.shortName)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = catAccent.copy(alpha = 0.16f),
                            selectedLabelColor = catAccent,
                            selectedLeadingIconColor = catAccent
                        ),
                        modifier = Modifier.testTag("shop_cat_${cat.code.lowercase()}")
                    )
                }
            }

            // Brand Filter Chips
            if (availableBrands.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 4.dp, bottom = 6.dp)
                ) {
                    item {
                        FilterChip(
                            selected = filter.brand == null,
                            onClick = { onSelectBrand(null) },
                            label = { Text("All Brands") },
                            modifier = Modifier.testTag("shop_brand_all")
                        )
                    }
                    items(availableBrands, key = { it }) { brand ->
                        FilterChip(
                            selected = filter.brand == brand,
                            onClick = {
                                onSelectBrand(if (filter.brand == brand) null else brand)
                            },
                            label = { Text(brand) }
                        )
                    }
                }
            }

            when {
                isSeeding && skus.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator()
                            Text(
                                text = "Loading Dantech price list…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                skus.isEmpty() -> {
                    EmptyIllustratedState(
                        title = stringResource(R.string.empty_search_title),
                        subtitle = stringResource(R.string.empty_search_subtitle),
                        contentDescription = stringResource(R.string.cd_empty_quote),
                        action = {
                            OutlinedButton(
                                onClick = onClearFilters,
                                modifier = Modifier.testTag("shop_reset_filters_button")
                            ) {
                                Text("Clear Filters")
                            }
                        }
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(skus, key = { it.skuId }) { sku ->
                            SkuCard(
                                sku = sku,
                                qtyInCart = cartQuantities[sku.skuId] ?: 0,
                                onClick = { onInspectSku(sku) },
                                onAdd = { onAddSku(sku) },
                                onUpdateQty = { newQty -> onUpdateCartQty(sku.skuId, newQty) }
                            )
                        }

                        if (skus.size < matchingSkuCount) {
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Showing ${skus.size} of ${ShopCatalog.formatNumber(matchingSkuCount)} matching SKUs",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    OutlinedButton(
                                        onClick = onLoadMore,
                                        modifier = Modifier.testTag("shop_load_more_button")
                                    ) {
                                        Text("Load More SKUs")
                                    }
                                }
                            }
                        }
                        item {
                            Spacer(modifier = Modifier.height(if (cartTotalUnits > 0) 84.dp else 12.dp))
                        }
                    }
                }
            }
        }

        // Floating Mini-Cart Bar
        AnimatedVisibility(
            visible = cartTotalUnits > 0,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 840.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Surface(
                onClick = onViewQuote,
                shape = RoundedCornerShape(16.dp),
                color = DeepPanelNavy,
                contentColor = Color.White,
                border = BorderStroke(1.5.dp, BrandNeonGreen.copy(alpha = 0.7f)),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shop_mini_cart_bar")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(BrandNeonGreen.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingBag,
                            contentDescription = null,
                            tint = BrandNeonGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$cartTotalUnits part(s) in quote",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            text = ShopCatalog.formatKes(cartSubtotalKes),
                            style = DantechTextStyles.priceMedium,
                            color = HighVoltageAmber
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = BrandNeonGreen,
                        contentColor = OnBrandNeonGreen
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.label_view_quote),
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
}

@Composable
private fun SkuCard(
    sku: SkuEntity,
    qtyInCart: Int,
    onClick: () -> Unit,
    onAdd: () -> Unit,
    onUpdateQty: (Int) -> Unit
) {
    val catAccent = categoryColor(sku.categoryCode)
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (qtyInCart > 0) 1.5.dp else 1.dp,
            color = if (qtyInCart > 0) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outlineVariant
        ),
        shadowElevation = if (qtyInCart > 0) 2.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("sku_card_${sku.skuId.lowercase()}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, catAccent.copy(alpha = 0.28f)),
                modifier = Modifier.size(68.dp)
            ) {
                Image(
                    painter = painterResource(id = categoryImageRes(sku.categoryCode)),
                    contentDescription = "${sku.categoryName} product photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = sku.skuId,
                        style = DantechTextStyles.skuCode,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (sku.stockStatus == "Low Stock") {
                        Text(
                            text = "Low",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = sku.productName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Text(
                            text = sku.packSize,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = ShopCatalog.formatKes(sku.priceKes),
                        style = DantechTextStyles.priceSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (qtyInCart == 0) {
                Surface(
                    onClick = onAdd,
                    shape = RoundedCornerShape(10.dp),
                    color = BrandNeonGreen,
                    contentColor = OnBrandNeonGreen,
                    modifier = Modifier.testTag("add_sku_${sku.skuId.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddShoppingCart,
                            contentDescription = "Add ${sku.productName}",
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Add",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = BrandNeonGreen
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onUpdateQty(qtyInCart - 1) },
                            modifier = Modifier.testTag("dec_sku_${sku.skuId.lowercase()}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Remove,
                                contentDescription = stringResource(R.string.cd_decrease_qty),
                                tint = OnBrandNeonGreen,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = qtyInCart.toString(),
                            style = DantechTextStyles.priceSmall,
                            color = OnBrandNeonGreen
                        )
                        IconButton(
                            onClick = { onUpdateQty(qtyInCart + 1) },
                            modifier = Modifier.testTag("inc_sku_${sku.skuId.lowercase()}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = stringResource(R.string.cd_increase_qty),
                                tint = OnBrandNeonGreen,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
