package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CartItemEntity
import com.example.model.QuoteBreakdown
import com.example.model.RepairService
import com.example.model.ShopCatalog
import com.example.ui.QuoteFormState
import com.example.ui.RequestsUiState
import com.example.ui.components.EmptyIllustratedState
import com.example.ui.components.OnlineRequestsContent
import com.example.ui.components.RegionalRateBanner
import com.example.ui.components.TierBadge
import com.example.ui.components.buildQuoteShareText
import com.example.ui.components.sharePlainText
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BrandNeonGreen
import com.example.ui.theme.DantechTextStyles
import com.example.ui.theme.DeepPanelNavy
import com.example.ui.theme.DeepPanelRoyal
import com.example.ui.theme.DeepPanelSlate
import com.example.ui.theme.HighVoltageAmber
import com.example.ui.theme.OnBrandNeonGreen

@Composable
fun QuoteScreen(
    form: QuoteFormState,
    breakdown: QuoteBreakdown,
    distanceKm: Int,
    selectedService: RepairService?,
    cartItems: List<CartItemEntity>,
    requestsState: RequestsUiState,
    isAdmin: Boolean,
    isSubmitting: Boolean,
    onSelectSubTab: (Int) -> Unit,
    onOpenRegionPicker: () -> Unit,
    onDistanceChange: (Int) -> Unit,
    onBrowseServices: () -> Unit,
    onBrowseShop: () -> Unit,
    onClearService: () -> Unit,
    onUpdateCartQty: (String, Int) -> Unit,
    onRemoveCartItem: (String) -> Unit,
    onClearCart: () -> Unit = {},
    onClientNameChange: (String) -> Unit,
    onClientPhoneChange: (String) -> Unit,
    onSiteLocationChange: (String) -> Unit,
    onFaultNotesChange: (String) -> Unit,
    onFaultPhotoSelected: (String?) -> Unit,
    onSubmitRequest: () -> Unit,
    onSendFollowUp: (String, String) -> Unit,
    onCancelRequest: (String, String) -> Unit,
    onDeleteRequest: (String, String) -> Unit,
    onSendAdminResponse: (String, String, String, String, String, String, Long, () -> Unit) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onFaultPhotoSelected(uri.toString())
        }
    }

    val onlineCount = (requestsState as? RequestsUiState.Success)?.items?.size ?: 0
    val secondTabBase = if (isAdmin) stringResource(R.string.label_tab_dispatch)
    else stringResource(R.string.label_tab_orders)

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isAdmin) "Quotes & Dispatch Inbox" else "Quote & Online Requests",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("quote_sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = stringResource(R.string.cd_sign_out),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            SecondaryTabRow(
                selectedTabIndex = form.activeSubTab,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
            ) {
                Tab(
                    selected = form.activeSubTab == 0,
                    onClick = { onSelectSubTab(0) },
                    text = { Text(stringResource(R.string.label_tab_active_quote)) },
                    modifier = Modifier.testTag("quote_tab_active")
                )
                Tab(
                    selected = form.activeSubTab == 1,
                    onClick = { onSelectSubTab(1) },
                    text = {
                        Text(
                            if (onlineCount == 0) secondTabBase
                            else "$secondTabBase ($onlineCount)"
                        )
                    },
                    modifier = Modifier.testTag("quote_tab_orders")
                )
            }

            if (form.activeSubTab == 0) {
                ActiveQuoteContent(
                    form = form,
                    breakdown = breakdown,
                    distanceKm = distanceKm,
                    selectedService = selectedService,
                    cartItems = cartItems,
                    isSubmitting = isSubmitting,
                    onOpenRegionPicker = onOpenRegionPicker,
                    onDistanceChange = onDistanceChange,
                    onBrowseServices = onBrowseServices,
                    onBrowseShop = onBrowseShop,
                    onClearService = onClearService,
                    onUpdateCartQty = onUpdateCartQty,
                    onRemoveCartItem = onRemoveCartItem,
                    onClearCart = onClearCart,
                    onClientNameChange = onClientNameChange,
                    onClientPhoneChange = onClientPhoneChange,
                    onSiteLocationChange = onSiteLocationChange,
                    onFaultNotesChange = onFaultNotesChange,
                    onPickPhoto = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onRemovePhoto = { onFaultPhotoSelected(null) },
                    onSubmitRequest = onSubmitRequest
                )
            } else {
                OnlineRequestsContent(
                    state = requestsState,
                    isAdmin = isAdmin,
                    onStartNewQuote = { onSelectSubTab(0) },
                    onSendFollowUp = onSendFollowUp,
                    onCancelRequest = onCancelRequest,
                    onDeleteRequest = onDeleteRequest,
                    onSendAdminResponse = onSendAdminResponse
                )
            }
        }
    }
}

