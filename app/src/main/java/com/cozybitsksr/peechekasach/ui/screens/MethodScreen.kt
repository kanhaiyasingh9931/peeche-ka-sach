package com.cozybitsksr.peechekasach.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.cozybitsksr.peechekasach.R
import com.cozybitsksr.peechekasach.data.FeatureFlags
import com.cozybitsksr.peechekasach.ui.theme.BorderSubtle
import com.cozybitsksr.peechekasach.ui.theme.BrandRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MethodScreen(
    lang: String = "hi",
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.method_card_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.back_to_home),
                        )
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
            InfoSectionCard(
                title = if (lang == "hi") "स्कोरिंग फॉर्मूला v1.0" else "Scoring Formula v1.0",
                body = if (lang == "hi") {
                    "• प्रति 100g/100ml के आधार पर नेगेटिव पॉइंट्स: ऊर्जा (kcal), कुल शुगर (g), सैचुरेटेड फैट (g), नमक (सोडियम × 2.5), और ट्रांस फैट।\n" +
                        "• पॉज़िटिव पॉइंट्स: फाइबर (g) और प्रोटीन (g)।\n" +
                        "• रंग वर्डिक्ट: 🟢 Green (70–100, A/B), 🟡 Yellow (40–69, C), 🔴 Red (0–39, D/E)।"
                } else {
                    "• Negative points per 100g/100ml: Energy (kcal), Total Sugar (g), Saturated Fat (g), Salt (sodium × 2.5), and Trans Fat.\n" +
                        "• Positive points: Dietary Fibre (g) and Protein (g).\n" +
                        "• Verdict bands: 🟢 Green (70–100, A/B), 🟡 Yellow (40–69, C), 🔴 Red (0–39, D/E)."
                },
            )

            InfoSectionCard(
                title = if (lang == "hi") "स्रोत और एट्रिब्यूशन" else "Sources & Attribution",
                body = if (lang == "hi") {
                    "• अपडेटेड Nutri-Score (2024) से प्रेरित पारदर्शी फॉर्मूला।\n" +
                        "• ICMR-NIN 2024 व FSSAI 2020 लेबलिंग सीमाएं (शुगर ~25g/दिन, नमक 5g/दिन)।\n" +
                        "• बोनस बारकोड डेटा: Open Food Facts (ODbL 1.0)।\n" +
                        "• सुधार या शिकायत: cozybitsksr@gmail.com (7 दिनों में समीक्षा)।"
                } else {
                    "• Transparent formula inspired by Updated Nutri-Score (2024).\n" +
                        "• ICMR-NIN 2024 & FSSAI 2020 reference limits (sugar ~25g/day, salt 5g/day).\n" +
                        "• Bonus barcode data: Open Food Facts (ODbL 1.0).\n" +
                        "• Corrections / brand queries: cozybitsksr@gmail.com (7-day review)."
                },
            )

            InfoSectionCard(
                title = stringResource(R.string.disclaimer_title),
                body = stringResource(R.string.disclaimer_body),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    currentLang: String,
    onToggleLanguage: (String) -> Unit,
    onClearHistory: () -> Unit,
    onBack: () -> Unit,
) {
    var contributeOptIn by remember { mutableStateOf(false) }
    var cleared by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.back_to_home),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, BorderSubtle),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(stringResource(R.string.settings_lang), style = MaterialTheme.typography.titleMedium)
                    FilledTonalButton(
                        onClick = { onToggleLanguage(if (currentLang == "hi") "en" else "hi") }
                    ) {
                        Text(if (currentLang == "hi") "Switch to English" else "हिंदी में बदलें")
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, BorderSubtle),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (currentLang == "hi") "कंट्रीब्यूट (Opt-in)" else "Contribute Verified Scans (Opt-in)",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = if (currentLang == "hi") {
                                "डिफ़ॉल्ट रूप से बंद है; कोई भी फोटो बिना अनुमति सर्वर पर नहीं जाती।"
                            } else {
                                "Off by default; photos never leave your phone without opt-in."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    Switch(
                        checked = contributeOptIn,
                        onCheckedChange = { contributeOptIn = it },
                    )
                }
            }

            InfoSectionCard(
                title = if (currentLang == "hi") "प्राइवेसी पॉलिसी (Privacy Policy)" else "Privacy Policy",
                body = if (currentLang == "hi") {
                    "• फोटो और OCR 100% आपके फोन पर (ऑन-डिवाइस) चलते हैं।\n" +
                        "• बिना आपकी अनुमति के कोई फोटो या स्कैन सर्वर पर अपलोड नहीं होता।\n" +
                        "• स्कैन हिस्ट्री केवल आपके फोन (Room DB) में रहती है और Settings से कभी भी डिलीट की जा सकती है।\n" +
                        "• बारकोड बोनस लुकअप में केवल बारकोड नंबर Open Food Facts को भेजा जाता है।\n" +
                        "• संपर्क / डेटा डिलीट / सुधार: cozybitsksr@gmail.com"
                } else {
                    "• Photos and OCR run 100% on-device (offline).\n" +
                        "• No photos or scans are uploaded to any server unless you explicitly opt in.\n" +
                        "• Scan history is stored locally on your device and can be deleted anytime in Settings.\n" +
                        "• Barcode bonus lookup sends only the barcode digits to Open Food Facts.\n" +
                        "• Contact / corrections / data requests: cozybitsksr@gmail.com"
                },
            )

            Text(
                text = "${stringResource(R.string.settings_ads_flag)} (ads=${FeatureFlags.ADS_ENABLED}, billing=${FeatureFlags.BILLING_ENABLED})",
                style = MaterialTheme.typography.bodyMedium,
            )

            Button(
                onClick = {
                    onClearHistory()
                    cleared = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandRed),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    if (cleared) {
                        if (currentLang == "hi") "लोकल हिस्ट्री साफ हो गई" else "Local history cleared"
                    } else {
                        if (currentLang == "hi") "लोकल डेटा / हिस्ट्री डिलीट करें" else "Delete Local History & Data"
                    }
                )
            }
        }
    }
}

@Composable
private fun InfoSectionCard(title: String, body: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, BorderSubtle),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(text = body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
