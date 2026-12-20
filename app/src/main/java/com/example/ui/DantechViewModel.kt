package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CartItemEntity
import com.example.data.DantechDatabase
import com.example.data.DantechRepository
import com.example.data.ServiceOrderEntity
import com.example.data.SkuEntity
import com.example.model.ComplexityTier
import com.example.model.QuoteBreakdown
import com.example.model.RegionTier
import com.example.model.RepairCatalog
import com.example.model.RepairService
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class ShopSortMode(val key: String, val label: String) {
    SKU("SKU", "SKU Code"),
    PRICE_ASC("PRICE_ASC", "Price: Low → High"),
    PRICE_DESC("PRICE_DESC", "Price: High → Low"),
    BRAND("BRAND", "Brand A–Z")
}

data class ShopFilterState(
    val query: String = "",
    val categoryCode: String? = null,
    val brand: String? = null,
    val sortMode: ShopSortMode = ShopSortMode.SKU,
    val limit: Int = 120
)

data class QuoteFormState(
    val clientName: String = "",
    val clientPhone: String = "",
    val siteLocation: String = "",
    val faultNotes: String = "",
    val faultPhotoUri: String? = null,
    val activeSubTab: Int = 0, // 0 = Active Quote, 1 = Submitted Orders
    val nameError: String? = null,
    val phoneError: String? = null,
    val locationError: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class DantechViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DantechRepository(
        DantechDatabase.getInstance(application).dantechDao()
    )

    private val _selectedRegion = MutableStateFlow(RegionTier.TIER_A)
    val selectedRegion: StateFlow<RegionTier> = _selectedRegion.asStateFlow()

    private val _distanceKm = MutableStateFlow(15)
    val distanceKm: StateFlow<Int> = _distanceKm.asStateFlow()

    private val _selectedComplexityFilter = MutableStateFlow<ComplexityTier?>(null)
    val selectedComplexityFilter: StateFlow<ComplexityTier?> = _selectedComplexityFilter.asStateFlow()

    private val _serviceSearchQuery = MutableStateFlow("")
    val serviceSearchQuery: StateFlow<String> = _serviceSearchQuery.asStateFlow()

    private val _selectedService = MutableStateFlow<RepairService?>(null)
    val selectedService: StateFlow<RepairService?> = _selectedService.asStateFlow()

    private val _shopFilter = MutableStateFlow(ShopFilterState())
    val shopFilter: StateFlow<ShopFilterState> = _shopFilter.asStateFlow()

    private val _quoteForm = MutableStateFlow(QuoteFormState())
    val quoteForm: StateFlow<QuoteFormState> = _quoteForm.asStateFlow()

    private val _isSeeding = MutableStateFlow(true)
    val isSeeding: StateFlow<Boolean> = _isSeeding.asStateFlow()

    private val _showRegionSheet = MutableStateFlow(false)
    val showRegionSheet: StateFlow<Boolean> = _showRegionSheet.asStateFlow()

    private val _inspectedService = MutableStateFlow<RepairService?>(null)
    val inspectedService: StateFlow<RepairService?> = _inspectedService.asStateFlow()

    private val _recommendedSkus = MutableStateFlow<List<SkuEntity>>(emptyList())
    val recommendedSkus: StateFlow<List<SkuEntity>> = _recommendedSkus.asStateFlow()

    private val _inspectedSku = MutableStateFlow<SkuEntity?>(null)
    val inspectedSku: StateFlow<SkuEntity?> = _inspectedSku.asStateFlow()

    private val _submittedOrderDialog = MutableStateFlow<ServiceOrderEntity?>(null)
    val submittedOrderDialog: StateFlow<ServiceOrderEntity?> = _submittedOrderDialog.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    val totalSkuCount: StateFlow<Int> = repository.totalSkuCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val categoryCounts: StateFlow<Map<String, Int>> = repository.categoryCounts
        .map { list -> list.associate { it.categoryCode to it.count } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val availableBrands: StateFlow<List<String>> = _shopFilter
        .map { it.categoryCode }
        .flatMapLatest { category -> repository.observeBrandsForCategory(category) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredSkus: StateFlow<List<SkuEntity>> = _shopFilter
        .flatMapLatest { filter ->
            repository.querySkus(
                categoryCode = filter.categoryCode,
                brand = filter.brand,
                query = filter.query,
                sortMode = filter.sortMode.key,
                limit = filter.limit
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val matchingSkuCount: StateFlow<Int> = _shopFilter
        .flatMapLatest { filter ->
            repository.observeMatchingSkuCount(
                categoryCode = filter.categoryCode,
                brand = filter.brand,
                query = filter.query
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val cartItems: StateFlow<List<CartItemEntity>> = repository.cartItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartQuantitiesBySku: StateFlow<Map<String, Int>> = cartItems
        .map { items -> items.associate { it.skuId to it.quantity } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val totalCartUnits: StateFlow<Int> = cartItems
        .map { items -> items.sumOf { it.quantity } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val orders: StateFlow<List<ServiceOrderEntity>> = repository.orders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quoteBreakdown: StateFlow<QuoteBreakdown> = combine(
        _selectedRegion,
        _distanceKm,
        _selectedService,
        cartItems
    ) { region, distance, service, items ->
        val serviceBreakdown = service?.let {
            region.calculateServiceTotalKes(it.baseLabourKes, distance)
        }
        val partsSubtotal = items.sumOf { it.lineTotalKes }
        val totalUnits = items.sumOf { it.quantity }
        QuoteBreakdown(
            region = region,
            serviceBreakdown = serviceBreakdown,
            partsSubtotalKes = partsSubtotal,
            totalPartUnits = totalUnits
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        QuoteBreakdown(RegionTier.TIER_A, null, 0, 0)
    )

    val filteredServices: StateFlow<List<RepairService>> = combine(
        _selectedComplexityFilter,
        _serviceSearchQuery
    ) { tier, rawQuery ->
        val query = rawQuery.trim()
        val base = if (tier == null) RepairCatalog.services else RepairCatalog.byTier(tier)
        if (query.isEmpty()) {
            base
        } else {
            base.filter { srv ->
                srv.title.contains(query, ignoreCase = true) ||
                    srv.shortSummary.contains(query, ignoreCase = true) ||
                    srv.fullDescription.contains(query, ignoreCase = true) ||
                    srv.id.contains(query, ignoreCase = true) ||
                    srv.searchHints.any { it.contains(query, ignoreCase = true) }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RepairCatalog.services)

    init {
        viewModelScope.launch {
            _isSeeding.value = true
            repository.ensureCatalogSeeded()
            _isSeeding.value = false
        }
    }

    // Region & distance actions
    fun openRegionSheet() { _showRegionSheet.value = true }
    fun dismissRegionSheet() { _showRegionSheet.value = false }

    fun selectRegion(tier: RegionTier) {
        _selectedRegion.value = tier
        _showRegionSheet.value = false
        _snackbarEvents.tryEmit("Region set to ${tier.shortName} (${tier.multiplier}×)")
    }

    fun updateDistanceKm(km: Int) {
        _distanceKm.value = km.coerceIn(0, 150)
    }

    // Services actions
    fun selectComplexityFilter(tier: ComplexityTier?) {
        _selectedComplexityFilter.value = tier
    }

    fun updateServiceSearchQuery(query: String) {
        _serviceSearchQuery.value = query
    }

    fun clearServiceFilters() {
        _selectedComplexityFilter.value = null
        _serviceSearchQuery.value = ""
    }

    fun inspectService(service: RepairService) {
        _inspectedService.value = service
        viewModelScope.launch {
            _recommendedSkus.value = repository.getRecommendedSkus(
                categoryCodes = service.recommendedCategoryCodes,
                searchHints = service.searchHints,
                limit = 8
            )
        }
    }

    fun dismissServiceSheet() {
        _inspectedService.value = null
    }

    fun selectServiceForQuote(service: RepairService) {
        _selectedService.value = service
        _inspectedService.value = null
        _quoteForm.value = _quoteForm.value.copy(activeSubTab = 0)
        _snackbarEvents.tryEmit("Added \"${service.title}\" to your quote")
    }

    fun clearSelectedService() {
        _selectedService.value = null
    }

    // Shop filter actions
    fun updateSearchQuery(query: String) {
        _shopFilter.value = _shopFilter.value.copy(query = query, limit = 120)
    }

    fun selectShopCategory(categoryCode: String?) {
        _shopFilter.value = _shopFilter.value.copy(
            categoryCode = categoryCode,
            brand = null,
            limit = 120
        )
    }

    fun selectShopBrand(brand: String?) {
        _shopFilter.value = _shopFilter.value.copy(brand = brand, limit = 120)
    }

    fun selectShopSort(sortMode: ShopSortMode) {
        _shopFilter.value = _shopFilter.value.copy(sortMode = sortMode)
    }

    fun loadMoreSkus() {
        _shopFilter.value = _shopFilter.value.copy(limit = _shopFilter.value.limit + 120)
    }

    fun clearShopFilters() {
        _shopFilter.value = ShopFilterState()
    }

    fun inspectSku(sku: SkuEntity) {
        _inspectedSku.value = sku
    }

    fun dismissSkuSheet() {
        _inspectedSku.value = null
    }

    // Cart actions
    fun addToCart(sku: SkuEntity, qty: Int = 1) {
        viewModelScope.launch {
            repository.addToCart(sku, qty)
            _snackbarEvents.tryEmit("Added ${qty}× ${sku.productName}")
        }
    }

    fun updateCartQuantity(skuId: String, newQty: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(skuId, newQty)
        }
    }

    fun removeCartItem(skuId: String) {
        viewModelScope.launch {
            repository.removeCartItem(skuId)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
            _snackbarEvents.tryEmit("Cleared all parts from your quote")
        }
    }

    // Quote form actions
    fun prefillClientNameIfBlank(name: String?) {
        val clean = name?.trim().orEmpty()
        if (clean.isNotEmpty() && _quoteForm.value.clientName.isBlank()) {
            _quoteForm.value = _quoteForm.value.copy(clientName = clean, nameError = null)
        }
    }

    fun updateClientName(value: String) {
        _quoteForm.value = _quoteForm.value.copy(clientName = value, nameError = null)
    }

    fun updateClientPhone(value: String) {
        _quoteForm.value = _quoteForm.value.copy(clientPhone = value, phoneError = null)
    }

    fun updateSiteLocation(value: String) {
        _quoteForm.value = _quoteForm.value.copy(siteLocation = value, locationError = null)
    }

    fun updateFaultNotes(value: String) { _quoteForm.value = _quoteForm.value.copy(faultNotes = value) }
    fun updateFaultPhotoUri(uri: String?) { _quoteForm.value = _quoteForm.value.copy(faultPhotoUri = uri) }
    fun selectQuoteSubTab(index: Int) { _quoteForm.value = _quoteForm.value.copy(activeSubTab = index) }

    fun buildCloudRequestDraft(
        userUid: String,
        userEmail: String
    ): com.example.data.CloudServiceRequest? {
        val form = _quoteForm.value
        val breakdown = quoteBreakdown.value
        val service = _selectedService.value
        val items = cartItems.value

        if (service == null && items.isEmpty()) {
            _snackbarEvents.tryEmit("Select a repair service or add shop parts first")
            return null
        }
        val cleanName = form.clientName.trim()
        val cleanPhone = form.clientPhone.trim()
        val cleanLocation = form.siteLocation.trim()
        val nameErr = if (cleanName.isEmpty()) "Enter your full name" else null
        val phoneErr = if (cleanPhone.length < 6) "Enter a valid phone number (6+ digits)" else null
        val locErr = if (cleanLocation.length < 2) "Enter estate, building, or town" else null

        if (nameErr != null || phoneErr != null || locErr != null) {
            _quoteForm.value = form.copy(
                nameError = nameErr,
                phoneError = phoneErr,
                locationError = locErr
            )
            _snackbarEvents.tryEmit(nameErr ?: phoneErr ?: locErr ?: "Please check your details")
            return null
        }

        val refNumber = "DAN-ORD-${Random.nextInt(1000, 9999)}"
        val summary = (
            items.take(4).joinToString(", ") { "${it.quantity}× ${it.productName}" } +
                if (items.size > 4) " +${items.size - 4} more" else ""
            ).ifBlank { "Service booking only" }

        return com.example.data.CloudServiceRequest(
            userId = userUid,
            clientEmail = userEmail,
            orderRef = refNumber,
            clientName = cleanName.take(120),
            clientPhone = cleanPhone.take(30),
            siteLocation = cleanLocation.take(240),
            regionTierId = breakdown.region.id,
            regionLabel = breakdown.region.shortName,
            distanceKm = (if (breakdown.region == RegionTier.TIER_C) _distanceKm.value else 0).toLong(),
            serviceId = service?.id,
            serviceTitle = service?.title,
            callOutFeeKes = (breakdown.serviceBreakdown?.callOutFeeKes ?: 0).toLong(),
            mileageFeeKes = (breakdown.serviceBreakdown?.mileageFeeKes ?: 0).toLong(),
            labourFeeKes = (breakdown.serviceBreakdown?.adjustedLabourKes ?: 0).toLong(),
            partsSubtotalKes = breakdown.partsSubtotalKes.toLong(),
            grandTotalKes = breakdown.grandTotalKes.toLong(),
            itemCount = breakdown.totalPartUnits.toLong(),
            itemsSummary = summary.take(1200),
            faultNotes = form.faultNotes.trim().take(1500),
            status = if (service?.tier?.requiresSurveyNote == true) {
                com.example.data.RequestStatus.PENDING_SURVEY
            } else {
                com.example.data.RequestStatus.SCHEDULED
            }
        )
    }

    fun onOnlineRequestSubmitted(saved: com.example.data.CloudServiceRequest) {
        viewModelScope.launch {
            repository.submitOrder(
                ServiceOrderEntity(
                    orderRef = saved.orderRef,
                    createdAtMillis = System.currentTimeMillis(),
                    clientName = saved.clientName,
                    clientPhone = saved.clientPhone,
                    siteLocation = saved.siteLocation,
                    regionTierId = saved.regionTierId,
                    regionLabel = saved.regionLabel,
                    distanceKm = saved.distanceKm.toInt(),
                    serviceId = saved.serviceId,
                    serviceTitle = saved.serviceTitle,
                    callOutFeeKes = saved.callOutFeeKes.toInt(),
                    mileageFeeKes = saved.mileageFeeKes.toInt(),
                    labourFeeKes = saved.labourFeeKes.toInt(),
                    partsSubtotalKes = saved.partsSubtotalKes.toInt(),
                    grandTotalKes = saved.grandTotalKes.toInt(),
                    itemCount = saved.itemCount.toInt(),
                    itemsSummary = saved.itemsSummary,
                    faultNotes = saved.faultNotes,
                    faultPhotoUri = _quoteForm.value.faultPhotoUri,
                    status = saved.status
                )
            )
            _selectedService.value = null
            _quoteForm.value = QuoteFormState(activeSubTab = 1)
        }
    }

    fun submitServiceRequest(): Boolean {
        val form = _quoteForm.value
        val breakdown = quoteBreakdown.value
        val service = _selectedService.value
        val items = cartItems.value

        if (service == null && items.isEmpty()) {
            _snackbarEvents.tryEmit("Select a repair service or add shop parts first")
            return false
        }
        if (form.clientName.isBlank()) {
            _snackbarEvents.tryEmit("Please enter your name")
            return false
        }
        if (form.clientPhone.isBlank()) {
            _snackbarEvents.tryEmit("Please enter a phone number")
            return false
        }
        if (form.siteLocation.isBlank()) {
            _snackbarEvents.tryEmit("Please enter your estate, street, or town")
            return false
        }

        val refNumber = "DAN-ORD-${Random.nextInt(1000, 9999)}"
        val summary = items.take(4).joinToString(", ") { "${it.quantity}× ${it.productName}" } +
            if (items.size > 4) " +${items.size - 4} more" else ""

        val order = ServiceOrderEntity(
            orderRef = refNumber,
            createdAtMillis = System.currentTimeMillis(),
            clientName = form.clientName.trim(),
            clientPhone = form.clientPhone.trim(),
            siteLocation = form.siteLocation.trim(),
            regionTierId = breakdown.region.id,
            regionLabel = breakdown.region.shortName,
            distanceKm = if (breakdown.region == RegionTier.TIER_C) _distanceKm.value else 0,
            serviceId = service?.id,
            serviceTitle = service?.title,
            callOutFeeKes = breakdown.serviceBreakdown?.callOutFeeKes ?: 0,
            mileageFeeKes = breakdown.serviceBreakdown?.mileageFeeKes ?: 0,
            labourFeeKes = breakdown.serviceBreakdown?.adjustedLabourKes ?: 0,
            partsSubtotalKes = breakdown.partsSubtotalKes,
            grandTotalKes = breakdown.grandTotalKes,
            itemCount = breakdown.totalPartUnits,
            itemsSummary = summary.ifBlank { "Service booking only" },
            faultNotes = form.faultNotes.trim(),
            faultPhotoUri = form.faultPhotoUri,
            status = if (service?.tier?.requiresSurveyNote == true) "Pending Survey" else "Scheduled"
        )

        viewModelScope.launch {
            repository.submitOrder(order)
            _selectedService.value = null
            _quoteForm.value = QuoteFormState(activeSubTab = 1)
            _submittedOrderDialog.value = order
        }
        return true
    }

    fun dismissOrderDialog() {
        _submittedOrderDialog.value = null
    }

    fun deleteOrder(orderRef: String) {
        viewModelScope.launch {
            repository.deleteOrder(orderRef)
            _snackbarEvents.tryEmit("Removed request $orderRef")
        }
    }
}
