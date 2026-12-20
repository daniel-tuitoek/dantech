package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ElectricalServices
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.ElectricalServices
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.ServiceOrderEntity
import com.example.data.ServiceRequestRepository
import com.example.ui.auth.signOutCompletely
import com.example.ui.components.OrderConfirmationDialog
import com.example.ui.components.RegionPickerSheet
import com.example.ui.components.ServiceDetailSheet
import com.example.ui.components.SkuDetailSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.QuoteScreen
import com.example.ui.screens.ServicesScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.WebsiteScreen
import com.example.ui.theme.BrandNeonGreen
import com.example.ui.theme.BrandSolarGold
import com.example.ui.theme.OnBrandNeonGreen
import com.example.ui.theme.OnBrandSolarGold
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private data class DantechDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private const val ROUTE_HOME = "home"
private const val ROUTE_SERVICES = "services"
private const val ROUTE_SHOP = "shop"
private const val ROUTE_QUOTE = "quote"
private const val ROUTE_WEBSITE = "website"

private val destinations = listOf(
    DantechDestination(ROUTE_HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    DantechDestination(ROUTE_SERVICES, R.string.nav_services, Icons.Rounded.ElectricalServices, Icons.Outlined.ElectricalServices, "nav_services"),
    DantechDestination(ROUTE_SHOP, R.string.nav_shop, Icons.Rounded.Storefront, Icons.Outlined.Storefront, "nav_shop"),
    DantechDestination(ROUTE_QUOTE, R.string.nav_quote, Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_quote")
)

@Composable
fun DantechApp(
    userUid: String = "",
    userEmail: String? = null,
    userDisplayName: String? = null,
    userEmailVerified: Boolean = false,
    viewModel: DantechViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appContext = context.applicationContext
    val cloudViewModel: CloudRequestsViewModel = viewModel(
        key = "cloud_requests_$userUid",
        factory = viewModelFactory {
            initializer {
                val dbId = appContext.getString(R.string.firestore_database_id)
                val firestore = FirebaseFirestore.getInstance(dbId)
                CloudRequestsViewModel(
                    uid = userUid,
                    userEmail = userEmail,
                    emailVerified = userEmailVerified,
                    repository = ServiceRequestRepository(firestore)
                )
            }
        }
    )

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME
    val snackbarHostState = remember { SnackbarHostState() }

    val selectedRegion by viewModel.selectedRegion.collectAsStateWithLifecycle()
    val distanceKm by viewModel.distanceKm.collectAsStateWithLifecycle()
    val selectedTierFilter by viewModel.selectedComplexityFilter.collectAsStateWithLifecycle()
    val serviceSearchQuery by viewModel.serviceSearchQuery.collectAsStateWithLifecycle()
    val selectedService by viewModel.selectedService.collectAsStateWithLifecycle()
    val filteredServices by viewModel.filteredServices.collectAsStateWithLifecycle()
    val shopFilter by viewModel.shopFilter.collectAsStateWithLifecycle()
    val filteredSkus by viewModel.filteredSkus.collectAsStateWithLifecycle()
    val matchingSkuCount by viewModel.matchingSkuCount.collectAsStateWithLifecycle()
    val totalSkuCount by viewModel.totalSkuCount.collectAsStateWithLifecycle()
    val categoryCounts by viewModel.categoryCounts.collectAsStateWithLifecycle()
    val availableBrands by viewModel.availableBrands.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val cartQuantities by viewModel.cartQuantitiesBySku.collectAsStateWithLifecycle()
    val totalCartUnits by viewModel.totalCartUnits.collectAsStateWithLifecycle()
    val quoteForm by viewModel.quoteForm.collectAsStateWithLifecycle()
    val quoteBreakdown by viewModel.quoteBreakdown.collectAsStateWithLifecycle()
    val isSeeding by viewModel.isSeeding.collectAsStateWithLifecycle()

    val showRegionSheet by viewModel.showRegionSheet.collectAsStateWithLifecycle()
    val inspectedService by viewModel.inspectedService.collectAsStateWithLifecycle()
    val recommendedSkus by viewModel.recommendedSkus.collectAsStateWithLifecycle()
    val inspectedSku by viewModel.inspectedSku.collectAsStateWithLifecycle()

    val requestsState by cloudViewModel.requestsState.collectAsStateWithLifecycle()
    val isAdmin by cloudViewModel.isAdmin.collectAsStateWithLifecycle()
    val isSubmitting by cloudViewModel.isSubmitting.collectAsStateWithLifecycle()
    val activeRequestDialog by cloudViewModel.activeRequestDialog.collectAsStateWithLifecycle()
    val liveRequests = (requestsState as? RequestsUiState.Success)?.items.orEmpty()
    val liveOrderCount = liveRequests.size
    val openRequests = liveRequests.filter {
        it.status != com.example.data.RequestStatus.COMPLETED &&
            it.status != com.example.data.RequestStatus.CANCELLED
    }
    val latestActiveRequest = openRequests.firstOrNull()

    val handleSignOut: () -> Unit = {
        scope.launch {
            signOutCompletely(context)
        }
    }

    LaunchedEffect(userDisplayName) {
        viewModel.prefillClientNameIfBlank(userDisplayName)
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }
    LaunchedEffect(cloudViewModel) {
        cloudViewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navigateTo: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val quoteBadgeCount = totalCartUnits + if (selectedService != null) 1 else 0

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail && currentRoute != ROUTE_WEBSITE) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        val navItemColors = NavigationBarItemDefaults.colors(
                            selectedIconColor = OnBrandNeonGreen,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = BrandNeonGreen,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val badge = if (dest.route == ROUTE_QUOTE) quoteBadgeCount else 0
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                colors = navItemColors,
                                icon = {
                                    NavIconWithBadge(
                                        icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        label = stringResource(dest.labelRes),
                                        badgeCount = badge
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && currentRoute != ROUTE_WEBSITE) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets(0))
                    ) {
                        val railItemColors = NavigationRailItemDefaults.colors(
                            selectedIconColor = OnBrandNeonGreen,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = BrandNeonGreen,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val badge = if (dest.route == ROUTE_QUOTE) quoteBadgeCount else 0
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                colors = railItemColors,
                                icon = {
                                    NavIconWithBadge(
                                        icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        label = stringResource(dest.labelRes),
                                        badgeCount = badge
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_HOME) {
                        HomeScreen(
                            region = selectedRegion,
                            totalSkuCount = totalSkuCount,
                            categoryCounts = categoryCounts,
                            orderCount = liveOrderCount,
                            activeQuoteTotalKes = quoteBreakdown.grandTotalKes,
                            activeQuoteItemsCount = totalCartUnits,
                            hasSelectedService = selectedService != null,
                            latestActiveRequest = latestActiveRequest,
                            openRequestCount = openRequests.size,
                            onOpenRegionPicker = viewModel::openRegionSheet,
                            onNavigateToServices = { tier ->
                                viewModel.selectComplexityFilter(tier)
                                navigateTo(ROUTE_SERVICES)
                            },
                            onNavigateToShop = { categoryCode ->
                                viewModel.selectShopCategory(categoryCode)
                                navigateTo(ROUTE_SHOP)
                            },
                            onNavigateToActiveQuote = {
                                viewModel.selectQuoteSubTab(0)
                                navigateTo(ROUTE_QUOTE)
                            },
                            onNavigateToOrders = {
                                viewModel.selectQuoteSubTab(1)
                                navigateTo(ROUTE_QUOTE)
                            },
                            onOpenWebsite = {
                                navController.navigate(ROUTE_WEBSITE) {
                                    launchSingleTop = true
                                }
                            },
                            isAdmin = isAdmin,
                            onSignOut = handleSignOut
                        )
                    }

                    composable(ROUTE_WEBSITE) {
                        WebsiteScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(ROUTE_SERVICES) {
                        ServicesScreen(
                            region = selectedRegion,
                            distanceKm = distanceKm,
                            selectedTierFilter = selectedTierFilter,
                            searchQuery = serviceSearchQuery,
                            services = filteredServices,
                            activeServiceId = selectedService?.id,
                            onOpenRegionPicker = viewModel::openRegionSheet,
                            onDistanceChange = viewModel::updateDistanceKm,
                            onSelectTierFilter = viewModel::selectComplexityFilter,
                            onSearchQueryChange = viewModel::updateServiceSearchQuery,
                            onClearFilters = viewModel::clearServiceFilters,
                            onInspectService = viewModel::inspectService,
                            onGoToQuote = {
                                viewModel.selectQuoteSubTab(0)
                                navigateTo(ROUTE_QUOTE)
                            }
                        )
                    }

                    composable(ROUTE_SHOP) {
                        ShopScreen(
                            isSeeding = isSeeding,
                            totalSkuCount = totalSkuCount,
                            matchingSkuCount = matchingSkuCount,
                            categoryCounts = categoryCounts,
                            availableBrands = availableBrands,
                            filter = shopFilter,
                            skus = filteredSkus,
                            cartQuantities = cartQuantities,
                            cartTotalUnits = totalCartUnits,
                            cartSubtotalKes = quoteBreakdown.partsSubtotalKes,
                            onSearchChange = viewModel::updateSearchQuery,
                            onSelectCategory = viewModel::selectShopCategory,
                            onSelectBrand = viewModel::selectShopBrand,
                            onSelectSort = viewModel::selectShopSort,
                            onClearFilters = viewModel::clearShopFilters,
                            onLoadMore = viewModel::loadMoreSkus,
                            onInspectSku = viewModel::inspectSku,
                            onAddSku = { sku -> viewModel.addToCart(sku, 1) },
                            onUpdateCartQty = viewModel::updateCartQuantity,
                            onViewQuote = {
                                viewModel.selectQuoteSubTab(0)
                                navigateTo(ROUTE_QUOTE)
                            }
                        )
                    }

                    composable(ROUTE_QUOTE) {
                        QuoteScreen(
                            form = quoteForm,
                            breakdown = quoteBreakdown,
                            distanceKm = distanceKm,
                            selectedService = selectedService,
                            cartItems = cartItems,
                            requestsState = requestsState,
                            isAdmin = isAdmin,
                            isSubmitting = isSubmitting,
                            onSelectSubTab = viewModel::selectQuoteSubTab,
                            onOpenRegionPicker = viewModel::openRegionSheet,
                            onDistanceChange = viewModel::updateDistanceKm,
                            onBrowseServices = { navigateTo(ROUTE_SERVICES) },
                            onBrowseShop = { navigateTo(ROUTE_SHOP) },
                            onClearService = viewModel::clearSelectedService,
                            onUpdateCartQty = viewModel::updateCartQuantity,
                            onRemoveCartItem = viewModel::removeCartItem,
                            onClearCart = viewModel::clearCart,
                            onClientNameChange = viewModel::updateClientName,
                            onClientPhoneChange = viewModel::updateClientPhone,
                            onSiteLocationChange = viewModel::updateSiteLocation,
                            onFaultNotesChange = viewModel::updateFaultNotes,
                            onFaultPhotoSelected = viewModel::updateFaultPhotoUri,
                            onSubmitRequest = {
                                val draft = viewModel.buildCloudRequestDraft(
                                    userUid = userUid,
                                    userEmail = userEmail.orEmpty()
                                )
                                if (draft != null) {
                                    cloudViewModel.submitOnlineRequest(draft) { saved ->
                                        viewModel.onOnlineRequestSubmitted(saved)
                                    }
                                }
                            },
                            onSendFollowUp = cloudViewModel::sendClientFollowUp,
                            onCancelRequest = cloudViewModel::cancelRequest,
                            onDeleteRequest = cloudViewModel::deleteRequest,
                            onSendAdminResponse = cloudViewModel::sendAdminResponse,
                            onSignOut = handleSignOut
                        )
                    }
                }
            }
        }
    }

    if (showRegionSheet) {
        RegionPickerSheet(
            selectedRegion = selectedRegion,
            onSelectRegion = viewModel::selectRegion,
            onDismiss = viewModel::dismissRegionSheet
        )
    }

    inspectedService?.let { service ->
        ServiceDetailSheet(
            service = service,
            region = selectedRegion,
            distanceKm = distanceKm,
            recommendedSkus = recommendedSkus,
            cartQuantities = cartQuantities,
            onAddSku = { sku -> viewModel.addToCart(sku, 1) },
            onBookService = { srv ->
                viewModel.selectServiceForQuote(srv)
                navigateTo(ROUTE_QUOTE)
            },
            onDismiss = viewModel::dismissServiceSheet
        )
    }

    inspectedSku?.let { sku ->
        SkuDetailSheet(
            sku = sku,
            existingQty = cartQuantities[sku.skuId] ?: 0,
            onAddToCart = viewModel::addToCart,
            onDismiss = viewModel::dismissSkuSheet
        )
    }

    activeRequestDialog?.let { req ->
        OrderConfirmationDialog(
            order = ServiceOrderEntity(
                orderRef = req.orderRef,
                createdAtMillis = req.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                clientName = req.clientName,
                clientPhone = req.clientPhone,
                siteLocation = req.siteLocation,
                regionTierId = req.regionTierId,
                regionLabel = req.regionLabel,
                distanceKm = req.distanceKm.toInt(),
                serviceId = req.serviceId,
                serviceTitle = req.serviceTitle,
                callOutFeeKes = req.callOutFeeKes.toInt(),
                mileageFeeKes = req.mileageFeeKes.toInt(),
                labourFeeKes = req.labourFeeKes.toInt(),
                partsSubtotalKes = req.partsSubtotalKes.toInt(),
                grandTotalKes = req.grandTotalKes.toInt(),
                itemCount = req.itemCount.toInt(),
                itemsSummary = req.itemsSummary,
                faultNotes = req.faultNotes,
                faultPhotoUri = null,
                status = req.status
            ),
            onDismiss = cloudViewModel::dismissSubmittedDialog
        )
    }
}

@Composable
private fun NavIconWithBadge(
    icon: ImageVector,
    label: String,
    badgeCount: Int
) {
    if (badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = BrandSolarGold,
                    contentColor = OnBrandSolarGold
                ) {
                    Text(if (badgeCount > 99) "99+" else badgeCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = label)
    }
}
