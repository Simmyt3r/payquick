package com.aistudio.payquick.domain

/**
 * Official catalog ported from Payquick v2 backend (`meter.py`, `vtu_provider.py`)
 * and v1 fallback plan lists (`BuyDataScreen.js`, `CableTVScreen.js`).
 */
object PayquickCatalog {

    val discos: List<DiscoInfo> = listOf(
        DiscoInfo("ikeja-electric", "Ikeja Electric", "IKEDC", "Lagos"),
        DiscoInfo("eko-electric", "Eko Electric", "EKEDC", "Lagos / Ogun"),
        DiscoInfo("abuja-electric", "Abuja Electric", "AEDC", "Abuja / FCT"),
        DiscoInfo("ibadan-electric", "Ibadan Electric", "IBEDC", "Oyo / Osun"),
        DiscoInfo("jos-electric", "Jos Electric", "JED", "Plateau"),
        DiscoInfo("kano-electric", "Kano Electric", "KEDCO", "Kano"),
        DiscoInfo("kaduna-electric", "Kaduna Electric", "KAEDC", "Kaduna"),
        DiscoInfo("enugu-electric", "Enugu Electric", "EEDC", "Enugu / Anambra"),
        DiscoInfo("benin-electric", "Benin Electric", "BEDC", "Edo / Delta"),
        DiscoInfo("portharcourt-electric", "Port Harcourt Electric", "PHED", "Rivers / Bayelsa"),
    )

    fun discoById(id: String): DiscoInfo =
        discos.firstOrNull { it.id == id } ?: DiscoInfo(id, id, id.uppercase(), "Nigeria")

    val airtimeServices: List<VtuService> = listOf(
        VtuService("mtn", "MTN", VtuCategory.AIRTIME),
        VtuService("airtel", "Airtel", VtuCategory.AIRTIME),
        VtuService("glo", "Glo", VtuCategory.AIRTIME),
        VtuService("etisalat", "9mobile", VtuCategory.AIRTIME),
    )

    val dataServices: List<VtuService> = listOf(
        VtuService("mtn-data", "MTN", VtuCategory.DATA),
        VtuService("airtel-data", "Airtel", VtuCategory.DATA),
        VtuService("glo-data", "Glo", VtuCategory.DATA),
        VtuService("etisalat-data", "9mobile", VtuCategory.DATA),
    )

    val tvServices: List<VtuService> = listOf(
        VtuService("dstv", "DStv", VtuCategory.TV, "Smartcard number"),
        VtuService("gotv", "GOtv", VtuCategory.TV, "IUC number"),
        VtuService("startimes", "StarTimes", VtuCategory.TV, "Smartcard number"),
    )

    fun servicesFor(category: VtuCategory): List<VtuService> = when (category) {
        VtuCategory.AIRTIME -> airtimeServices
        VtuCategory.DATA -> dataServices
        VtuCategory.TV -> tvServices
    }

    fun serviceById(serviceId: String): VtuService? =
        (airtimeServices + dataServices + tvServices).firstOrNull { it.id == serviceId }

    val airtimePresetsNaira = listOf(100L, 200L, 500L, 1_000L, 2_000L, 5_000L)
    val electricityPresetsNaira = listOf(1_000L, 2_000L, 3_000L, 5_000L, 10_000L, 20_000L)
    val fundingPresetsNaira = listOf(500L, 1_000L, 2_000L, 5_000L, 10_000L, 20_000L)

