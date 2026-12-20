package com.cozybitsksr.peechekasach.domain

enum class Verdict {
    GREEN,
    YELLOW,
    RED,
}

enum class FoodCategory {
    GENERAL,
    BEVERAGE,
    OIL_OR_GHEE,
}

enum class VegStatus {
    VEG,
    NON_VEG,
    EGG,
    UNKNOWN,
}

data class NutritionPer100g(
    val energyKcal: Double? = null,
    val proteinG: Double? = null,
    val carbsG: Double? = null,
    val totalSugarG: Double? = null,
    val addedSugarG: Double? = null,
    val totalFatG: Double? = null,
    val saturatedFatG: Double? = null,
    val transFatG: Double? = null,
    val sodiumMg: Double? = null,
    val fibreG: Double? = null,
    val serveSizeG: Double? = null,
    val normalizedFromServe: Boolean = false,
) {
    val saltGrams: Double?
        get() = sodiumMg?.let { (it / 1000.0) * 2.5 }

    val effectiveSugarG: Double?
        get() = totalSugarG ?: addedSugarG
}

data class ParsedLabel(
    val productName: String = "",
    val brand: String = "",
    val barcode: String? = null,
    val category: FoodCategory = FoodCategory.GENERAL,
    val nutrition: NutritionPer100g = NutritionPer100g(),
    val ingredientsText: String = "",
    val lowConfidenceFields: Set<String> = emptySet(),
    val rawOcrText: String = "",
)

data class IngredientFlag(
    val id: String,
    val titleHi: String,
    val titleEn: String,
    val detailHi: String,
    val detailEn: String,
    val isConcern: Boolean = true,
)

data class DietaryFlags(
    val vegStatus: VegStatus = VegStatus.UNKNOWN,
    val jainFriendly: Boolean = true,
    val jainReasonHi: String = "",
    val jainReasonEn: String = "",
    val halalConcern: Boolean = false,
    val halalReasonHi: String = "",
    val halalReasonEn: String = "",
)

data class ScoreReason(
    val titleHi: String,
    val titleEn: String,
    val detailHi: String,
    val detailEn: String,
    val isNegative: Boolean,
)

data class ScoreResult(
    val formulaVersion: String,
    val score: Int,
    val letter: String,
    val verdict: Verdict,
    val isEstimate: Boolean,
    val negativePoints: Int,
    val positivePoints: Int,
    val reasons: List<ScoreReason>,
    val ingredientFlags: List<IngredientFlag>,
    val dietaryFlags: DietaryFlags,
    val sugarTeaspoonsPer100g: Double?,
    val sugarTeaspoonsPerServe: Double?,
)

data class DictionaryEntry(
    val id: String,
    val keywords: List<String>,
    val nameHi: String,
    val nameEn: String,
    val severity: String,
    val noteHi: String,
    val noteEn: String,
)
