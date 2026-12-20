package com.example.model

enum class ComplexityTier(
    val level: Int,
    val shortLabel: String,
    val title: String,
    val subtitle: String,
    val baseRangeMinKes: Int,
    val baseRangeMaxKes: Int,
    val typicalDuration: String,
    val requiresSurveyNote: Boolean = false
) {
    SIMPLE(
        level = 1,
        shortLabel = "Tier 1 · Simple",
        title = "Simple Circuit Repairs",
        subtitle = "Domestic minor switches, sockets, lighting & fans",
        baseRangeMinKes = 800,
        baseRangeMaxKes = 1500,
        typicalDuration = "45 – 90 min"
    ),
    MODERATE(
        level = 2,
        shortLabel = "Tier 2 · Moderate",
        title = "Moderate Circuit Repairs",
        subtitle = "Appliances, MCB/RCCB faults, showers & DB upgrades",
        baseRangeMinKes = 2000,
        baseRangeMaxKes = 4500,
        typicalDuration = "2 – 4 hrs"
    ),
    ADVANCED(
        level = 3,
        shortLabel = "Tier 3 · Advanced",
        title = "Advanced Electrical Work",
        subtitle = "Rewiring, earthing, ATS changeover, solar & EV chargers",
        baseRangeMinKes = 6500,
        baseRangeMaxKes = 20000,
        typicalDuration = "1 – 3 days",
        requiresSurveyNote = true
    ),
    COMPLEX(
        level = 4,
        shortLabel = "Tier 4 · Complex",
        title = "Complex Industrial & 3-Phase",
        subtitle = "Three-phase DBs, motors, PLCs, capacitor banks & gensets",
        baseRangeMinKes = 12000,
        baseRangeMaxKes = 50000,
        typicalDuration = "2 – 5 days",
        requiresSurveyNote = true
    )
}

data class RepairService(
    val id: String,
    val tier: ComplexityTier,
    val title: String,
    val shortSummary: String,
    val fullDescription: String,
    val baseLabourKes: Int,
    val estimatedTime: String,
    val recommendedCategoryCodes: List<String>,
    val searchHints: List<String>
)

