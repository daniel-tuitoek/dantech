package com.example.model

import com.example.data.SkuEntity
import java.text.NumberFormat
import java.util.Locale

data class ShopCategory(
    val code: String,
    val name: String,
    val shortName: String,
    val description: String,
    val skuPrefix: String
)

object ShopCatalog {
    val categories: List<ShopCategory> = listOf(
        ShopCategory("SWT", "Switches & Sockets", "Switches", "1G–3G switches, sockets, cooker units & plugs", "DAN-SWT"),
        ShopCategory("LGT", "Lighting & Fixtures", "Lighting", "LED bulbs, tubes, fixtures, starters & floodlights", "DAN-LGT"),
        ShopCategory("BRK", "Breakers & Protection", "Breakers", "Consumer units, MCBs, MCCBs, RCCBs & cut outs", "DAN-BRK"),
        ShopCategory("CBL", "Cables & Wires", "Cables", "Twin & Earth, single core R/Y/B, flex & iron cable", "DAN-CBL"),
        ShopCategory("CND", "Trunking & Hardware", "Hardware", "Trunking, clips, tape, lugs, glands & earthing", "DAN-CND"),
        ShopCategory("IND", "Industrial & Motors", "Industrial", "AC contactors & industrial sockets", "DAN-IND"),
        ShopCategory("SPL", "Showers & Spares", "Showers", "Instant shower heads & accessories", "DAN-SPL"),
        ShopCategory("TLS", "PPE Gear & Tools", "Tools", "Safety boots, uniforms, drills & tool sets", "DAN-TLS")
    )

    private data class PriceItem(
        val skuId: String,
        val code: String,
        val categoryName: String,
        val brand: String,
        val productName: String,
        val specRating: String,
        val itemType: String,
        val unitLabel: String,
        val unitPriceKes: Int,
        val warrantyLabel: String = "12 Months"
    )

