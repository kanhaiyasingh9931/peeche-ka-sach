package com.cozybitsksr.peechekasach

import com.cozybitsksr.peechekasach.domain.FoodCategory
import com.cozybitsksr.peechekasach.domain.NutritionPer100g
import com.cozybitsksr.peechekasach.domain.ParsedLabel
import com.cozybitsksr.peechekasach.domain.ScoringEngine
import com.cozybitsksr.peechekasach.domain.Verdict
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoringEngineTest {

    @Test
    fun highSugarPalmOilBiscuit_scoresRedWithTeaspoons() {
        val label = ParsedLabel(
            productName = "Sweet Biscuit Sample",
            nutrition = NutritionPer100g(
                energyKcal = 490.0,
                proteinG = 6.0,
                totalSugarG = 38.0,
                saturatedFatG = 10.0,
                sodiumMg = 380.0,
                fibreG = 1.5,
            ),
            ingredientsText = "Refined wheat flour (maida), sugar, palm oil, invert syrup",
        )

        val result = ScoringEngine.score(label)
        assertEquals(Verdict.RED, result.verdict)
        assertTrue(result.score < 40)
        assertEquals(9.5, result.sugarTeaspoonsPer100g!!, 0.1)
        assertTrue(result.ingredientFlags.any { it.id == "palm_oil" })
        assertTrue(result.ingredientFlags.any { it.id == "maida_first" })
        assertEquals(3, result.reasons.size)
    }

    @Test
    fun plainOats_scoresGreen() {
        val label = ParsedLabel(
            productName = "Rolled Oats Sample",
            nutrition = NutritionPer100g(
                energyKcal = 370.0,
                proteinG = 13.0,
                totalSugarG = 1.0,
                saturatedFatG = 1.2,
                sodiumMg = 5.0,
                fibreG = 10.0,
            ),
            ingredientsText = "100% Wholegrain Oats",
        )

        val result = ScoringEngine.score(label)
        assertEquals(Verdict.GREEN, result.verdict)
        assertTrue(result.score >= 70)
        assertFalse(result.isEstimate)
    }

    @Test
    fun missingFibreAndProtein_marksEstimateBadge() {
        val label = ParsedLabel(
            productName = "Namkeen Sample",
            nutrition = NutritionPer100g(
                energyKcal = 520.0,
                totalSugarG = 4.0,
                saturatedFatG = 6.0,
                sodiumMg = 700.0,
            ),
        )

        val result = ScoringEngine.score(label)
        assertTrue(result.isEstimate)
    }

    @Test
    fun sugaryBeverage_usesStrictBeverageTable() {
        val label = ParsedLabel(
            productName = "Sweet Drink Sample",
            category = FoodCategory.BEVERAGE,
            nutrition = NutritionPer100g(
                energyKcal = 45.0,
                totalSugarG = 11.0,
                saturatedFatG = 0.0,
                sodiumMg = 20.0,
                fibreG = 0.0,
                proteinG = 0.0,
            ),
        )

        val result = ScoringEngine.score(label)
        assertTrue(result.score < 70)
    }
}
