package com.cozybitsksr.peechekasach.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "peeche_ka_sach_prefs")

object FeatureFlags {
    const val ADS_ENABLED = false
    const val BILLING_ENABLED = false
    const val OPT_IN_SYNC_ENABLED = false
}

class AppPreferences(private val context: Context) {
    private val keyLang = stringPreferencesKey("app_language")

    val languageFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[keyLang] ?: "hi"
    }

    suspend fun setLanguage(lang: String) {
        val normalized = if (lang == "en") "en" else "hi"
        context.dataStore.edit { prefs ->
            prefs[keyLang] = normalized
        }
    }
}
