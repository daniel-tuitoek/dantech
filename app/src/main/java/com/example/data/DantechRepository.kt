package com.example.data

import com.example.model.ShopCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class DantechRepository(private val dao: DantechDao) {

    val totalSkuCount: Flow<Int> = dao.observeSkuCount()
    val categoryCounts: Flow<List<CategoryCount>> = dao.observeCategoryCounts()
    val cartItems: Flow<List<CartItemEntity>> = dao.observeCartItems()
    val orders: Flow<List<ServiceOrderEntity>> = dao.observeOrders()

    suspend fun ensureCatalogSeeded() = withContext(Dispatchers.IO) {
        val allSkus = ShopCatalog.generateAllSkus()
        val count = dao.getSkuCountOnce()
        val matchesOfficialList = count == allSkus.size &&
            allSkus.firstOrNull()?.let { dao.hasSku(it.skuId) } == true
        if (!matchesOfficialList) {
            dao.clearAllSkus()
            dao.insertSkus(allSkus)
        }
    }

    fun observeBrandsForCategory(categoryCode: String?): Flow<List<String>> =
        dao.observeBrandsForCategory(categoryCode)

    fun querySkus(
        categoryCode: String?,
        brand: String?,
        query: String,
        sortMode: String,
        limit: Int = 200
    ): Flow<List<SkuEntity>> = dao.querySkus(categoryCode, brand, query.trim(), sortMode, limit)

    fun observeMatchingSkuCount(
        categoryCode: String?,
        brand: String?,
        query: String
    ): Flow<Int> = dao.observeMatchingSkuCount(categoryCode, brand, query.trim())

    suspend fun getRecommendedSkus(
        categoryCodes: List<String>,
        searchHints: List<String>,
        limit: Int = 8
    ): List<SkuEntity> = withContext(Dispatchers.IO) {
        val primaryHint = searchHints.firstOrNull().orEmpty()
        dao.getRecommendedSkus(categoryCodes, primaryHint, limit)
    }

    suspend fun addToCart(sku: SkuEntity, quantityToAdd: Int = 1) = withContext(Dispatchers.IO) {
        val existing = dao.getCartItem(sku.skuId)
        if (existing != null) {
            dao.updateCartItem(existing.copy(quantity = existing.quantity + quantityToAdd))
        } else {
            dao.upsertCartItem(
                CartItemEntity(
                    skuId = sku.skuId,
                    productName = sku.productName,
                    categoryCode = sku.categoryCode,
                    brand = sku.brand,
                    specRating = sku.specRating,
                    packSize = sku.packSize,
                    unitPriceKes = sku.priceKes,
                    quantity = quantityToAdd
                )
            )
        }
    }

    suspend fun updateCartQuantity(skuId: String, newQty: Int) = withContext(Dispatchers.IO) {
        if (newQty <= 0) {
            dao.deleteCartItem(skuId)
        } else {
            val existing = dao.getCartItem(skuId) ?: return@withContext
            dao.updateCartItem(existing.copy(quantity = newQty))
        }
    }

    suspend fun removeCartItem(skuId: String) = withContext(Dispatchers.IO) {
        dao.deleteCartItem(skuId)
    }

    suspend fun clearCart() = withContext(Dispatchers.IO) {
        dao.clearCart()
    }

    suspend fun submitOrder(order: ServiceOrderEntity) = withContext(Dispatchers.IO) {
        dao.insertOrder(order)
        dao.clearCart()
    }

    suspend fun deleteOrder(orderRef: String) = withContext(Dispatchers.IO) {
        dao.deleteOrder(orderRef)
    }
}