    /**
     * Reference fixed-price plans shown while VTpass live catalog credentials are not connected.
     * In production, plans are fetched server-side from `/api/vtu/plans/{category}/{serviceId}`.
     */
    fun fallbackPlans(serviceId: String): List<VtuPlan> = when (serviceId) {
        "mtn-data" -> listOf(
            VtuPlan("mtn-10mb-100", "10MB — 1 Day", 10_000L, "Daily"),
            VtuPlan("mtn-50mb-200", "50MB — 1 Day", 20_000L, "Daily"),
            VtuPlan("mtn-1gb-300", "1GB — 1 Day", 30_000L, "Daily"),
            VtuPlan("mtn-1gb-1000", "1GB — 30 Days", 100_000L, "Monthly"),
            VtuPlan("mtn-2gb-1200", "2GB — 30 Days", 120_000L, "Monthly"),
            VtuPlan("mtn-5gb-2500", "5GB — 30 Days", 250_000L, "Monthly"),
            VtuPlan("mtn-10gb-5000", "10GB — 30 Days", 500_000L, "Monthly"),
        )
        "airtel-data" -> listOf(
            VtuPlan("airtel-100mb-100", "100MB — 1 Day", 10_000L, "Reference"),
            VtuPlan("airtel-1gb-300", "1GB — 1 Day", 30_000L, "Reference"),
            VtuPlan("airtel-1-5gb-1000", "1.5GB — 30 Days", 100_000L, "Reference"),
            VtuPlan("airtel-3gb-1500", "3GB — 30 Days", 150_000L, "Reference"),
            VtuPlan("airtel-6gb-2500", "6GB — 30 Days", 250_000L, "Reference"),
        )
        "glo-data" -> listOf(
            VtuPlan("glo-200mb-100", "200MB — 1 Day", 10_000L, "Reference"),
            VtuPlan("glo-1-35gb-500", "1.35GB — 14 Days", 50_000L, "Reference"),
            VtuPlan("glo-2-9gb-1000", "2.9GB — 30 Days", 100_000L, "Reference"),
            VtuPlan("glo-5-8gb-2000", "5.8GB — 30 Days", 200_000L, "Reference"),
            VtuPlan("glo-10gb-3000", "10GB — 30 Days", 300_000L, "Reference"),
        )
        "etisalat-data" -> listOf(
            VtuPlan("9mobile-100mb-100", "100MB — 1 Day", 10_000L, "Reference"),
            VtuPlan("9mobile-1gb-1000", "1GB — 30 Days", 100_000L, "Reference"),
            VtuPlan("9mobile-2gb-1200", "2GB — 30 Days", 120_000L, "Reference"),
            VtuPlan("9mobile-4-5gb-2000", "4.5GB — 30 Days", 200_000L, "Reference"),
        )
        "dstv" -> listOf(
            VtuPlan("dstv-padi", "DStv Padi", 215_000L, "Monthly"),
            VtuPlan("dstv-yanga", "DStv Yanga", 300_000L, "Monthly"),
            VtuPlan("dstv-confam", "DStv Confam", 461_500L, "Monthly"),
            VtuPlan("dstv-compact", "DStv Compact", 900_000L, "Monthly"),
            VtuPlan("dstv-compactplus", "DStv Compact+", 1_425_000L, "Monthly"),
            VtuPlan("dstv-premium", "DStv Premium", 2_450_000L, "Monthly"),
        )
        "gotv" -> listOf(
            VtuPlan("gotv-smallie", "GOtv Smallie", 157_500L, "Monthly"),
            VtuPlan("gotv-jinja", "GOtv Jinja", 271_500L, "Monthly"),
            VtuPlan("gotv-jolli", "GOtv Jolli", 396_000L, "Monthly"),
            VtuPlan("gotv-max", "GOtv Max", 520_000L, "Monthly"),
            VtuPlan("gotv-supa", "GOtv Supa", 640_000L, "Monthly"),
        )
        "startimes" -> listOf(
            VtuPlan("nova", "StarTimes Nova", 120_000L, "Reference"),
            VtuPlan("basic", "StarTimes Basic", 210_000L, "Reference"),
            VtuPlan("smart", "StarTimes Smart", 280_000L, "Reference"),
            VtuPlan("classic", "StarTimes Classic", 310_000L, "Reference"),
        )
        else -> emptyList()
    }
}
