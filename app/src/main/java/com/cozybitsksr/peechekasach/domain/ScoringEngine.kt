package com.cozybitsksr.peechekasach.domain

import kotlin.math.roundToInt

/**
 * Transparent Scoring Engine v1.0 (pure Kotlin, unit-testable, zero medical claims).
 * Inspired by Updated Nutri-Score (2024) + ICMR-NIN / FSSAI per-100g reference limits.
 */
object ScoringEngine {

    const val FORMULA_VERSION = "v1.0"

    fun score(label: ParsedLabel): ScoreResult {
        val n = label.nutrition
        val (ingredientFlags, dietaryFlags) = IngredientAnalyser.analyse(label.ingredientsText)

        val isMissingCore = n.energyKcal == null || n.effectiveSugarG == null ||
            n.saturatedFatG == null || n.sodiumMg == null
        val isEstimate = isMissingCore || n.fibreG == null || n.proteinG == null || n.normalizedFromServe

        // Negative points (0..40+ scale, higher = worse)
        val energyPts = pointsFromThresholds(
            n.energyKcal ?: 0.0,
            if (label.category == FoodCategory.BEVERAGE) listOf(7.0, 14.0, 21.0, 28.0, 35.0, 42.0, 49.0, 56.0, 63.0, 70.0)
            else listOf(80.0, 160.0, 240.0, 320.0, 400.0, 480.0, 560.0, 640.0, 720.0, 800.0),
        )
        val sugarPts = pointsFromThresholds(
            n.effectiveSugarG ?: 0.0,
            if (label.category == FoodCategory.BEVERAGE) listOf(0.5, 2.0, 3.5, 5.0, 6.5, 8.0, 9.5, 11.0, 12.5, 14.0)
            else listOf(3.4, 6.8, 10.0, 14.0, 17.0, 20.0, 24.0, 27.0, 31.0, 34.0, 37.0, 41.0, 44.0, 48.0, 51.0),
        )
        val satFatPts = pointsFromThresholds(
            n.saturatedFatG ?: 0.0,
            listOf(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0, 10.0),
        )
        val saltPts = pointsFromThresholds(
            n.saltGrams ?: 0.0,
            listOf(0.2, 0.4, 0.6, 0.8, 1.0, 1.2, 1.4, 1.6, 1.8, 2.0, 2.2, 2.4, 2.6, 2.8, 3.0),
        )

        val transPenalty = if ((n.transFatG ?: 0.0) >= 0.5) 4 else 0
        val negativePoints = energyPts + sugarPts + satFatPts + saltPts + transPenalty

        // Positive points (protein only credited when negative points < 11, per Nutri-Score fairness rule)
        val fibrePts = pointsFromThresholds(n.fibreG ?: 0.0, listOf(3.0, 4.1, 5.2, 6.3, 7.4))
        val rawProteinPts = pointsFromThresholds(n.proteinG ?: 0.0, listOf(2.4, 4.8, 7.2, 9.6, 12.0, 14.4, 16.8))
        val proteinPts = if (negativePoints < 11 || fibrePts >= 3) rawProteinPts else 0
        val positivePoints = fibrePts + proteinPts

        // Special fairness rule for cooking oils/ghee (avoid marking every pure oil red unfairly)
        val finalPoints = if (label.category == FoodCategory.OIL_OR_GHEE) {
            (satFatPts - 2).coerceAtLeast(1)
        } else {
            negativePoints - positivePoints
        }

        val letter = when {
            finalPoints <= 0 -> "A"
            finalPoints <= 2 -> "B"
            finalPoints <= 10 -> "C"
            finalPoints <= 18 -> "D"
            else -> "E"
        }

        val score = when (letter) {
            "A" -> (95 - (finalPoints + 5).coerceIn(0, 10)).coerceIn(85, 100)
            "B" -> if (finalPoints == 1) 78 else 72
            "C" -> (69 - ((finalPoints - 3) * 3.5).roundToInt()).coerceIn(40, 69)
            "D" -> (39 - ((finalPoints - 11) * 2.5).roundToInt()).coerceIn(18, 39)
            else -> (17 - ((finalPoints - 19) * 1.2).roundToInt()).coerceIn(0, 17)
        }

        val verdict = when {
            score >= 70 -> Verdict.GREEN
            score >= 40 -> Verdict.YELLOW
            else -> Verdict.RED
        }

        val effSugar = n.effectiveSugarG
        val sugarTsp100 = effSugar?.let { (it / 4.0 * 10.0).roundToInt() / 10.0 }
        val sugarTspServe = if (effSugar != null && n.serveSizeG != null && n.serveSizeG > 0) {
            val perServeSugar = effSugar * (n.serveSizeG / 100.0)
            (perServeSugar / 4.0 * 10.0).roundToInt() / 10.0
        } else {
            null
        }

        val reasons = buildTopReasons(n, sugarTsp100, ingredientFlags)

        return ScoreResult(
            formulaVersion = FORMULA_VERSION,
            score = score,
            letter = letter,
            verdict = verdict,
            isEstimate = isEstimate,
            negativePoints = negativePoints,
            positivePoints = positivePoints,
            reasons = reasons,
            ingredientFlags = ingredientFlags,
            dietaryFlags = dietaryFlags,
            sugarTeaspoonsPer100g = sugarTsp100,
            sugarTeaspoonsPerServe = sugarTspServe,
        )
    }

