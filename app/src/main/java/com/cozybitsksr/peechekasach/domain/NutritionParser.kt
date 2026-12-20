package com.cozybitsksr.peechekasach.domain

/**
 * Pure-Kotlin nutrition & ingredient parser.
 * Handles English & Hindi OCR text, per-100g vs per-serve normalization, and malformed input safely.
 */
object NutritionParser {

    private val serveSizeRegex = Regex(
        """(?:serve\s*size|serving\s*size|per\s*serve|सर्विंग)\s*[:\-]?\s*(\d+(?:\.\d+)?)\s*(?:g|gm|ml)""",
        RegexOption.IGNORE_CASE,
    )

    private val per100Regex = Regex("""per\s*100\s*(?:g|gm|ml)|प्रति\s*100""", RegexOption.IGNORE_CASE)

    fun parse(rawText: String, barcode: String? = null): ParsedLabel {
        if (rawText.isBlank()) {
            return ParsedLabel(
                barcode = barcode,
                lowConfidenceFields = setOf("energy", "sugar", "satFat", "sodium"),
                rawOcrText = rawText,
            )
        }

        val normalizedText = rawText
            .replace(',', '.')
            .replace('\r', '\n')

        val hasPer100 = per100Regex.containsMatchIn(normalizedText)
        val serveSizeG = serveSizeRegex.find(normalizedText)?.groupValues?.getOrNull(1)?.toDoubleOrNull()
        val scaleTo100 = if (!hasPer100 && serveSizeG != null && serveSizeG > 0.0 && serveSizeG != 100.0) {
            100.0 / serveSizeG
        } else {
            1.0
        }
        val normalizedFromServe = scaleTo100 != 1.0

        fun extractValue(patterns: List<String>, maxPlausible: Double = 2500.0): Double? {
            for (pattern in patterns) {
                val regex = Regex(pattern, setOf(RegexOption.IGNORE_CASE, RegexOption.MULTILINE))
                val match = regex.find(normalizedText) ?: continue
                val raw = match.groupValues.getOrNull(1)?.toDoubleOrNull() ?: continue
                if (raw >= 0.0 && raw <= maxPlausible) {
                    val scaled = raw * scaleTo100
                    return kotlin.math.round(scaled * 10.0) / 10.0
                }
            }
            return null
        }

        val energy = extractValue(
            listOf(
                """(?:energy|calories|ऊर्जा)\D{0,18}(\d+(?:\.\d+)?)\s*(?:kcal|Cal)?""",
            ),
            maxPlausible = 1200.0,
        )
        val protein = extractValue(
            listOf("""(?:protein|प्रोटीन)\D{0,15}(\d+(?:\.\d+)?)\s*g?"""),
            maxPlausible = 100.0,
        )
        val carbs = extractValue(
            listOf("""(?:carbohydrate|carbs|कार्बोहाइड्रेट)\D{0,18}(\d+(?:\.\d+)?)\s*g?"""),
            maxPlausible = 100.0,
        )
        val addedSugar = extractValue(
            listOf("""(?:added\s*sugars?|अतिरिक्त\s*शर्करा)\D{0,15}(\d+(?:\.\d+)?)\s*g?"""),
            maxPlausible = 100.0,
        )
        val totalSugar = extractValue(
            listOf("""(?:total\s*sugars?|sugars?|शुगर|शर्करा)\D{0,15}(\d+(?:\.\d+)?)\s*g?"""),
            maxPlausible = 100.0,
        ) ?: addedSugar
        val totalFat = extractValue(
            listOf("""(?:total\s*fat|fat|कुल\s*वसा|फैट)\D{0,15}(\d+(?:\.\d+)?)\s*g?"""),
            maxPlausible = 100.0,
        )
        val satFat = extractValue(
            listOf("""(?:saturated\s*fat|sat\.?\s*fat|सैचुरेटेड\s*फैट)\D{0,15}(\d+(?:\.\d+)?)\s*g?"""),
            maxPlausible = 100.0,
        )
        val transFat = extractValue(
            listOf("""(?:trans\s*fat|ट्रांस\s*फैट)\D{0,15}(\d+(?:\.\d+)?)\s*g?"""),
            maxPlausible = 100.0,
        )
        val fibre = extractValue(
            listOf("""(?:dietary\s*fib(?:re|er)|fib(?:re|er)|फाइबर)\D{0,15}(\d+(?:\.\d+)?)\s*g?"""),
            maxPlausible = 100.0,
        )

        var sodiumMg = extractValue(
            listOf("""(?:sodium|सोडियम)\D{0,15}(\d+(?:\.\d+)?)\s*mg?"""),
            maxPlausible = 20000.0,
        )
        if (sodiumMg == null) {
            val saltG = extractValue(
                listOf("""(?:salt|नमक)\D{0,15}(\d+(?:\.\d+)?)\s*g?"""),
                maxPlausible = 50.0,
            )
            if (saltG != null) {
                sodiumMg = kotlin.math.round((saltG / 2.5) * 1000.0 * 10.0) / 10.0
            }
        }

        val ingredientsMatch = Regex(
            """(?:ingredients|सामग्री)\s*[:\-]?\s*([\s\S]{5,800})""",
            RegexOption.IGNORE_CASE,
        ).find(rawText)
        val ingredientsText = ingredientsMatch?.groupValues?.getOrNull(1)
            ?.split(Regex("""\n\s*(?:nutrition|allergen|storage|mfg|fssai|best before)""", RegexOption.IGNORE_CASE))
            ?.firstOrNull()
            ?.replace('\n', ' ')
            ?.replace(Regex("""\s+"""), " ")
            ?.trim()
            .orEmpty()

        val lowConfidence = mutableSetOf<String>()
        if (energy == null) lowConfidence.add("energy")
        if (totalSugar == null) lowConfidence.add("sugar")
        if (satFat == null) lowConfidence.add("satFat")
        if (sodiumMg == null) lowConfidence.add("sodium")
        if (normalizedFromServe) lowConfidence.add("serveNormalized")

        val category = detectCategory(rawText, ingredientsText)

        return ParsedLabel(
            barcode = barcode,
            category = category,
            nutrition = NutritionPer100g(
                energyKcal = energy,
                proteinG = protein,
                carbsG = carbs,
                totalSugarG = totalSugar,
                addedSugarG = addedSugar,
                totalFatG = totalFat,
                saturatedFatG = satFat,
                transFatG = transFat,
                sodiumMg = sodiumMg,
                fibreG = fibre,
                serveSizeG = serveSizeG,
                normalizedFromServe = normalizedFromServe,
            ),
            ingredientsText = ingredientsText,
            lowConfidenceFields = lowConfidence,
            rawOcrText = rawText,
        )
    }

    private fun detectCategory(rawText: String, ingredients: String): FoodCategory {
        val combined = "$rawText $ingredients".lowercase()
        return when {
            combined.contains("100ml") ||
                combined.contains("beverage") ||
                combined.contains("carbonated water") ||
                combined.contains("fruit juice") -> FoodCategory.BEVERAGE
            combined.contains("pure ghee") ||
                combined.contains("edible vegetable oil") ||
                combined.contains("cooking oil") -> FoodCategory.OIL_OR_GHEE
            else -> FoodCategory.GENERAL
        }
    }
}
