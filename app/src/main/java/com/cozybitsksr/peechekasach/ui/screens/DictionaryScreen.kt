package com.cozybitsksr.peechekasach.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.cozybitsksr.peechekasach.R
import com.cozybitsksr.peechekasach.data.DictionaryRepository
import com.cozybitsksr.peechekasach.ui.theme.BorderSubtle
import com.cozybitsksr.peechekasach.ui.theme.BrandForest
import com.cozybitsksr.peechekasach.ui.theme.BrandRed

@Composable
fun DictionaryScreen(lang: String) {
    val context = LocalContext.current
    val entries = remember { DictionaryRepository.loadEntries(context) }
    var query by remember { mutableStateOf("") }

    val filtered = remember(entries, query) {
        val q = query.trim().lowercase()
        if (q.isBlank()) entries
        else entries.filter {
            it.nameHi.lowercase().contains(q) ||
                it.nameEn.lowercase().contains(q) ||
                it.keywords.any { k -> k.lowercase().contains(q) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.dict_card_title),
            style = MaterialTheme.typography.headlineSmall,
        )

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            placeholder = {
                Text(if (lang == "hi") "पाम ऑयल, मैदा, INS 330 खोजें..." else "Search palm oil, maida, INS 330...")
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered, key = { it.id }) { item ->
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
                            text = if (lang == "hi") item.nameHi else item.nameEn,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (item.severity == "flag") BrandRed else BrandForest,
                        )
                        Text(
                            text = if (lang == "hi") item.noteHi else item.noteEn,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
    }
}
