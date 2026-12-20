package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "skus",
    indices = [
        Index(value = ["categoryCode"]),
        Index(value = ["brand"]),
        Index(value = ["priceKes"])
    ]
)
data class SkuEntity(
    @PrimaryKey val skuId: String,
    val categoryCode: String,
    val categoryName: String,
    val brand: String,
    val productName: String,
    val specRating: String,
    val itemType: String,
    val packSize: String,
    val priceKes: Int,
    val stockStatus: String,
    val warrantyLabel: String
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val skuId: String,
    val productName: String,
    val categoryCode: String,
    val brand: String,
    val specRating: String,
    val packSize: String,
    val unitPriceKes: Int,
    val quantity: Int
) {
    val lineTotalKes: Int get() = unitPriceKes * quantity
}

@Entity(tableName = "service_orders")
data class ServiceOrderEntity(
    @PrimaryKey val orderRef: String,
    val createdAtMillis: Long,
    val clientName: String,
    val clientPhone: String,
    val siteLocation: String,
    val regionTierId: String,
    val regionLabel: String,
    val distanceKm: Int,
    val serviceId: String?,
    val serviceTitle: String?,
    val callOutFeeKes: Int,
    val mileageFeeKes: Int,
    val labourFeeKes: Int,
    val partsSubtotalKes: Int,
    val grandTotalKes: Int,
    val itemCount: Int,
    val itemsSummary: String,
    val faultNotes: String,
    val faultPhotoUri: String?,
    val status: String
)
