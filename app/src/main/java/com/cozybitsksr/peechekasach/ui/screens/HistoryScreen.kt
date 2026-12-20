package com.cozybitsksr.peechekasach.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cozybitsksr.peechekasach.R
import com.cozybitsksr.peechekasach.data.ScanHistoryEntity
import com.cozybitsksr.peechekasach.ui.theme.BorderSubtle
import com.cozybitsksr.peechekasach.ui.theme.BrandAmber
import com.cozybitsksr.peechekasach.ui.theme.BrandForest
import com.cozybitsksr.peechekasach.ui.theme.BrandRed

@Composable
fun HistoryScreen(
    items: List<ScanHistoryEntity>,
    lang: String,
) {
    val redCount = items.count { it.verdict == "RED" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.nav_history),
            style = MaterialTheme.typography.headlineSmall,
        )

        if (items.isNotEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (lang == "hi") {
                        "घर का ऑडिट: ${items.size} पैकेट में से $redCount लाल (Red) हैं"
                    } else {
                        "Home Audit: $redCount of ${items.size} scanned packets are Red"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(14.dp),
                )
            }
        }

        if (items.isEmpty()) {
            Text(
                text = stringResource(R.string.recent_scans_empty),
                style = MaterialTheme.typography.bodyMedium,
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(items, key = { it.id }) { item ->
                    val badgeColor = when (item.verdict) {
                        "GREEN" -> BrandForest
                        "YELLOW" -> BrandAmber
                        else -> BrandRed
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, BorderSubtle),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.productName.ifBlank {
                                        if (lang == "hi") "स्कैन पैकेट" else "Scanned Packet"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = if (lang == "hi") item.topReasonHi else item.topReasonEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                            Text(
                                text = "${item.score}/100",
                                color = badgeColor,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}
