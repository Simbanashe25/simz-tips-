package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.LeagueId
import com.example.data.ThemePreferences
import com.example.ui.PitchPulseViewModel
import com.example.ui.components.LocalLeagueLogos
import com.example.ui.components.MainTab
import com.example.ui.components.PitchPulseBottomBar
import com.example.ui.screens.FiltersScreen
import com.example.ui.screens.LeagueMatchesScreen
import com.example.ui.screens.LeagueTableScreen
import com.example.ui.screens.MatchDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.theme.PitchPulseTheme
import com.example.ui.theme.SurfaceCanvas

object PitchPulseRoutes {
    const val MATCH_DETAIL = "match_detail/{matchId}"
    const val LEAGUE_TABLE = "league_table/{leagueId}"
    const val LEAGUE_MATCHES = "league_matches/{leagueId}"

    fun matchDetail(matchId: String) = "match_detail/$matchId"
    fun leagueTable(leagueId: LeagueId) = "league_table/${leagueId.name}"
    fun leagueMatches(leagueId: LeagueId) = "league_matches/${leagueId.name}"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initialDarkMode = ThemePreferences.isDarkMode(this)
        applySystemBars(initialDarkMode)

        setContent {
            var isDarkMode by remember { mutableStateOf(initialDarkMode) }

            LaunchedEffect(isDarkMode) {
                applySystemBars(isDarkMode)
            }

            PitchPulseTheme(darkTheme = isDarkMode) {
                PitchPulseApp(
                    isDarkMode = isDarkMode,
                    onToggleDarkMode = { enabled ->
                        isDarkMode = enabled
                        ThemePreferences.setDarkMode(this@MainActivity, enabled)
                    }
                )
            }
        }
    }

    private fun applySystemBars(darkMode: Boolean) {
        val barStyle = if (darkMode) {
            val darkSurface = Color.rgb(0x16, 0x1B, 0x22)
            SystemBarStyle.dark(darkSurface)
        } else {
            SystemBarStyle.light(Color.WHITE, Color.WHITE)
        }
        enableEdgeToEdge(
            statusBarStyle = barStyle,
            navigationBarStyle = barStyle
        )
    }
}