object RepairCatalog {
    val services: List<RepairService> = listOf(
        // Tier 1 - Simple Circuit Repairs (Domestic Minor)
        RepairService(
            id = "SRV-101",
            tier = ComplexityTier.SIMPLE,
            title = "Light Switches, Dimmers & 13A Sockets",
            shortSummary = "Replace faulty switches, dimmers, or burnt wall sockets",
            fullDescription = "Safe isolation, removal, terminal inspection, and replacement of damaged 1G/2G/3G light switches, rotary dimmers, or 13A single/twin wall sockets with polarity testing.",
            baseLabourKes = 1000,
            estimatedTime = "45 min",
            recommendedCategoryCodes = listOf("SWT", "TLS"),
            searchHints = listOf("Switch", "Socket", "Dimmer")
        ),
        RepairService(
            id = "SRV-102",
            tier = ComplexityTier.SIMPLE,
            title = "LED Lighting & Fixture Installation",
            shortSummary = "Bulbs, fluorescent tubes, ballasts & ceiling lights",
            fullDescription = "Install or troubleshoot LED bulbs, panel lights, T8 tube fittings, electronic ballasts, bulkheads, or outdoor IP66 security floodlights including holder replacement.",
            baseLabourKes = 950,
            estimatedTime = "45 – 60 min",
            recommendedCategoryCodes = listOf("LGT", "CBL"),
            searchHints = listOf("LED", "Panel", "Floodlight")
        ),
        RepairService(
            id = "SRV-103",
            tier = ComplexityTier.SIMPLE,
            title = "Extension Cords & Surge Protectors",
            shortSummary = "Troubleshoot loose plugs, burnt cables & power strips",
            fullDescription = "Continuity testing, fuse check, plug-top re-termination, and strain-relief repair for heavy-duty extension cords, surge strips, and appliance leads.",
            baseLabourKes = 800,
            estimatedTime = "30 – 45 min",
            recommendedCategoryCodes = listOf("CBL", "SWT"),
            searchHints = listOf("Flex", "13A", "Socket")
        ),
        RepairService(
            id = "SRV-104",
            tier = ComplexityTier.SIMPLE,
            title = "Ceiling Fan & Regulator Repair",
            shortSummary = "Mounting, capacitor swap & speed controller fix",
            fullDescription = "Balance inspection, bearing noise check, start/run capacitor replacement, wall regulator wiring, and secure ceiling down-rod mounting.",
            baseLabourKes = 1350,
            estimatedTime = "60 – 90 min",
            recommendedCategoryCodes = listOf("SWT", "CBL"),
            searchHints = listOf("Dimmer", "Flex", "Switch")
        ),
        RepairService(
            id = "SRV-105",
            tier = ComplexityTier.SIMPLE,
            title = "Doorbell & Basic Intercom Wiring",
            shortSummary = "Bell push buttons, chimes & low-voltage continuity",
            fullDescription = "Repair faulty bell push units, transformer supply checks, chime replacement, and basic gate-to-house intercom line fault tracing.",
            baseLabourKes = 1200,
            estimatedTime = "60 min",
            recommendedCategoryCodes = listOf("SWT", "CND"),
            searchHints = listOf("Bell", "Conduit", "Junction")
        ),

        // Tier 2 - Moderate Circuit Repairs (Appliances & Single-Phase DB)
        RepairService(
            id = "SRV-201",
            tier = ComplexityTier.MODERATE,
            title = "MCB Circuit Breaker & Fuse Replacement",
            shortSummary = "Swap tripped, weak, or burnt breakers in your DB",
            fullDescription = "Thermal inspection of busbars, load current clamping, replacement of failing single-pole or double-pole MCBs, and tightening of neutral/earth terminations.",
            baseLabourKes = 2400,
            estimatedTime = "1 – 2 hrs",
            recommendedCategoryCodes = listOf("BRK", "TLS"),
            searchHints = listOf("MCB", "Clamp", "Screwdriver")
        ),
        RepairService(
            id = "SRV-202",
            tier = ComplexityTier.MODERATE,
            title = "Short Circuit & Earth Leakage Fault Finding",
            shortSummary = "Diagnose nuisance tripping or partial room power loss",
            fullDescription = "Systematic insulation resistance (Megger) testing across ring and lighting circuits to isolate moisture ingress, pinched conductors, or faulty connected loads.",
            baseLabourKes = 3500,
            estimatedTime = "2 – 3 hrs",
            recommendedCategoryCodes = listOf("BRK", "TLS", "CBL"),
            searchHints = listOf("RCCB", "Megger", "Twin")
        ),
        RepairService(
            id = "SRV-203",
            tier = ComplexityTier.MODERATE,
            title = "Instant Shower & Water Heater Repair",
            shortSummary = "Heating elements, thermostats, pressure switches & DP",
            fullDescription = "Install new instant shower unit or replace burnt geyser element and thermostat, check 6.0mm dedicated feed integrity, and verify 20A/45A DP isolator safety.",
            baseLabourKes = 3200,
            estimatedTime = "2 hrs",
            recommendedCategoryCodes = listOf("SPL", "CBL", "BRK"),
            searchHints = listOf("Shower", "Geyser", "6.0mm")
        ),
        RepairService(
            id = "SRV-204",
            tier = ComplexityTier.MODERATE,
            title = "Domestic Appliance Diagnostics & Repair",
            shortSummary = "Microwaves, kettles, irons, blenders & fridge relays",
            fullDescription = "Component-level troubleshooting for electric kettles, irons, microwaves (magnetron/fuse), blenders, and fridge compressor overload/PTC start relays.",
            baseLabourKes = 2800,
            estimatedTime = "1.5 – 3 hrs",
            recommendedCategoryCodes = listOf("SPL", "TLS"),
            searchHints = listOf("Fridge", "Microwave", "Kettle")
        ),
        RepairService(
            id = "SRV-205",
            tier = ComplexityTier.MODERATE,
            title = "Single-Phase Consumer Unit (DB) Upgrade",
            shortSummary = "Upgrade old fuse box to RCCB & SPD protected DB",
            fullDescription = "Replace dated rewireable fuse boards with a modern DIN-rail consumer unit complete with main isolator, 30mA RCCB earth leakage protection, surge arrester, and labeled circuits.",
            baseLabourKes = 4500,
            estimatedTime = "3 – 4 hrs",
            recommendedCategoryCodes = listOf("BRK", "CBL", "CND"),
            searchHints = listOf("RCBO", "RCCB", "MCB")
        ),

        // Tier 3 - Advanced Electrical Work (Full Systems & Backup Power)
        RepairService(
            id = "SRV-301",
            tier = ComplexityTier.ADVANCED,
            title = "Full House or Office Rewiring",
            shortSummary = "Complete circuit redesign, conduit pull & load balancing",
            fullDescription = "Structured first-fix and second-fix rewiring for residential apartments, homes, or office suites including lighting, socket rings, cooker/shower radials, and DB commissioning.",
            baseLabourKes = 18500,
            estimatedTime = "2 – 4 days",
            recommendedCategoryCodes = listOf("CBL", "CND", "SWT", "BRK"),
            searchHints = listOf("90m Roll", "Conduit", "Twin")
        ),
        RepairService(
            id = "SRV-302",
            tier = ComplexityTier.ADVANCED,
            title = "Earthing Upgrade & Lightning Arrestor",
            shortSummary = "Low-resistance ground pit, copper rod & roof arrestor",
            fullDescription = "Install copper earth electrodes with inspection chamber, earth continuity bonding to the main DB, and rooftop air-terminal lightning down-conductor protection.",
            baseLabourKes = 11000,
            estimatedTime = "1 day",
            recommendedCategoryCodes = listOf("CBL", "CND", "BRK"),
            searchHints = listOf("10mm", "GI Conduit", "Gland")
        ),
        RepairService(
            id = "SRV-303",
            tier = ComplexityTier.ADVANCED,
            title = "Generator Changeover Switch (Manual / ATS)",
            shortSummary = "Automatic or manual source transfer without back-feed",
            fullDescription = "Wire and test 63A+ manual or automatic transfer switch (ATS) between KPLC grid supply and standby generator with clear interlock protection and phase indicators.",
            baseLabourKes = 9500,
            estimatedTime = "4 – 6 hrs",
            recommendedCategoryCodes = listOf("SOL", "BRK", "CBL"),
            searchHints = listOf("ATS", "SWA", "63A")
        ),
        RepairService(
            id = "SRV-304",
            tier = ComplexityTier.ADVANCED,
            title = "Solar PV, Hybrid Inverter & Battery Backup",
            shortSummary = "Full solar array, MPPT, lithium/gel bank & commissioning",
            fullDescription = "Design, mount, and commission hybrid inverters (1kVA–5kVA+), MPPT charge controllers, monocrystalline solar panels, and LiFePO4/Gel battery storage with DC protection.",
            baseLabourKes = 16000,
            estimatedTime = "1 – 2 days",
            recommendedCategoryCodes = listOf("SOL", "BRK", "CBL"),
            searchHints = listOf("Hybrid Inverter", "LiFePO4", "Panel")
        ),
        RepairService(
            id = "SRV-305",
            tier = ComplexityTier.ADVANCED,
            title = "EV Charger & Heavy-Duty AC Circuit",
            shortSummary = "Dedicated high-current armoured radial with RCBO",
            fullDescription = "Run dedicated armoured or trunked heavy-gauge supply from main DB to EV wallbox charger or multi-split air conditioner with dedicated Type-A/B protection.",
            baseLabourKes = 8500,
            estimatedTime = "4 – 6 hrs",
            recommendedCategoryCodes = listOf("CBL", "BRK", "CND"),
            searchHints = listOf("SWA", "6.0mm", "RCBO")
        ),

        // Tier 4 - Complex Industrial & Three-Phase Systems
        RepairService(
            id = "SRV-401",
            tier = ComplexityTier.COMPLEX,
            title = "Three-Phase DB Assembly & Load Balancing",
            shortSummary = "Commercial 3-phase panel build & phase failure protection",
            fullDescription = "Assemble, busbar, label, and thermally balance red/yellow/blue phases across commercial distribution boards including phase-sequence/under-voltage protection relays.",
            baseLabourKes = 24000,
            estimatedTime = "2 – 3 days",
            recommendedCategoryCodes = listOf("IND", "BRK", "CBL"),
            searchHints = listOf("Phase Relay", "3P MCB", "4P MCB")
        ),
        RepairService(
            id = "SRV-402",
            tier = ComplexityTier.COMPLEX,
            title = "Motor Rewinding & DOL / Star-Delta Starters",
            shortSummary = "Contactor panels, overload relays & starter diagnostics",
            fullDescription = "Inspect three-phase induction motors, rewind/test insulation, replace AC contactors and thermal overload relays, and troubleshoot DOL or Star-Delta starter panels.",
            baseLabourKes = 22000,
            estimatedTime = "1 – 3 days",
            recommendedCategoryCodes = listOf("IND", "TLS"),
            searchHints = listOf("Contactor", "Star-Delta", "DOL")
        ),
        RepairService(
            id = "SRV-403",
            tier = ComplexityTier.COMPLEX,
            title = "Industrial Control Panels & PLC Diagnostics",
            shortSummary = "Automation cabinets, sensor loops & relay logic faults",
            fullDescription = "Structured troubleshooting and retrofit of industrial control cabinets, proximity/level sensors, DIN-rail relay banks, and PLC I/O signal verification.",
            baseLabourKes = 35000,
            estimatedTime = "2 – 4 days",
            recommendedCategoryCodes = listOf("IND", "CND", "TLS"),
            searchHints = listOf("Relay", "Trunking", "Multimeter")
        ),
        RepairService(
            id = "SRV-404",
            tier = ComplexityTier.COMPLEX,
            title = "Power Factor Correction Capacitor Bank",
            shortSummary = "Reduce reactive KPLC penalties with automatic banks",
            fullDescription = "Power quality logging, capacitor bank sizing, automatic PF controller installation, detuned contactor wiring, and harmonic safety checks for commercial plants.",
            baseLabourKes = 32000,
            estimatedTime = "2 – 3 days",
            recommendedCategoryCodes = listOf("IND", "BRK"),
            searchHints = listOf("Contactor", "65A", "95A")
        ),
        RepairService(
            id = "SRV-405",
            tier = ComplexityTier.COMPLEX,
            title = "Generator Synchronization & Switchgear Service",
            shortSummary = "Commercial switchgear maintenance & paralleling",
            fullDescription = "Preventive servicing of ACB/MCCB commercial switchgear, contact resistance testing, torque checks, and multi-generator synchronization commissioning.",
            baseLabourKes = 45000,
            estimatedTime = "3 – 5 days",
            recommendedCategoryCodes = listOf("IND", "SOL", "BRK"),
            searchHints = listOf("Industrial Plug", "ATS", "63A")
        )
    )

    fun byTier(tier: ComplexityTier): List<RepairService> = services.filter { it.tier == tier }
    fun byId(id: String?): RepairService? = services.firstOrNull { it.id == id }
}
