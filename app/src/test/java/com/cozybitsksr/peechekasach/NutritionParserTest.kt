package com.cozybitsksr.peechekasach

import com.cozybitsksr.peechekasach.domain.NutritionParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NutritionParserTest {

    @Test
    fun parseEnglishPer100gLabel_extractsAllFields() {
        val sample = """
            Nutrition Information (Per 100g)
            Energy: 485 kcal
            Protein: 6.5 g
            Carbohydrate: 68.0 g
            Total Sugars: 32.0 g
            Added Sugars: 28.0 g
            Total Fat: 20.5 g
            Saturated Fat: 9.2 g
            Trans Fat: 0.1 g
            Sodium: 340 mg
            Dietary Fibre: 2.1 g
            Ingredients: Refined wheat flour (maida), sugar, palm oil, invert syrup, INS 330.
        """.trimIndent()

        val parsed = NutritionParser.parse(sample)
        assertFalse(parsed.nutrition.normalizedFromServe)
        assertEquals(485.0, parsed.nutrition.energyKcal!!, 0.1)
        assertEquals(32.0, parsed.nutrition.totalSugarG!!, 0.1)
        assertEquals(9.2, parsed.nutrition.saturatedFatG!!, 0.1)
        assertEquals(340.0, parsed.nutrition.sodiumMg!!, 0.1)
        assertTrue(parsed.ingredientsText.contains("palm oil", ignoreCase = true))
    }

    @Test
    fun parsePerServeOnlyLabel_normalizesToPer100g() {
        val sample = """
            Serve size: 25g
            Energy: 120 kcal
            Total Sugar: 8 g
            Saturated Fat: 2.5 g
            Sodium: 100 mg
        """.trimIndent()

        val parsed = NutritionParser.parse(sample)
        assertTrue(parsed.nutrition.normalizedFromServe)
        assertEquals(480.0, parsed.nutrition.energyKcal!!, 0.1)
        assertEquals(32.0, parsed.nutrition.totalSugarG!!, 0.1)
        assertEquals(10.0, parsed.nutrition.saturatedFatG!!, 0.1)
        assertEquals(400.0, parsed.nutrition.sodiumMg!!, 0.1)
    }

    @Test
    fun parseMalformedAndBlankText_neverCrashes() {
        val blank = NutritionParser.parse("")
        assertTrue(blank.lowConfidenceFields.contains("sugar"))

        val garbage = NutritionParser.parse("### ??? 99999999999 kcal %%%% !@#")
        assertTrue(garbage.lowConfidenceFields.contains("energy"))
    }
}
