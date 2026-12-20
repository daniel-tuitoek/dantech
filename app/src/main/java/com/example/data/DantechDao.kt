package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DantechDao {

    // SKU Catalog
    @Query("SELECT COUNT(*) FROM skus")
    suspend fun getSkuCountOnce(): Int

    @Query("SELECT COUNT(*) FROM skus")
    fun observeSkuCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSkus(skus: List<SkuEntity>)

    @Query("SELECT EXISTS(SELECT 1 FROM skus WHERE skuId = :skuId)")
    suspend fun hasSku(skuId: String): Boolean

    @Query("DELETE FROM skus")
    suspend fun clearAllSkus()

    @Query("SELECT categoryCode, COUNT(*) as count FROM skus GROUP BY categoryCode")
    fun observeCategoryCounts(): Flow<List<CategoryCount>>

    @Query(
        """
        SELECT DISTINCT brand FROM skus 
        WHERE (:categoryCode IS NULL OR categoryCode = :categoryCode) 
        ORDER BY brand ASC
        """
    )
    fun observeBrandsForCategory(categoryCode: String?): Flow<List<String>>

    @Query(
        """
        SELECT * FROM skus
        WHERE (:categoryCode IS NULL OR categoryCode = :categoryCode)
          AND (:brand IS NULL OR brand = :brand)
          AND (
              :query = ''
              OR productName LIKE '%' || :query || '%'
              OR skuId LIKE '%' || :query || '%'
              OR brand LIKE '%' || :query || '%'
              OR specRating LIKE '%' || :query || '%'
              OR itemType LIKE '%' || :query || '%'
          )
        ORDER BY
          CASE WHEN :sortMode = 'SKU' THEN skuId END ASC,
          CASE WHEN :sortMode = 'PRICE_ASC' THEN priceKes END ASC,
          CASE WHEN :sortMode = 'PRICE_DESC' THEN priceKes END DESC,
          CASE WHEN :sortMode = 'BRAND' THEN brand END ASC,
          skuId ASC
        LIMIT :limit
        """
    )
    fun querySkus(
        categoryCode: String?,
        brand: String?,
        query: String,
        sortMode: String,
        limit: Int = 200
    ): Flow<List<SkuEntity>>

    @Query(
        """
        SELECT COUNT(*) FROM skus
        WHERE (:categoryCode IS NULL OR categoryCode = :categoryCode)
          AND (:brand IS NULL OR brand = :brand)
          AND (
              :query = ''
              OR productName LIKE '%' || :query || '%'
              OR skuId LIKE '%' || :query || '%'
              OR brand LIKE '%' || :query || '%'
              OR specRating LIKE '%' || :query || '%'
              OR itemType LIKE '%' || :query || '%'
          )
        """
    )
    fun observeMatchingSkuCount(
        categoryCode: String?,
        brand: String?,
        query: String
    ): Flow<Int>

    @Query(
        """
        SELECT * FROM skus
        WHERE categoryCode IN (:categoryCodes)
        ORDER BY
          CASE
            WHEN itemType LIKE '%' || :hint || '%' THEN 0
            WHEN specRating LIKE '%' || :hint || '%' THEN 1
            ELSE 2
          END ASC,
          priceKes ASC
        LIMIT :limit
        """
    )
    suspend fun getRecommendedSkus(
        categoryCodes: List<String>,
        hint: String,
        limit: Int = 8
    ): List<SkuEntity>

    // Cart
    @Query("SELECT * FROM cart_items ORDER BY productName ASC")
    fun observeCartItems(): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE skuId = :skuId LIMIT 1")
    suspend fun getCartItem(skuId: String): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCartItem(item: CartItemEntity)

    @Update
    suspend fun updateCartItem(item: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE skuId = :skuId")
    suspend fun deleteCartItem(skuId: String)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()

    // Submitted Service Orders
    @Query("SELECT * FROM service_orders ORDER BY createdAtMillis DESC")
    fun observeOrders(): Flow<List<ServiceOrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: ServiceOrderEntity)

    @Query("DELETE FROM service_orders WHERE orderRef = :orderRef")
    suspend fun deleteOrder(orderRef: String)
}

data class CategoryCount(
    val categoryCode: String,
    val count: Int
)
