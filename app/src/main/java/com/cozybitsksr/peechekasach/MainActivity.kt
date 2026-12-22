package com.cozybitsksr.peechekasach

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.core.os.LocaleListCompat
import com.cozybitsksr.peechekasach.ads.AdManager
import com.cozybitsksr.peechekasach.data.AppPreferences
import com.cozybitsksr.peechekasach.ui.navigation.PeecheKaSachNavHost
import com.cozybitsksr.peechekasach.ui.theme.PeecheKaSachTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = AppPreferences(applicationContext)
        val initialLang = runBlocking { prefs.languageFlow.first() }
        applyAppLocale(initialLang)
        AdManager.requestConsentAndInit(this)

        setContent {
            val currentLang by prefs.languageFlow.collectAsState(initial = initialLang)
            val scope = rememberCoroutineScope()

            PeecheKaSachTheme {
                PeecheKaSachNavHost(
                    currentLang = currentLang,
                    onToggleLanguage = { nextLang ->
                        scope.launch {
                            prefs.setLanguage(nextLang)
                            applyAppLocale(nextLang)
                        }
                    },
                )
            }
        }
    }

    private fun applyAppLocale(lang: String) {
        val tag = if (lang == "en") "en" else "hi"
        val target = LocaleListCompat.forLanguageTags(tag)
        if (AppCompatDelegate.getApplicationLocales() != target) {
            AppCompatDelegate.setApplicationLocales(target)
        }
    }
}
