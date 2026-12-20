package com.cozybitsksr.peechekasach.data

import com.cozybitsksr.peechekasach.domain.FoodCategory
import com.cozybitsksr.peechekasach.domain.NutritionPer100g
import com.cozybitsksr.peechekasach.domain.ParsedLabel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Bonus Open Food Facts lookup (ODbL 1.0 attribution shown on Method screen).
 * Never gates the user: if offline or barcode missing, returns null so user goes to label photo.
 */
object OpenFoodFactsClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    suspend fun lookupBarcode(barcode: String): ParsedLabel? = withContext(Dispatchers.IO) {
        val clean = barcode.trim().filter { it.isDigit() }
        if (clean.length < 8) return@withContext null

        try {
            val req = Request.Builder()
                .url("https://world.openfoodfacts.org/api/v2/product/$clean.json")
                .header("User-Agent", "PeecheKaSach/1.0 (cozybitsksr@gmail.com)")
                .build()

            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext null
                val body = resp.body?.string() ?: return@withContext null
                val root = JSONObject(body)
                if (root.optInt("status", 0) != 1) return@withContext null

                val p = root.optJSONObject("product") ?: return@withContext null
                val name = p.optString("product_name").ifBlank { p.optString("product_name_en") }
                val brand = p.optString("brands")
                val ingredients = p.optString("ingredients_text").ifBlank { p.optString("ingredients_text_en") }
                val nutr = p.optJSONObject("nutriments") ?: JSONObject()

                fun num(key: String): Double? =
                    if (nutr.has(key) && !nutr.isNull(key)) nutr.optDouble(key) else null

                val sodiumG = num("sodium_100g")
                val saltG = num("salt_100g")
                val sodiumMg = when {
                    sodiumG != null -> sodiumG * 1000.0
                    saltG != null -> (saltG / 2.5) * 1000.0
                    else -> null
                }

                val categories = p.optString("categories").lowercase()
                val category = if (categories.contains("beverage") || categories.contains("drink") || categories.contains("juice")) {
                    FoodCategory.BEVERAGE
                } else {
                    FoodCategory.GENERAL
                }

                val nutrition = NutritionPer100g(
                    energyKcal = num("energy-kcal_100g"),
                    proteinG = num("proteins_100g"),
                    carbsG = num("carbohydrates_100g"),
                    totalSugarG = num("sugars_100g"),
                    totalFatG = num("fat_100g"),
                    saturatedFatG = num("saturated-fat_100g"),
                    transFatG = num("trans-fat_100g"),
                    sodiumMg = sodiumMg?.let { kotlin.math.round(it * 10.0) / 10.0 },
                    fibreG = num("fiber_100g"),
                )

                ParsedLabel(
                    productName = name,
                    brand = brand,
                    barcode = clean,
                    category = category,
                    nutrition = nutrition,
                    ingredientsText = ingredients,
                )
            }
        } catch (_: Exception) {
            null
        }
    }
}