@Composable
fun PitchPulseApp(
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    viewModel: PitchPulseViewModel = viewModel()
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val visitedBackStackIds = remember(navController) { mutableSetOf<String>() }

    // Show bottom nav on tabs, match detail, and league matches; hide on full League Table
    val showBottomBar = currentRoute != PitchPulseRoutes.LEAGUE_TABLE
    val activeTabRoute = when (currentRoute) {
        PitchPulseRoutes.MATCH_DETAIL, PitchPulseRoutes.LEAGUE_MATCHES -> MainTab.RESULTS.route
        else -> currentRoute
    }

    CompositionLocalProvider(LocalLeagueLogos provides uiState.leagueLogos) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = SurfaceCanvas,
            bottomBar = {
                if (showBottomBar) {
                    PitchPulseBottomBar(
                        currentRoute = activeTabRoute,
                        onSelectTab = { tab ->
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                NavHost(
                    navController = navController,
                    startDestination = MainTab.RESULTS.route
                ) {

                    composable(MainTab.RESULTS.route) { backStackEntry ->
                        RefreshOnReturnEffect(
                            backStackEntry = backStackEntry,
                            visitedIds = visitedBackStackIds,
                            onReturn = { viewModel.refreshData() }
                        )
                        ResultsScreen(
                            uiState = uiState,
                            onMatchClick = { matchId ->
                                navController.navigate(PitchPulseRoutes.matchDetail(matchId))
                            },
                            onOpenTable = { league ->
                                viewModel.selectTableLeague(league)
                                navController.navigate(PitchPulseRoutes.leagueTable(league))
                            },
                            onOpenLeague = { leagueId, remoteId, leagueName, logoUrl ->
                                viewModel.openLeagueMatches(leagueId, remoteId, leagueName, logoUrl)
                                navController.navigate(PitchPulseRoutes.leagueMatches(leagueId))
                            },
                            onSearchToggle = viewModel::setSearchActive,
                            onSearchQueryChange = viewModel::onSearchQueryChanged,
                            onDateSelected = viewModel::selectDate,
                            onRefresh = viewModel::refreshData
                        )
                    }

                    composable(MainTab.FILTERS.route) { backStackEntry ->
                        RefreshOnReturnEffect(
                            backStackEntry = backStackEntry,
                            visitedIds = visitedBackStackIds,
                            onReturn = { viewModel.refreshFiltersScreen() }
                        )
                        FiltersScreen(
                            uiState = uiState,
                            standingsProvider = viewModel::getStandingsFor,
                            onMatchClick = { matchId ->
                                navController.navigate(PitchPulseRoutes.matchDetail(matchId))
                            },
                            onCriteriaChange = viewModel::updateFilterCriteria,
                            onFilterDateSelected = viewModel::selectFilterDate
                        )
                    }

                    composable(MainTab.PROFILE.route) {
                        ProfileScreen(
                            isDarkMode = isDarkMode,
                            isRefreshing = uiState.isLoading,
                            onToggleDarkMode = onToggleDarkMode,
                            onRefresh = viewModel::refreshData
                        )
                    }

                    composable(
                        route = PitchPulseRoutes.LEAGUE_MATCHES,
                        arguments = listOf(navArgument("leagueId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        RefreshOnReturnEffect(
                            backStackEntry = backStackEntry,
                            visitedIds = visitedBackStackIds,
                            onReturn = { viewModel.refreshActiveLeagueMatches() }
                        )
                        LeagueMatchesScreen(
                            leagueTarget = uiState.activeLeagueTarget,
                            matches = uiState.activeLeagueMatches,
                            isLoading = uiState.isLoadingLeagueMatches,
                            onBack = { navController.popBackStack() },
                            onMatchClick = { matchId ->
                                navController.navigate(PitchPulseRoutes.matchDetail(matchId))
                            },
                            onOpenTable = { league ->
                                viewModel.selectTableLeague(league)
                                navController.navigate(PitchPulseRoutes.leagueTable(league))
                            }
                        )
                    }

                    composable(
                        route = PitchPulseRoutes.MATCH_DETAIL,
                        arguments = listOf(navArgument("matchId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val matchId = backStackEntry.arguments?.getString("matchId") ?: return@composable
                        RefreshOnReturnEffect(
                            backStackEntry = backStackEntry,
                            visitedIds = visitedBackStackIds,
                            onInitialOpen = { viewModel.loadMatchDetail(matchId) },
                            onReturn = { viewModel.loadMatchDetail(matchId) }
                        )
                        val match = uiState.matches.find { it.id == matchId }
                            ?: uiState.dayMatches.find { it.id == matchId }
                            ?: return@composable
                        MatchDetailScreen(
                            match = match,
                            standings = viewModel.getStandingsFor(match.leagueId),
                            isLoadingDetail = uiState.isLoadingDetail,
                            userPrediction = uiState.userPredictions[matchId],
                            isFavorite = matchId in uiState.favoriteMatchIds,
                            onBack = { navController.popBackStack() },
                            onToggleFavorite = { viewModel.toggleFavoriteMatch(matchId) },
                            onVote = { choice -> viewModel.submitPrediction(matchId, choice) },
                            onRetryH2h = { viewModel.loadMatchDetail(matchId) },
                            selectedBttsPick = uiState.bttsPicks[matchId],
                            selectedOver25Pick = uiState.over25Picks[matchId],
                            onSelectBtts = { bttsYes -> viewModel.selectBttsPick(matchId, bttsYes) },
                            onSelectOver25 = { over25 -> viewModel.selectOver25Pick(matchId, over25) },
                            onOpenTable = { league ->
                                viewModel.selectTableLeague(league)
                                navController.navigate(PitchPulseRoutes.leagueTable(league))
                            }
                        )
                    }

                    composable(
                        route = PitchPulseRoutes.LEAGUE_TABLE,
                        arguments = listOf(navArgument("leagueId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        RefreshOnReturnEffect(
                            backStackEntry = backStackEntry,
                            visitedIds = visitedBackStackIds,
                            onReturn = { viewModel.refreshData() }
                        )
                        val argName = backStackEntry.arguments?.getString("leagueId")
                        val initialLeague = LeagueId.entries.find { it.name == argName }
                            ?: uiState.activeTableLeague
                        val activeLeague = uiState.activeTableLeague.takeIf { it == initialLeague || argName == null }
                            ?: uiState.activeTableLeague
                        LeagueTableScreen(
                            leagueId = activeLeague,
                            activeFilter = uiState.activeTableFilter,
                            standings = viewModel.getStandingsFor(activeLeague),
                            isLoading = uiState.isLoading,
                            favoriteTeamIds = uiState.favoriteTeamIds,
                            onBack = { navController.popBackStack() },
                            onLeagueSelect = { viewModel.selectTableLeague(it) },
                            onFilterSelect = { viewModel.selectTableFilter(it) },
                            onToggleFavoriteTeam = viewModel::toggleFavoriteTeam
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RefreshOnReturnEffect(
    backStackEntry: NavBackStackEntry,
    visitedIds: MutableSet<String>,
    onInitialOpen: () -> Unit = {},
    onReturn: () -> Unit
) {
    DisposableEffect(backStackEntry) {
        var pausedWhileAttached = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    pausedWhileAttached = true
                }
                Lifecycle.Event.ON_RESUME -> {
                    if (pausedWhileAttached) {
                        pausedWhileAttached = false
                        onReturn()
                    } else if (visitedIds.add(backStackEntry.id)) {
                        onInitialOpen()
                    } else {
                        onReturn()
                    }
                }
                else -> Unit
            }
        }
        backStackEntry.lifecycle.addObserver(observer)
        onDispose {
            backStackEntry.lifecycle.removeObserver(observer)
        }
    }
}