    // Official Dantech Electrical unit prices uploaded from dantech_electrical_2658015e.pdf (prices only)
    private val priceList: List<PriceItem> = listOf(
        // SWITCHES (Page 1)
        PriceItem("DAN-SWT-001", "SWT", "Switches & Sockets", "Powermax", "One Gang One Way Switch", "1G 1W", "Switch", "1pc", 100),
        PriceItem("DAN-SWT-002", "SWT", "Switches & Sockets", "Powermax", "One Gang Two Way Switch", "1G 2W", "Switch", "1pc", 110),
        PriceItem("DAN-SWT-003", "SWT", "Switches & Sockets", "Powermax", "Two Gang Two Way Switch", "2G 2W", "Switch", "1pc", 140),
        PriceItem("DAN-SWT-004", "SWT", "Switches & Sockets", "Powermax", "Three Gang Three Way Switch", "3G 3W", "Switch", "1pc", 200),
        PriceItem("DAN-SWT-005", "SWT", "Switches & Sockets", "Powermax", "Double Pole Switch 45A", "45A DP", "Switch", "1pc", 750),
        PriceItem("DAN-SWT-081", "SWT", "Switches & Sockets", "Standard", "Intermittent Switch", "Standard", "Switch", "1pc", 180),
        PriceItem("DAN-SWT-006", "SWT", "Switches & Sockets", "Standard", "Timer Switch", "Timer", "Switch", "1pc", 3500),

        // BULB / TUBES / FIXTURE (Page 1)
        PriceItem("DAN-LGT-007", "LGT", "Lighting & Fixtures", "Yaki", "LED Bulb", "Standard", "LED Bulb", "1pc", 200),
        PriceItem("DAN-LGT-008", "LGT", "Lighting & Fixtures", "Yaki", "LED Screw Bulb", "Screw", "LED Bulb", "1pc", 200),
        PriceItem("DAN-LGT-009", "LGT", "Lighting & Fixtures", "Yaki", "2ft LED Fluorescent Tube", "2ft LED", "Fluorescent Tube", "1pc", 250),
        PriceItem("DAN-LGT-010", "LGT", "Lighting & Fixtures", "Philips", "2ft Fluorescent Tube", "2ft", "Fluorescent Tube", "1pc", 150),
        PriceItem("DAN-LGT-011", "LGT", "Lighting & Fixtures", "Yaki", "4ft LED Fluorescent Tube", "4ft LED", "Fluorescent Tube", "1pc", 265),
        PriceItem("DAN-LGT-012", "LGT", "Lighting & Fixtures", "Powermax", "2ft Fluorescent Fixture", "2ft", "Light Fixture", "1pc", 950),
        PriceItem("DAN-LGT-013", "LGT", "Lighting & Fixtures", "Powermax", "4ft Fluorescent Fixture", "4ft", "Light Fixture", "1pc", 1050),
        PriceItem("DAN-LGT-014", "LGT", "Lighting & Fixtures", "Philips", "Starter 4-22W", "4-22W", "Starter", "1pc", 60, "6 Months"),
        PriceItem("DAN-LGT-015", "LGT", "Lighting & Fixtures", "Standard", "Straight Bulb Holder", "Straight", "Bulb Holder", "1pc", 100, "6 Months"),
        PriceItem("DAN-LGT-016", "LGT", "Lighting & Fixtures", "Standard", "Pendant Bulb Holder", "Pendant", "Bulb Holder", "1pc", 180, "6 Months"),

        // SOCKETS (Page 1)
        PriceItem("DAN-SWT-017", "SWT", "Switches & Sockets", "Powermax", "Single Socket Powermax", "13A Single", "Socket", "1pc", 250),
        PriceItem("DAN-SWT-018", "SWT", "Switches & Sockets", "Powermax", "Double Socket Powermax", "13A Double", "Socket", "1pc", 400),
        PriceItem("DAN-SWT-019", "SWT", "Switches & Sockets", "Powermax", "Cooker Unit Socket 45A", "45A", "Cooker Socket", "1pc", 650),
        PriceItem("DAN-SWT-020", "SWT", "Switches & Sockets", "Standard", "Single Metal Clad Socket", "Metal Clad", "Socket", "1pc", 550),
        PriceItem("DAN-SWT-021", "SWT", "Switches & Sockets", "Standard", "Double Metal Socket", "Metal Clad", "Socket", "1pc", 850),
        PriceItem("DAN-IND-022", "IND", "Industrial & Motors", "Powermax", "Industrial Socket Powermax", "Industrial", "Industrial Socket", "1pc", 1500),

        // CENTRAL CONTROL UNIT - CCU (Page 1)
        PriceItem("DAN-BRK-023", "BRK", "Breakers & Protection", "Powermax", "Consumer Unit (CCU) 8 Way", "8 Way", "Consumer Unit", "1pc", 4000),
        PriceItem("DAN-BRK-024", "BRK", "Breakers & Protection", "Powermax", "Consumer Unit 4 Way", "4 Way", "Consumer Unit", "1pc", 2500),

        // MCB & CONTACTOR (Page 2)
        PriceItem("DAN-BRK-025", "BRK", "Breakers & Protection", "Standard", "MCB Double Pole Breaker 100A", "100A DP", "MCB Breaker", "1pc", 600),
        PriceItem("DAN-BRK-026", "BRK", "Breakers & Protection", "Powermax", "MCB Double Breaker 63A", "63A DP", "MCB Breaker", "1pc", 550),
        PriceItem("DAN-BRK-027", "BRK", "Breakers & Protection", "Powermax", "MCB Single Breaker 63A", "63A SP", "MCB Breaker", "1pc", 400),
        PriceItem("DAN-BRK-028", "BRK", "Breakers & Protection", "Powermax", "MCB Single Breaker 45A", "45A SP", "MCB Breaker", "1pc", 350),
        PriceItem("DAN-BRK-029", "BRK", "Breakers & Protection", "Powermax", "MCB Single Breaker 32A", "32A SP", "MCB Breaker", "1pc", 350),
        PriceItem("DAN-BRK-030", "BRK", "Breakers & Protection", "Powermax", "MCB Breaker 10A", "10A", "MCB Breaker", "1pc", 350),
        PriceItem("DAN-BRK-031", "BRK", "Breakers & Protection", "Powermax", "MCB Breaker 6A", "6A", "MCB Breaker", "1pc", 350),
        PriceItem("DAN-BRK-032", "BRK", "Breakers & Protection", "Chint", "MCCB 250A Four Pole", "250A 4P", "MCCB Breaker", "1pc", 12500),
        PriceItem("DAN-BRK-033", "BRK", "Breakers & Protection", "Chint", "MCCB 150A Four Pole", "150A 4P", "MCCB Breaker", "1pc", 7500),
        PriceItem("DAN-IND-034", "IND", "Industrial & Motors", "Chint", "3P AC Contactor 50A", "50A 3P", "AC Contactor", "1pc", 3500),

        // CUT OUT (Page 2)
        PriceItem("DAN-BRK-035", "BRK", "Breakers & Protection", "Windsor", "Double Pole Cut Out", "DP", "Cut Out", "1pc", 1250),
        PriceItem("DAN-BRK-036", "BRK", "Breakers & Protection", "Windsor", "Single Cut Out", "SP", "Cut Out", "1pc", 650),

        // PROTECTIVE DEVICE (Page 2)
        PriceItem("DAN-SWT-037", "SWT", "Switches & Sockets", "Yaki", "Top Plug Yaki", "13A", "Plug", "1pc", 200, "6 Months"),
        PriceItem("DAN-BRK-038", "BRK", "Breakers & Protection", "AVS", "Surge Protector AVS", "AVS", "Protective Device", "1pc", 4500),
        PriceItem("DAN-BRK-039", "BRK", "Breakers & Protection", "Schneider", "RCCB 300mA", "300mA", "RCCB", "1pc", 5500),
        PriceItem("DAN-BRK-040", "BRK", "Breakers & Protection", "Schneider", "RCCB 100mA", "100mA", "RCCB", "1pc", 3500),
        PriceItem("DAN-BRK-041", "BRK", "Breakers & Protection", "Schneider", "RCCB 30mA", "30mA", "RCCB", "1pc", 3000),
        PriceItem("DAN-BRK-042", "BRK", "Breakers & Protection", "Standard", "Complete Lightning Arrestor", "Complete", "Lightning Arrestor", "1pc", 4500),
        PriceItem("DAN-BRK-043", "BRK", "Breakers & Protection", "Powermax", "Voltage Stabilizer", "Stabilizer", "Protective Device", "1pc", 5500),

        // CABLES (Pages 2–3)
        PriceItem("DAN-CBL-044", "CBL", "Cables & Wires", "HTG", "1.5mm² Twin With Earth", "1.5mm²", "Twin & Earth", "Roll", 9500, "Standard"),
        PriceItem("DAN-CBL-045", "CBL", "Cables & Wires", "HTG", "2.5mm² Twin With Earth", "2.5mm²", "Twin & Earth", "Roll", 16000, "Standard"),
        PriceItem("DAN-CND-046", "CND", "Trunking & Hardware", "Standard", "Cable Clip 14mm", "14mm", "Cable Clip", "Pkt", 150, "Standard"),
        PriceItem("DAN-CBL-047", "CBL", "Cables & Wires", "Standard", "2.5mm² Flex Cable", "2.5mm²", "Flex Cable", "Roll", 18500, "Standard"),
        PriceItem("DAN-CBL-048", "CBL", "Cables & Wires", "EA Cables", "2.5mm² R/Y/B Single Core", "2.5mm²", "Single Core", "Roll", 5800, "Standard"),
        PriceItem("DAN-CBL-049", "CBL", "Cables & Wires", "Standard", "4.0mm² Flex Cable", "4.0mm²", "Flex Cable", "Roll", 25000, "Standard"),
        PriceItem("DAN-CBL-050", "CBL", "Cables & Wires", "EA Cables", "4.0mm² R/Y/B Single Core", "4.0mm²", "Single Core", "Roll", 9000, "Standard"),
        PriceItem("DAN-CBL-051", "CBL", "Cables & Wires", "EA Cables", "6.0mm² R/Y/B Single Core", "6.0mm²", "Single Core", "Roll", 12000, "Standard"),
        PriceItem("DAN-CBL-052", "CBL", "Cables & Wires", "EA Cables", "10mm² R/Y/B Single Core", "10mm²", "Single Core", "Roll", 20500, "Standard"),
        PriceItem("DAN-CBL-053", "CBL", "Cables & Wires", "Standard", "2.5mm² Iron Cable", "2.5mm²", "Iron Cable", "Roll", 3500, "Standard"),
        PriceItem("DAN-CND-054", "CND", "Trunking & Hardware", "3M", "Insulating Tape 3M", "Standard", "Insulating Tape", "1pc", 80, "Standard"),
        PriceItem("DAN-CND-055", "CND", "Trunking & Hardware", "Standard", "Connector Strip 10mm", "10mm", "Connector Strip", "1pc", 100, "Standard"),
        PriceItem("DAN-CND-056", "CND", "Trunking & Hardware", "Standard", "Connector Strip 8mm", "8mm", "Connector Strip", "1pc", 80, "Standard"),

        // FLOODLIGHTS & SHOWER (Page 3)
        PriceItem("DAN-LGT-057", "LGT", "Lighting & Fixtures", "Vellmax/Windsor", "Floodlight 300W", "300W", "Floodlight", "1pc", 8000),
        PriceItem("DAN-LGT-058", "LGT", "Lighting & Fixtures", "Vellmax", "Floodlight 100W", "100W", "Floodlight", "1pc", 3500),
        PriceItem("DAN-LGT-059", "LGT", "Lighting & Fixtures", "Vellmax", "Floodlight 50W", "50W", "Floodlight", "1pc", 2500),
        PriceItem("DAN-LGT-060", "LGT", "Lighting & Fixtures", "Vellmax", "Floodlight 30W", "30W", "Floodlight", "1pc", 1500),
        PriceItem("DAN-SPL-061", "SPL", "Showers & Spares", "Enerduc", "Instant Shower Head", "Instant", "Shower Head", "1pc", 3000, "6 Months"),

        // TRUNKING (Page 3)
        PriceItem("DAN-CND-062", "CND", "Trunking & Hardware", "Standard", "PVC Trunking", "PVC", "Trunking", "1pc", 150, "Standard"),
        PriceItem("DAN-CND-063", "CND", "Trunking & Hardware", "Standard", "PVC Connectors", "PVC", "Connector", "1pc", 500, "Standard"),
        PriceItem("DAN-CND-064", "CND", "Trunking & Hardware", "Standard", "Metal Trunking", "Metal", "Trunking", "1pc", 3500, "Standard"),
        PriceItem("DAN-CND-065", "CND", "Trunking & Hardware", "Standard", "Meter Box", "Standard", "Meter Box", "1pc", 2500, "Standard"),

        // SCREW & HARDWARE (Page 3)
        PriceItem("DAN-CND-066", "CND", "Trunking & Hardware", "Standard", "Gypsum 1 Inch", "1 Inch", "Screw", "Carton", 250, "Standard"),
        PriceItem("DAN-CND-067", "CND", "Trunking & Hardware", "Standard", "Gypsum 2 Inch", "2 Inch", "Screw", "Carton", 300, "Standard"),
        PriceItem("DAN-CND-068", "CND", "Trunking & Hardware", "Standard", "2BA Screw", "2BA", "Screw", "Pkt", 250, "Standard"),
        PriceItem("DAN-CND-069", "CND", "Trunking & Hardware", "Standard", "Terminal Cable Lug", "Terminal", "Cable Lug", "Pkt", 150, "Standard"),
        PriceItem("DAN-CND-070", "CND", "Trunking & Hardware", "Standard", "Copper Cable Lug", "Copper", "Cable Lug", "Pkt", 200, "Standard"),
        PriceItem("DAN-CND-071", "CND", "Trunking & Hardware", "Standard", "Cable Gland", "Standard", "Cable Gland", "Pkt", 550, "Standard"),
        PriceItem("DAN-CND-072", "CND", "Trunking & Hardware", "Standard", "Saddle", "Standard", "Saddle", "1pc", 10, "Standard"),
        PriceItem("DAN-CND-073", "CND", "Trunking & Hardware", "Standard", "Steel Nail", "Standard", "Nail", "Pkt", 300, "Standard"),
        PriceItem("DAN-CND-074", "CND", "Trunking & Hardware", "Standard", "Earth Electrode 4ft", "4ft", "Earthing", "1pc", 750, "Standard"),
        PriceItem("DAN-LGT-075", "LGT", "Lighting & Fixtures", "Standard", "Starter 4-22W (Carton)", "4-22W", "Starter", "Carton", 60, "Standard"),
        PriceItem("DAN-CND-076", "CND", "Trunking & Hardware", "Standard", "Wall Plug", "Standard", "Wall Plug", "Pkt", 650, "Standard"),

        // PPE GEAR / TOOL (Page 4)
        PriceItem("DAN-TLS-077", "TLS", "PPE Gear & Tools", "Standard", "Safety Boot", "PPE", "Safety Gear", "Pair", 3500, "6 Months"),
        PriceItem("DAN-TLS-078", "TLS", "PPE Gear & Tools", "Standard", "Uniform", "PPE", "Safety Gear", "Pair", 4000, "Standard"),
        PriceItem("DAN-TLS-079", "TLS", "PPE Gear & Tools", "Standard", "Cordless Drill", "Cordless", "Power Tool", "1pc", 6500, "12 Months"),
        PriceItem("DAN-TLS-080", "TLS", "PPE Gear & Tools", "Ingco", "Ingco Electrical Tools", "Tool Set", "Tool Set", "Set", 100000, "12 Months")
    )

    fun generateAllSkus(): List<SkuEntity> {
        return priceList.map { item ->
            SkuEntity(
                skuId = item.skuId,
                categoryCode = item.code,
                categoryName = item.categoryName,
                brand = item.brand,
                productName = item.productName,
                specRating = item.specRating,
                itemType = item.itemType,
                packSize = item.unitLabel,
                priceKes = item.unitPriceKes,
                stockStatus = "Price List",
                warrantyLabel = item.warrantyLabel
            )
        }
    }

    fun formatKes(amount: Int): String {
        val formatter = NumberFormat.getNumberInstance(Locale.US)
        return "KES ${formatter.format(amount)}"
    }

    fun formatNumber(value: Int): String {
        return NumberFormat.getNumberInstance(Locale.US).format(value)
    }
}
