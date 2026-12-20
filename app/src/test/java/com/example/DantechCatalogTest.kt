package com.example

import com.example.model.ComplexityTier
import com.example.model.RegionTier
import com.example.model.RepairCatalog
import com.example.model.ShopCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DantechCatalogTest {

    @Test
    fun shopCatalogMatchesUploadedPriceList() {
        val skus = ShopCatalog.generateAllSkus()
        assertEquals(81, skus.size)
        assertEquals(skus.size, skus.map { it.skuId }.toSet().size)
        assertEquals(8, skus.map { it.categoryCode }.toSet().size)
        assertTrue(skus.all { it.priceKes > 0 })
        val byName = skus.associateBy { it.productName }
        assertEquals(180, byName["Intermittent Switch"]?.priceKes)
        assertEquals(250, byName["Single Socket Powermax"]?.priceKes)
        assertEquals(400, byName["Double Socket Powermax"]?.priceKes)
        assertEquals(100000, byName["Ingco Electrical Tools"]?.priceKes)
    }

    @Test
    fun repairCatalogCoversAllFourTiers() {
        assertEquals(20, RepairCatalog.services.size)
        ComplexityTier.entries.forEach { tier ->
            assertEquals(5, RepairCatalog.byTier(tier).size)
        }
    }

    @Test
    fun regionalPricingFormulaMatchesTiers() {
        val tierA = RegionTier.TIER_A.calculateServiceTotalKes(baseLabourKes = 1000, distanceKm = 25)
        assertEquals(1250, tierA.adjustedLabourKes)
        assertEquals(2000, tierA.callOutFeeKes)
        assertEquals(0, tierA.mileageFeeKes)
        assertEquals(3250, tierA.totalServiceKes)

        val tierB = RegionTier.TIER_B.calculateServiceTotalKes(baseLabourKes = 2000, distanceKm = 20)
        assertEquals(2000, tierB.adjustedLabourKes)
        assertEquals(1200, tierB.callOutFeeKes)
        assertEquals(0, tierB.mileageFeeKes)

        val tierCWithin = RegionTier.TIER_C.calculateServiceTotalKes(baseLabourKes = 1000, distanceKm = 10)
        assertEquals(850, tierCWithin.adjustedLabourKes)
        assertEquals(0, tierCWithin.mileageFeeKes)

        val tierCBeyond = RegionTier.TIER_C.calculateServiceTotalKes(baseLabourKes = 1000, distanceKm = 22)
        assertEquals(600, tierCBeyond.mileageFeeKes)
        assertEquals(850 + 900 + 600, tierCBeyond.totalServiceKes)
    }
}