@Composable
private fun ActiveQuoteContent(
    form: QuoteFormState,
    breakdown: QuoteBreakdown,
    distanceKm: Int,
    selectedService: RepairService?,
    cartItems: List<CartItemEntity>,
    isSubmitting: Boolean,
    onOpenRegionPicker: () -> Unit,
    onDistanceChange: (Int) -> Unit,
    onBrowseServices: () -> Unit,
    onBrowseShop: () -> Unit,
    onClearService: () -> Unit,
    onUpdateCartQty: (String, Int) -> Unit,
    onRemoveCartItem: (String) -> Unit,
    onClearCart: () -> Unit,
    onClientNameChange: (String) -> Unit,
    onClientPhoneChange: (String) -> Unit,
    onSiteLocationChange: (String) -> Unit,
    onFaultNotesChange: (String) -> Unit,
    onPickPhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    onSubmitRequest: () -> Unit
) {
    val context = LocalContext.current
    var showClearCartConfirm by remember { mutableStateOf(false) }

    if (showClearCartConfirm) {
        AlertDialog(
            onDismissRequest = { showClearCartConfirm = false },
            title = { Text(stringResource(R.string.dialog_clear_cart_title)) },
            text = { Text(stringResource(R.string.dialog_clear_cart_body)) },
            confirmButton = {
                Button(
                    onClick = {
                        showClearCartConfirm = false
                        onClearCart()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.testTag("confirm_clear_cart_button")
                ) {
                    Text(stringResource(R.string.label_clear_cart))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearCartConfirm = false }) {
                    Text(stringResource(R.string.label_keep))
                }
            }
        )
    }

    if (selectedService == null && cartItems.isEmpty()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                RegionalRateBanner(
                    region = breakdown.region,
                    distanceKm = distanceKm,
                    onChangeRegion = onOpenRegionPicker,
                    onDistanceChange = onDistanceChange
                )
            }
            item {
                EmptyIllustratedState(
                    title = stringResource(R.string.empty_quote_title),
                    subtitle = stringResource(R.string.empty_quote_subtitle),
                    contentDescription = stringResource(R.string.cd_empty_quote),
                    action = {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onBrowseServices,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrandNeonGreen,
                                    contentColor = OnBrandNeonGreen
                                ),
                                modifier = Modifier.testTag("empty_quote_services_button")
                            ) {
                                Text("Pick Repair", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onBrowseShop,
                                modifier = Modifier.testTag("empty_quote_shop_button")
                            ) {
                                Text("Browse Shop")
                            }
                        }
                    }
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            RegionalRateBanner(
                region = breakdown.region,
                distanceKm = distanceKm,
                onChangeRegion = onOpenRegionPicker,
                onDistanceChange = onDistanceChange
            )
        }

        // Selected Repair Service
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (selectedService == null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Need an electrician?",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Bundle a repair or upgrade service with your parts.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = onBrowseServices) {
                            Text("Add Service")
                        }
                    }
                } else {
                    val srvBreak = breakdown.serviceBreakdown
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TierBadge(tier = selectedService.tier)
                            IconButton(
                                onClick = onClearService,
                                modifier = Modifier.testTag("remove_selected_service_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Remove repair service"
                                )
                            }
                        }
                        Text(
                            text = selectedService.title,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = onBrowseServices) {
                                Text("Change service")
                            }
                            Text(
                                text = ShopCatalog.formatKes(srvBreak?.totalServiceKes ?: 0),
                                style = DantechTextStyles.priceMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Bundled Shop Parts
        if (cartItems.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Bundled Shop Parts (${breakdown.totalPartUnits})",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                            onClick = { showClearCartConfirm = true },
                            modifier = Modifier.testTag("clear_cart_button")
                        ) {
                            Text(
                                text = "Clear",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        TextButton(onClick = onBrowseShop) {
                            Text("+ Add more")
                        }
                    }
                }
            }

            items(cartItems, key = { it.skuId }) { item ->
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${item.skuId} · ${item.packSize}",
                                style = DantechTextStyles.skuCode,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = item.productName,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = ShopCatalog.formatKes(item.lineTotalKes),
                                style = DantechTextStyles.priceSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { onUpdateCartQty(item.skuId, item.quantity - 1) }) {
                            Icon(
                                imageVector = Icons.Outlined.Remove,
                                contentDescription = stringResource(R.string.cd_decrease_qty),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = item.quantity.toString(),
                            style = DantechTextStyles.priceSmall
                        )
                        IconButton(onClick = { onUpdateCartQty(item.skuId, item.quantity + 1) }) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = stringResource(R.string.cd_increase_qty),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(onClick = { onRemoveCartItem(item.skuId) }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = stringResource(R.string.cd_remove_item),
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Fault Photo Attachment (Android Photo Picker - zero permission!)
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Equipment / Circuit Photo (Optional)",
                        style = MaterialTheme.typography.titleSmall
                    )
                    if (form.faultPhotoUri != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(MaterialTheme.shapes.small)
                        ) {
                            AsyncImage(
                                model = form.faultPhotoUri,
                                contentDescription = stringResource(R.string.cd_fault_photo),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                onClick = onRemovePhoto,
                                shape = RoundedCornerShape(50),
                                color = DeepPanelNavy.copy(alpha = 0.85f),
                                contentColor = androidx.compose.ui.graphics.Color.White,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Remove photo",
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Remove",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                        Text(
                            text = stringResource(R.string.label_photo_local_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        OutlinedButton(
                            onClick = onPickPhoto,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("attach_fault_photo_button"),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AddAPhoto,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.label_attach_photo))
                        }
                    }
                }
            }
        }

        // Itemized Regional Cost Summary Card
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = Color.Transparent,
                contentColor = Color.White,
                border = BorderStroke(1.5.dp, BrandNeonGreen.copy(alpha = 0.65f)),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    DeepPanelNavy,
                                    DeepPanelRoyal,
                                    DeepPanelSlate
                                )
                            )
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Instant Regional Quote",
                        style = MaterialTheme.typography.titleMedium,
                        color = HighVoltageAmber
                    )
                    breakdown.serviceBreakdown?.let { sb ->
                        DarkSummaryRow(
                            "Call-Out & Inspection (${sb.region.shortName})",
                            ShopCatalog.formatKes(sb.callOutFeeKes)
                        )
                        if (sb.mileageFeeKes > 0) {
                            DarkSummaryRow(
                                "Upcountry Mileage (${sb.distanceKm} km)",
                                ShopCatalog.formatKes(sb.mileageFeeKes)
                            )
                        }
                        DarkSummaryRow(
                            "Task Labour (${sb.region.multiplier}× multiplier)",
                            ShopCatalog.formatKes(sb.adjustedLabourKes)
                        )
                    }
                    DarkSummaryRow(
                        "Shop Parts Subtotal (${breakdown.totalPartUnits} pcs)",
                        ShopCatalog.formatKes(breakdown.partsSubtotalKes)
                    )
                    HorizontalDivider(color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.2f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total Estimate",
                            style = MaterialTheme.typography.titleMedium,
                            color = androidx.compose.ui.graphics.Color.White
                        )
                        Text(
                            text = ShopCatalog.formatKes(breakdown.grandTotalKes),
                            style = DantechTextStyles.priceLarge,
                            color = HighVoltageAmber
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    OutlinedButton(
                        onClick = {
                            val summary = buildQuoteShareText(
                                breakdown = breakdown,
                                selectedService = selectedService,
                                cartItems = cartItems,
                                clientName = form.clientName,
                                siteLocation = form.siteLocation,
                                faultNotes = form.faultNotes
                            )
                            sharePlainText(
                                context = context,
                                subject = "Dantech Electrical Estimate (${breakdown.region.shortName})",
                                body = summary
                            )
                        },
                        border = BorderStroke(1.dp, BrandNeonGreen.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = BrandNeonGreen
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("share_quote_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.label_share_quote),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Client Booking Form
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Client & Site Details",
                        style = MaterialTheme.typography.titleMedium
                    )
                    OutlinedTextField(
                        value = form.clientName,
                        onValueChange = onClientNameChange,
                        label = { Text("Full Name") },
                        leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                        isError = form.nameError != null,
                        supportingText = form.nameError?.let { err -> { Text(err) } },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quote_name_input")
                    )
                    OutlinedTextField(
                        value = form.clientPhone,
                        onValueChange = onClientPhoneChange,
                        label = { Text("Phone Number (e.g. 07XX XXX XXX)") },
                        leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null) },
                        isError = form.phoneError != null,
                        supportingText = form.phoneError?.let { err -> { Text(err) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quote_phone_input")
                    )
                    OutlinedTextField(
                        value = form.siteLocation,
                        onValueChange = onSiteLocationChange,
                        label = { Text("Estate, Building, or Town") },
                        leadingIcon = { Icon(Icons.Outlined.LocationOn, contentDescription = null) },
                        isError = form.locationError != null,
                        supportingText = form.locationError?.let { err -> { Text(err) } },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quote_location_input")
                    )
                    OutlinedTextField(
                        value = form.faultNotes,
                        onValueChange = onFaultNotesChange,
                        label = { Text("Describe the electrical fault or upgrade") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quote_notes_input")
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onSubmitRequest,
                        enabled = !isSubmitting,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandNeonGreen,
                            contentColor = OnBrandNeonGreen,
                            disabledContainerColor = BrandNeonGreen.copy(alpha = 0.55f),
                            disabledContentColor = OnBrandNeonGreen
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("submit_service_request_button"),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                color = OnBrandNeonGreen,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Sending Online…",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${stringResource(R.string.label_submit_request)} · ${ShopCatalog.formatKes(breakdown.grandTotalKes)}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun DarkSummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.78f),
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = DantechTextStyles.priceSmall,
            color = androidx.compose.ui.graphics.Color.White
        )
    }
}
