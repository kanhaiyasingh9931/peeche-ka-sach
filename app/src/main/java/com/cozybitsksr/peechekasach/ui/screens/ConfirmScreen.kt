package com.cozybitsksr.peechekasach.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.cozybitsksr.peechekasach.domain.FoodCategory
import com.cozybitsksr.peechekasach.domain.NutritionPer100g
import com.cozybitsksr.peechekasach.domain.ParsedLabel
import com.cozybitsksr.peechekasach.ui.theme.BrandAmber
import com.cozybitsksr.peechekasach.ui.theme.BrandAmberContainer
import com.cozybitsksr.peechekasach.ui.theme.BrandForest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmScreen(
    initial: ParsedLabel,
    lang: String,
    onBack: () -> Unit,
    onConfirmScore: (ParsedLabel) -> Unit,
) {
    var productName by remember { mutableStateOf(initial.productName) }
    var brand by remember { mutableStateOf(initial.brand) }
    var category by remember { mutableStateOf(initial.category) }

    var energy by remember { mutableStateOf(initial.nutrition.energyKcal?.toString() ?: "") }
    var totalSugar by remember { mutableStateOf(initial.nutrition.totalSugarG?.toString() ?: "") }
    var addedSugar by remember { mutableStateOf(initial.nutrition.addedSugarG?.toString() ?: "") }
    var satFat by remember { mutableStateOf(initial.nutrition.saturatedFatG?.toString() ?: "") }
    var transFat by remember { mutableStateOf(initial.nutrition.transFatG?.toString() ?: "") }
    var sodium by remember { mutableStateOf(initial.nutrition.sodiumMg?.toString() ?: "") }
    var protein by remember { mutableStateOf(initial.nutrition.proteinG?.toString() ?: "") }
    var fibre by remember { mutableStateOf(initial.nutrition.fibreG?.toString() ?: "") }
    var ingredients by remember { mutableStateOf(initial.ingredientsText) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (lang == "hi") "डेटा कन्फर्म करें (प्रति 100g)" else "Confirm Values (per 100g)")
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (initial.nutrition.normalizedFromServe) {
                Surface(color = BrandAmberContainer, shape = RoundedCornerShape(12.dp)) {
                    Text(
                        text = if (lang == "hi") {
                            "लेबल प्रति सर्व (${initial.nutrition.serveSizeG}g) था — ऐप ने इसे प्रति 100g में बदला है, कृपया जांच लें।"
                        } else {
                            "Label was per-serve (${initial.nutrition.serveSizeG}g) — normalized to per 100g. Please verify."
                        },
                        color = BrandAmber,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            OutlinedTextField(
                value = productName,
                onValueChange = { productName = it },
                label = { Text(if (lang == "hi") "प्रोडक्ट का नाम (वैकल्पिक)" else "Product name (optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            OutlinedTextField(
                value = brand,
                onValueChange = { brand = it },
                label = { Text(if (lang == "hi") "ब्रांड (वैकल्पिक)" else "Brand (optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = category == FoodCategory.GENERAL,
                    onClick = { category = FoodCategory.GENERAL },
                    label = { Text(if (lang == "hi") "खाना / स्नैक" else "General Food") },
                )
                FilterChip(
                    selected = category == FoodCategory.BEVERAGE,
                    onClick = { category = FoodCategory.BEVERAGE },
                    label = { Text(if (lang == "hi") "ड्रिंक / जूस" else "Beverage") },
                )
                FilterChip(
                    selected = category == FoodCategory.OIL_OR_GHEE,
                    onClick = { category = FoodCategory.OIL_OR_GHEE },
                    label = { Text(if (lang == "hi") "तेल / घी" else "Oil / Ghee") },
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NumField(
                    value = energy,
                    onChange = { energy = it },
                    label = if (lang == "hi") "ऊर्जा (kcal)" else "Energy (kcal)",
                    modifier = Modifier.weight(1f),
                )
                NumField(
                    value = totalSugar,
                    onChange = { totalSugar = it },
                    label = if (lang == "hi") "शुगर (g)" else "Total Sugar (g)",
                    modifier = Modifier.weight(1f),
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NumField(
                    value = satFat,
                    onChange = { satFat = it },
                    label = if (lang == "hi") "सैचुरेटेड फैट (g)" else "Sat. Fat (g)",
                    modifier = Modifier.weight(1f),
                )
                NumField(
                    value = sodium,
                    onChange = { sodium = it },
                    label = if (lang == "hi") "सोडियम (mg)" else "Sodium (mg)",
                    modifier = Modifier.weight(1f),
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NumField(
                    value = protein,
                    onChange = { protein = it },
                    label = if (lang == "hi") "प्रोटीन (g)" else "Protein (g)",
                    modifier = Modifier.weight(1f),
                )
                NumField(
                    value = fibre,
                    onChange = { fibre = it },
                    label = if (lang == "hi") "फाइबर (g)" else "Fibre (g)",
                    modifier = Modifier.weight(1f),
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NumField(
                    value = addedSugar,
                    onChange = { addedSugar = it },
                    label = if (lang == "hi") "एडेड शुगर (g)" else "Added Sugar (g)",
                    modifier = Modifier.weight(1f),
                )
                NumField(
                    value = transFat,
                    onChange = { transFat = it },
                    label = if (lang == "hi") "ट्रांस फैट (g)" else "Trans Fat (g)",
                    modifier = Modifier.weight(1f),
                )
            }

            OutlinedTextField(
                value = ingredients,
                onValueChange = { ingredients = it },
                label = { Text(if (lang == "hi") "सामग्री (Ingredients)" else "Ingredients text") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5,
            )

            Button(
                onClick = {
                    val confirmed = initial.copy(
                        productName = productName.trim(),
                        brand = brand.trim(),
                        category = category,
                        nutrition = NutritionPer100g(
                            energyKcal = energy.toDoubleOrNull(),
                            totalSugarG = totalSugar.toDoubleOrNull(),
                            addedSugarG = addedSugar.toDoubleOrNull(),
                            saturatedFatG = satFat.toDoubleOrNull(),
                            transFatG = transFat.toDoubleOrNull(),
                            sodiumMg = sodium.toDoubleOrNull(),
                            proteinG = protein.toDoubleOrNull(),
                            fibreG = fibre.toDoubleOrNull(),
                            serveSizeG = initial.nutrition.serveSizeG,
                            normalizedFromServe = initial.nutrition.normalizedFromServe,
                        ),
                        ingredientsText = ingredients.trim(),
                    )
                    onConfirmScore(confirmed)
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandForest),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
            ) {
                Text(if (lang == "hi") "सही है → स्कोर देखें" else "Looks right → See Score")
            }
        }
    }
}

@Composable
private fun NumField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = modifier,
    )
}