    private fun pointsFromThresholds(value: Double, thresholds: List<Double>): Int {
        var pts = 0
        for (t in thresholds) {
            if (value > t) pts++ else break
        }
        return pts
    }

    private fun buildTopReasons(
        n: NutritionPer100g,
        sugarTsp100: Double?,
        flags: List<IngredientFlag>,
    ): List<ScoreReason> {
        val list = mutableListOf<ScoreReason>()

        val sugar = n.effectiveSugarG
        if (sugar != null && sugar >= 12.0 && sugarTsp100 != null) {
            list += ScoreReason(
                titleHi = "शुगर ज़्यादा है (${sugar}g ≈ $sugarTsp100 चम्मच)",
                titleEn = "High in sugar (${sugar}g ≈ $sugarTsp100 tsp)",
                detailHi = "लेबल के हिसाब से 100g में ${sugar}g शुगर है (~$sugarTsp100 चम्मच)। दिन की आदर्श सीमा ~25g है।",
                detailEn = "Label shows ${sugar}g sugar per 100g (~$sugarTsp100 tsp). Daily guideline is about 25g.",
                isNegative = true,
            )
        } else if (sugar != null && sugar <= 5.0) {
            list += ScoreReason(
                titleHi = "शुगर कम है (${sugar}g / 100g)",
                titleEn = "Low in sugar (${sugar}g / 100g)",
                detailHi = "लेबल के अनुसार 100g में शुगर कम है।",
                detailEn = "Label shows low sugar per 100g.",
                isNegative = false,
            )
        }

        val salt = n.saltGrams
        if (salt != null && salt >= 1.2) {
            val saltRounded = (salt * 10.0).roundToInt() / 10.0
            list += ScoreReason(
                titleHi = "नमक ज़्यादा है (${saltRounded}g / 100g)",
                titleEn = "High in salt (${saltRounded}g / 100g)",
                detailHi = "100g में लगभग ${saltRounded}g नमक है; पूरे दिन की सीमा 5g है।",
                detailEn = "Contains about ${saltRounded}g salt per 100g; daily limit is 5g.",
                isNegative = true,
            )
        }

        val satFat = n.saturatedFatG
        if (satFat != null && satFat >= 5.0) {
            list += ScoreReason(
                titleHi = "सैचुरेटेड फैट ज़्यादा (${satFat}g / 100g)",
                titleEn = "High saturated fat (${satFat}g / 100g)",
                detailHi = "100g में ${satFat}g सैचुरेटेड फैट है (दैनिक सीमा ~22g)।",
                detailEn = "Contains ${satFat}g saturated fat per 100g (daily limit ~22g).",
                isNegative = true,
            )
        }

        for (flag in flags.filter { it.isConcern }) {
            if (list.size >= 3) break
            list += ScoreReason(
                titleHi = flag.titleHi,
                titleEn = flag.titleEn,
                detailHi = flag.detailHi,
                detailEn = flag.detailEn,
                isNegative = true,
            )
        }

        if (list.size < 3 && (n.proteinG ?: 0.0) >= 8.0) {
            list += ScoreReason(
                titleHi = "प्रोटीन अच्छा है (${n.proteinG}g / 100g)",
                titleEn = "Good protein (${n.proteinG}g / 100g)",
                detailHi = "लेबल के हिसाब से प्रति 100g प्रोटीन की मात्रा अच्छी है।",
                detailEn = "Label shows good protein content per 100g.",
                isNegative = false,
            )
        }

        if (list.size < 3 && (n.fibreG ?: 0.0) >= 4.0) {
            list += ScoreReason(
                titleHi = "फाइबर अच्छा है (${n.fibreG}g / 100g)",
                titleEn = "Good fibre (${n.fibreG}g / 100g)",
                detailHi = "लेबल के हिसाब से इसमें फाइबर की अच्छी मात्रा है।",
                detailEn = "Label shows good dietary fibre per 100g.",
                isNegative = false,
            )
        }

        if (list.isEmpty()) {
            list += ScoreReason(
                titleHi = "संतुलित लेबल मान",
                titleEn = "Balanced label values",
                detailHi = "लेबल में कोई बहुत अधिक शुगर, नमक या रेड-फ्लैग सामग्री नहीं दिखी।",
                detailEn = "No extreme sugar, salt, or red-flag ingredients detected on label.",
                isNegative = false,
            )
        }

        return list.take(3)
    }
}
