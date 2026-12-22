package com.cozybitsksr.peechekasach.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.cozybitsksr.peechekasach.R
import com.cozybitsksr.peechekasach.data.PeecheKaSachDatabase
import com.cozybitsksr.peechekasach.data.ScanHistoryEntity
import com.cozybitsksr.peechekasach.domain.ParsedLabel
import com.cozybitsksr.peechekasach.domain.ScoreResult
import com.cozybitsksr.peechekasach.domain.ScoringEngine
import com.cozybitsksr.peechekasach.ui.screens.ConfirmScreen
import com.cozybitsksr.peechekasach.ui.screens.DictionaryScreen
import com.cozybitsksr.peechekasach.ui.screens.HistoryScreen
import com.cozybitsksr.peechekasach.ui.screens.HomeScreen
import com.cozybitsksr.peechekasach.ui.screens.MethodScreen
import com.cozybitsksr.peechekasach.ui.screens.ResultScreen
import com.cozybitsksr.peechekasach.ui.screens.ScanScreen
import com.cozybitsksr.peechekasach.ui.screens.SettingsScreen
import kotlinx.coroutines.launch

object Routes {
    const val HOME = "home"
    const val SCAN_LABEL = "scan_label"
    const val BARCODE = "barcode"
    const val CONFIRM = "confirm"
    const val RESULT = "result"
    const val HISTORY = "history"
    const val DICTIONARY = "dictionary"
    const val METHOD = "method"
    const val SETTINGS = "settings"
}

@Composable
fun PeecheKaSachNavHost(
    currentLang: String,
    onToggleLanguage: (String) -> Unit,
) {
    val context = LocalContext.current
    val db = remember { PeecheKaSachDatabase.get(context) }
    val historyItems by db.historyDao().observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    var pendingParsed by remember { mutableStateOf(ParsedLabel()) }
    var activeResult by remember { mutableStateOf<ScoreResult?>(null) }

    val bottomRoutes = setOf(Routes.HOME, Routes.HISTORY, Routes.DICTIONARY, Routes.METHOD)

    Scaffold(
        bottomBar = {
            if (currentRoute in bottomRoutes) {
                NavigationBar {
                    val items = listOf(
                        Triple(Routes.HOME, R.string.nav_home, Icons.Outlined.Home),
                        Triple(Routes.HISTORY, R.string.nav_history, Icons.Outlined.History),
                        Triple(Routes.DICTIONARY, R.string.nav_dictionary, Icons.AutoMirrored.Outlined.MenuBook),
                        Triple(Routes.METHOD, R.string.nav_method, Icons.Outlined.Science),
                    )
                    items.forEach { (route, labelRes, icon) ->
                        NavigationBarItem(
                            selected = currentRoute == route,
                            onClick = {
                                navController.navigate(route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(icon, contentDescription = stringResource(labelRes)) },
                            label = { Text(stringResource(labelRes)) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    currentLang = currentLang,
                    recentScans = historyItems,
                    onToggleLanguage = onToggleLanguage,
                    onScanLabelClick = { navController.navigate(Routes.SCAN_LABEL) },
                    onBarcodeClick = { navController.navigate(Routes.BARCODE) },
                    onMethodClick = { navController.navigate(Routes.METHOD) },
                    onDictionaryClick = { navController.navigate(Routes.DICTIONARY) },
                    onSettingsClick = { navController.navigate(Routes.SETTINGS) },
                )
            }
            composable(Routes.SCAN_LABEL) {
                ScanScreen(
                    isBarcodeMode = false,
                    lang = currentLang,
                    onBack = { navController.popBackStack() },
                    onParsedReady = { parsed ->
                        pendingParsed = parsed
                        navController.navigate(Routes.CONFIRM)
                    },
                )
            }
            composable(Routes.BARCODE) {
                ScanScreen(
                    isBarcodeMode = true,
                    lang = currentLang,
                    onBack = { navController.popBackStack() },
                    onParsedReady = { parsed ->
                        pendingParsed = parsed
                        navController.navigate(Routes.CONFIRM)
                    },
                )
            }
            composable(Routes.CONFIRM) {
                ConfirmScreen(
                    initial = pendingParsed,
                    lang = currentLang,
                    onBack = { navController.popBackStack() },
                    onConfirmScore = { confirmed ->
                        pendingParsed = confirmed
                        val res = ScoringEngine.score(confirmed)
                        activeResult = res
                        scope.launch {
                            db.historyDao().insert(
                                ScanHistoryEntity(
                                    productName = confirmed.productName,
                                    brand = confirmed.brand,
                                    barcode = confirmed.barcode,
                                    score = res.score,
                                    letter = res.letter,
                                    verdict = res.verdict.name,
                                    formulaVersion = res.formulaVersion,
                                    topReasonHi = res.reasons.firstOrNull()?.titleHi.orEmpty(),
                                    topReasonEn = res.reasons.firstOrNull()?.titleEn.orEmpty(),
                                    sugarPer100g = confirmed.nutrition.effectiveSugarG,
                                    isEstimate = res.isEstimate,
                                )
                            )
                        }
                        navController.navigate(Routes.RESULT)
                    },
                )
            }
            composable(Routes.RESULT) {
                val res = activeResult ?: ScoringEngine.score(pendingParsed)
                ResultScreen(
                    label = pendingParsed,
                    result = res,
                    lang = currentLang,
                    onBackHome = {
                        navController.popBackStack(Routes.HOME, inclusive = false)
                    },
                    onEditValues = { navController.popBackStack() },
                )
            }
            composable(Routes.HISTORY) {
                HistoryScreen(items = historyItems, lang = currentLang)
            }
            composable(Routes.DICTIONARY) {
                DictionaryScreen(lang = currentLang)
            }
            composable(Routes.METHOD) {
                MethodScreen(lang = currentLang, onBack = { navController.popBackStack() })
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    currentLang = currentLang,
                    onToggleLanguage = onToggleLanguage,
                    onClearHistory = {
                        scope.launch { db.historyDao().clearAll() }
                    },
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}
