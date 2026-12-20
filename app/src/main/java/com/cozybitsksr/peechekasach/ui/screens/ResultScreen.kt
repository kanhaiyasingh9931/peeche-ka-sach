package com.cozybitsksr.peechekasach.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cozybitsksr.peechekasach.R
import com.cozybitsksr.peechekasach.data.ShareCardExporter
import com.cozybitsksr.peechekasach.domain.ParsedLabel
import com.cozybitsksr.peechekasach.domain.ScoreResult
import com.cozybitsksr.peechekasach.domain.VegStatus
import com.cozybitsksr.peechekasach.domain.Verdict
import com.cozybitsksr.peechekasach.ui.theme.BorderSubtle
import com.cozybitsksr.peechekasach.ui.theme.BrandAmber
import com.cozybitsksr.peechekasach.ui.theme.BrandAmberContainer
import com.cozybitsksr.peechekasach.ui.theme.BrandForest
import com.cozybitsksr.peechekasach.ui.theme.BrandForestContainer
import com.cozybitsksr.peechekasach.ui.theme.BrandRed
import com.cozybitsksr.peechekasach.ui.theme.BrandRedContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    label: ParsedLabel,
    result: ScoreResult,
    lang: String,
    onBackHome: () -> Unit,
    onEditValues: () -> Unit,
) {
    val context = LocalContext.current

    val (verdictColor, verdictBg, verdictIcon, verdictText) = when (result.verdict) {
        Verdict.GREEN -> listOf(
            BrandForest,
            BrandForestContainer,
            Icons.Outlined.CheckCircle,
            if (lang == "hi") "रोज़ के लिए ठीक" else "Fine for daily use",
        )
        Verdict.YELLOW -> listOf(
            BrandAmber,
            BrandAmberContainer,
            Icons.Outlined.WarningAmber,
            if (lang == "hi") "कभी-कभी खाएं" else "Occasionally",
        )
        Verdict.RED -> listOf(
            BrandRed,
            BrandRedContainer,
            Icons.Outlined.ErrorOutline,
            if (lang == "hi") "रोज़ मत खाएं" else "Not for daily eating",
        )
    }

    val vColor = verdictColor as Color
    val vBg = verdictBg as Color
    val vIcon = verdictIcon as androidx.compose.ui.graphics.vector.ImageVector
    val vText = verdictText as String

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        label.productName.ifBlank {
                            if (lang == "hi") "पैकेट का सच" else "Label Result"
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackHome) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Home")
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Verdict Card (Colour + Icon + Text)
            Surface(
                color = vBg,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = vIcon, contentDescription = vText, tint = vColor)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = vText,
                            color = vColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "${result.score}/100",
                            fontSize = 36.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = vColor,
                        )
                        Text(
                            text = "Grade ${result.letter} · Formula ${result.formulaVersion}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = vColor,
                        )
                    }

                    if (result.isEstimate) {
                        Text(
                            text = if (lang == "hi") {
                                "अंदाज़ा (Estimate): लेबल पर फाइबर/प्रोटीन या कुछ मान अधूरे थे।"
                            } else {
                                "Estimate: some label fields (e.g. fibre/protein) were missing."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = vColor,
                        )
                    }
                }
            }

            // Sugar Teaspoon Visual
            if (result.sugarTeaspoonsPer100g != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, BorderSubtle),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (lang == "hi") {
                                "शुगर: ~${result.sugarTeaspoonsPer100g} चम्मच प्रति 100g"
                            } else {
                                "Sugar: ~${result.sugarTeaspoonsPer100g} teaspoons per 100g"
                            },
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = if (lang == "hi") {
                                "1 चम्मच ≈ 4g · पूरे दिन की सीमा ~25g (6 चम्मच)"
                            } else {
                                "1 tsp ≈ 4g · Daily guideline ~25g (6 tsp)"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            // Top 3 Reasons
            Text(
                text = if (lang == "hi") "मुख्य 3 वजहें" else "Top 3 Reasons",
                style = MaterialTheme.typography.titleMedium,
            )
            result.reasons.forEach { reason ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, BorderSubtle),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = if (lang == "hi") reason.titleHi else reason.titleEn,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (reason.isNegative) BrandRed else BrandForest,
                        )
                        Text(
                            text = if (lang == "hi") reason.detailHi else reason.detailEn,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            // Veg / Jain / Halal Ingredient Check
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, BorderSubtle),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val vegText = when (result.dietaryFlags.vegStatus) {
                        VegStatus.VEG -> if (lang == "hi") "शाकाहारी सामग्री (Veg)" else "Vegetarian ingredients"
                        VegStatus.EGG -> if (lang == "hi") "अंडा मौजूद (Egg)" else "Contains Egg"
                        VegStatus.NON_VEG -> if (lang == "hi") "नॉन-वेज सामग्री" else "Non-Veg ingredient detected"
                        VegStatus.UNKNOWN -> if (lang == "hi") "सामग्री उपलब्ध नहीं" else "Ingredients not provided"
                    }
                    Text(text = vegText, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (lang == "hi") result.dietaryFlags.jainReasonHi else result.dietaryFlags.jainReasonEn,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = if (lang == "hi") result.dietaryFlags.halalReasonHi else result.dietaryFlags.halalReasonEn,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            // Actions: Share Card + Edit Values + Correction Report
            Button(
                onClick = { ShareCardExporter.shareResultCard(context, label, result, lang) },
                colors = ButtonDefaults.buttonColors(containerColor = BrandForest),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (lang == "hi") "WhatsApp / शेयर कार्ड भेजें" else "Share Result Card")
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onEditValues,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(if (lang == "hi") "मान बदलें" else "Edit Values")
                }

                OutlinedButton(
                    onClick = {
                        val body = buildString {
                            appendLine("Product: ${label.productName}")
                            appendLine("Brand: ${label.brand}")
                            appendLine("Barcode: ${label.barcode ?: "N/A"}")
                            appendLine("Score: ${result.score}/100 (${result.letter}, ${result.formulaVersion})")
                            appendLine("Per 100g -> Energy: ${label.nutrition.energyKcal}, Sugar: ${label.nutrition.totalSugarG}g, SatFat: ${label.nutrition.saturatedFatG}g, Sodium: ${label.nutrition.sodiumMg}mg")
                            appendLine("Please describe what needs correction:")
                        }
                        val mail = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:cozybitsksr@gmail.com")
                            putExtra(Intent.EXTRA_SUBJECT, "Peeche Ka Sach Correction: ${label.productName}")
                            putExtra(Intent.EXTRA_TEXT, body)
                        }
                        context.startActivity(mail)
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Outlined.Flag, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (lang == "hi") "गलती रिपोर्ट" else "Report")
                }
            }

            Text(
                text = stringResource(R.string.disclaimer_body),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
