package com.example.model

import kotlin.math.roundToInt

enum class RegionTier(
    val id: String,
    val shortName: String,
    val title: String,
    val hubsExample: String,
    val multiplier: Double,
    val callOutFeeKes: Int,
    val callOutRangeLabel: String,
    val mileageFreeKm: Int = 0,
    val mileageRatePerKmKes: Int = 0,
    val note: String
) {
    TIER_A(
        id = "TIER_A",
        shortName = "Tier A · Metro",
        title = "Metro & High-Cost Hubs",
        hubsExample = "Nairobi CBD, Westlands, Karen, Mombasa Island",
        multiplier = 1.25,
        callOutFeeKes = 2000,
        callOutRangeLabel = "KES 1,500 – 2,500",
        note = "Priority same-day dispatch across metro zones"
    ),
    TIER_B(
        id = "TIER_B",
        shortName = "Tier B · Towns",
        title = "Major Towns & Peri-Urban",
        hubsExample = "Nakuru, Kisumu, Eldoret, Thika, Kiambu, Ruiru",
        multiplier = 1.0,
        callOutFeeKes = 1200,
        callOutRangeLabel = "KES 1,000 – 1,500",
        note = "Standard national baseline labour rate"
    ),
    TIER_C(
        id = "TIER_C",
        shortName = "Tier C · Upcountry",
        title = "Rural & Upcountry Areas",
        hubsExample = "Outside major towns & county hubs",
        multiplier = 0.85,
        callOutFeeKes = 900,
        callOutRangeLabel = "KES 700 – 1,200",
        mileageFreeKm = 10,
        mileageRatePerKmKes = 50,
        note = "Includes KES 50/km beyond 10 km from town center"
    );

    fun calculateLabourKes(baseLabourKes: Int): Int {
        return ((baseLabourKes * multiplier) / 50.0).roundToInt() * 50
    }

    fun calculateMileageFeeKes(distanceKm: Int): Int {
        if (mileageRatePerKmKes <= 0 || distanceKm <= mileageFreeKm) return 0
        return (distanceKm - mileageFreeKm) * mileageRatePerKmKes
    }

    fun calculateServiceTotalKes(baseLabourKes: Int, distanceKm: Int): ServiceCostBreakdown {
        val adjustedLabour = calculateLabourKes(baseLabourKes)
        val mileage = calculateMileageFeeKes(distanceKm)
        return ServiceCostBreakdown(
            region = this,
            baseLabourKes = baseLabourKes,
            adjustedLabourKes = adjustedLabour,
            callOutFeeKes = callOutFeeKes,
            distanceKm = if (this == TIER_C) distanceKm else 0,
            mileageFeeKes = mileage
        )
    }

    companion object {
        fun fromId(id: String?): RegionTier = entries.firstOrNull { it.id == id } ?: TIER_A
    }
}

data class ServiceCostBreakdown(
    val region: RegionTier,
    val baseLabourKes: Int,
    val adjustedLabourKes: Int,
    val callOutFeeKes: Int,
    val distanceKm: Int,
    val mileageFeeKes: Int
) {
    val totalServiceKes: Int get() = callOutFeeKes + adjustedLabourKes + mileageFeeKes
}

data class QuoteBreakdown(
    val region: RegionTier,
    val serviceBreakdown: ServiceCostBreakdown?,
    val partsSubtotalKes: Int,
    val totalPartUnits: Int
) {
    val grandTotalKes: Int
        get() = (serviceBreakdown?.totalServiceKes ?: 0) + partsSubtotalKes
}
