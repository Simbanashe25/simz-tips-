package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GoalEvent
import com.example.data.LeagueId
import com.example.data.Match
import com.example.data.MatchStats
import com.example.data.MatchStatus
import com.example.data.PredictionChoice
import com.example.data.SquadRating
import com.example.data.Team
import com.example.ui.components.GreenActionLink
import com.example.ui.components.LeagueBadge
import com.example.ui.components.TeamCrestBadge
import com.example.ui.components.WhoWillWinBanner
import com.example.ui.theme.DividerHairline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldOnPrimary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.PillBackground
import com.example.ui.theme.StatusFinishedBg
import com.example.ui.theme.StatusFinishedText
import com.example.ui.theme.SurfaceCanvas
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.data.StandingRow
import com.example.data.buildMatchInsights
import com.example.data.buildMatchPredictions
import com.example.ui.components.ExactScorelinesCard
import com.example.ui.components.HeadToHeadCard
import com.example.ui.components.KeyMarketsCard
import com.example.ui.components.LineupsCard
import com.example.ui.components.MatchDetailSectionSkeleton
import com.example.ui.components.MatchInfoCard
import com.example.ui.components.MiniLeagueTableCard
import com.example.ui.components.ModelComparisonCard
import com.example.ui.components.ModelConsensusCard
import com.example.ui.components.PredictionMethodologyCard
import com.example.ui.components.RecentFormCard
import com.example.ui.components.VictoryPathsAndRiskCard
import com.example.ui.components.WinningFactorsCard
import com.example.ui.theme.TextSecondary

private enum class DetailTab(val label: String) {
    OVERVIEW("Overview"),
    PREDICTIONS("Predictions"),
    FORM("Form"),
    TABLE("Table"),
    H2H("H2H"),
    STATS("Stats"),
    LINEUPS("Lineups")
}

/**
 * Match Detail screen combining Screenshot 2 (Header, Overview, Match Stats, Squads ratings)
 * and Screenshot 4 (Who will win? tinted photo prediction card).
 */
@Composable
fun MatchDetailScreen(
    match: Match,
    userPrediction: PredictionChoice?,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onVote: (PredictionChoice) -> Unit,
    onOpenTable: (LeagueId) -> Unit,
    standings: List<StandingRow> = emptyList(),
    isLoadingDetail: Boolean = false,
    onRetryH2h: () -> Unit = {},
    selectedBttsPick: Boolean? = null,
    selectedOver25Pick: Boolean? = null,
    onSelectBtts: (Boolean) -> Unit = {},
    onSelectOver25: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var expandStats by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(DetailTab.OVERVIEW) }
    var retriedH2h by remember(match.id) { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(selectedTab, match.id, match.h2h, isLoadingDetail) {
        if (selectedTab == DetailTab.H2H && match.h2h == null && !isLoadingDetail && !retriedH2h) {
            retriedH2h = true
            onRetryH2h()
        }
    }
    val insights = remember(match, standings) { buildMatchInsights(match, standings) }
    val predictions = remember(match, standings, insights) {
        buildMatchPredictions(match, standings, insights)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceCanvas)
    ) {
        // Pure white top bar matching Screenshot 2
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceCard)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("detail_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary
                )
            }
            Text(
                text = "${match.homeTeam.shortName} - ${match.awayTeam.shortName}",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                ),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (isLoadingDetail) {
                CircularProgressIndicator(
                    color = EmeraldPrimary,
                    strokeWidth = 2.dp,
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .size(16.dp)
                        .testTag("detail_loading_indicator")
                )
            }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("detail_favorite_button")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                    tint = if (isFavorite) EmeraldPrimary else TextPrimary
                )
            }
            IconButton(
                onClick = {
                    val scoreText = if (match.homeScore != null && match.awayScore != null) {
                        "${match.homeScore} : ${match.awayScore}"
                    } else {
                        "${match.dateShort} ${match.kickoffTime}"
                    }
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "${match.homeTeam.name} vs ${match.awayTeam.name} ($scoreText) — ${match.tourLabel} on Simz Tips"
                        )
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share match"))
                },
                modifier = Modifier.testTag("detail_share_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.IosShare,
                    contentDescription = "Share match",
                    tint = TextPrimary
                )
            }
        }
        HorizontalDivider(thickness = 1.dp, color = DividerHairline)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            // Elevated White Match Header Card (Screenshot 2)
            item(key = "header_card") {
                MatchHeaderCard(
                    match = match,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                )
            }

            // Horizontal Scrollable Detail Section Tabs
            item(key = "detail_tabs") {
                DetailTabStrip(
                    selectedTab = selectedTab,
                    onSelectTab = { selectedTab = it },
                    modifier = Modifier.padding(bottom = 14.dp)
                )
            }

            val stats = match.stats

            when (selectedTab) {
                DetailTab.OVERVIEW -> {
                    // Overview Timeline (Screenshot 2)
                    if (match.events.isNotEmpty()) {
                        item(key = "overview_header") {
                            SectionHeaderRow(
                                title = "Overview",
                                actionText = "Full overview",
                                onAction = { onOpenTable(match.leagueId) }
                            )
                        }
                        item(key = "overview_events") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SurfaceCard)
                            ) {
                                match.events.forEachIndexed { idx, event ->
                                    GoalEventRow(event = event)
                                    if (idx < match.events.lastIndex) {
                                        HorizontalDivider(thickness = 1.dp, color = DividerHairline)
                                    }
                                }
                            }
                        }
                    }

                    // Quick Predictions Snapshot (BTTS & Over 2.5)
                    item(key = "overview_prediction_card") {
                        PredictionInsightCard(
                            match = match,
                            bttsYesPct = predictions.bttsYesPct,
                            over25Pct = predictions.over25Pct,
                            onOpenPredictions = { selectedTab = DetailTab.PREDICTIONS },
                            modifier = Modifier.padding(
                                start = 16.dp,
                                end = 16.dp,
                                top = if (match.events.isNotEmpty()) 14.dp else 0.dp
                            )
                        )
                    }

                    // Recent Form preview
                    item(key = "form_header") {
                        SectionHeaderRow(
                            title = "Recent Form",
                            actionText = "See form",
                            onAction = { selectedTab = DetailTab.FORM },
                            modifier = Modifier.padding(
                                top = 18.dp,
                                bottom = 4.dp
                            )
                        )
                    }
                    item(key = "form_card") {
                        RecentFormCard(
                            homeForm = insights.homeForm,
                            awayForm = insights.awayForm,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    // Mini League Table preview
                    if (insights.miniTable.isNotEmpty()) {
                        item(key = "table_header") {
                            SectionHeaderRow(
                                title = "Table",
                                actionText = "Full table",
                                onAction = { onOpenTable(match.leagueId) },
                                modifier = Modifier.padding(top = 18.dp, bottom = 4.dp)
                            )
                        }
                        item(key = "mini_table_card") {
                            MiniLeagueTableCard(
                                match = match,
                                rows = insights.miniTable,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }

                    // Head-to-Head preview
                    item(key = "h2h_header") {
                        SectionHeaderRow(
                            title = "Head-to-Head",
                            actionText = "See H2H",
                            onAction = { selectedTab = DetailTab.H2H },
                            modifier = Modifier.padding(top = 18.dp, bottom = 4.dp)
                        )
                    }
                    item(key = "h2h_card") {
                        if (isLoadingDetail && match.h2h == null) {
                            MatchDetailSectionSkeleton(
                                rowCount = 4,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        } else {
                            HeadToHeadCard(
                                match = match,
                                h2h = insights.h2h,
                                onRetry = if (match.h2h == null) onRetryH2h else null,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }

                    // Match Stats Horizontal Cards (Screenshot 2)
                    if (stats != null) {
                        item(key = "stats_header") {
                            SectionHeaderRow(
                                title = "Match Stats",
                                actionText = if (expandStats) "Compact view" else "Full stats",
                                onAction = { expandStats = !expandStats },
                                modifier = Modifier.padding(top = 18.dp)
                            )
                        }

                        if (!expandStats) {
                            item(key = "stats_carousel") {
                                MatchStatsCarousel(match = match, stats = stats)
                            }
                        } else {
                            item(key = "stats_full_table") {
                                FullStatsCard(stats = stats, homeTeam = match.homeTeam, awayTeam = match.awayTeam)
                            }
                        }
                    }

                    // Lineups preview
                    item(key = "lineups_header") {
                        SectionHeaderRow(
                            title = "Lineups",
                            actionText = "See all",
                            onAction = { selectedTab = DetailTab.LINEUPS },
                            modifier = Modifier.padding(top = 18.dp, bottom = 4.dp)
                        )
                    }
                    item(key = "lineups_card") {
                        if (isLoadingDetail && match.lineups == null) {
                            MatchDetailSectionSkeleton(
                                rowCount = 5,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        } else {
                            LineupsCard(
                                match = match,
                                lineups = insights.lineups,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }

                    // Squads ratings comparison (Screenshot 2)
                    if (match.squadRatings.isNotEmpty()) {
                        item(key = "squad_ratings_header") {
                            SectionHeaderRow(
                                title = "Squads ratings",
                                actionText = "Table",
                                onAction = { onOpenTable(match.leagueId) },
                                modifier = Modifier.padding(top = 18.dp)
                            )
                        }
                        item(key = "squad_ratings_card") {
                            SquadRatingsCard(
                                ratings = match.squadRatings,
                                homeTeam = match.homeTeam,
                                awayTeam = match.awayTeam,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }

                    // Match Info Card
                    item(key = "match_info_header") {
                        SectionHeaderRow(
                            title = "Match Info",
                            actionText = "Table",
                            onAction = { onOpenTable(match.leagueId) },
                            modifier = Modifier.padding(top = 18.dp, bottom = 4.dp)
                        )
                    }
                    item(key = "match_info_card") {
                        MatchInfoCard(
                            info = insights.info,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }

                DetailTab.PREDICTIONS -> {
                    item(key = "pred_consensus_card") {
                        ModelConsensusCard(
                            match = match,
                            bundle = predictions,
                            selectedBttsPick = selectedBttsPick,
                            selectedOver25Pick = selectedOver25Pick,
                            onSelectBtts = onSelectBtts,
                            onSelectOver25 = onSelectOver25,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    item(key = "pred_comparison_header") {
                        SectionHeaderRow(
                            title = "Compare Models",
                            actionText = "Form",
                            onAction = { selectedTab = DetailTab.FORM },
                            modifier = Modifier.padding(top = 18.dp, bottom = 4.dp)
                        )
                    }
                    item(key = "pred_comparison_card") {
                        ModelComparisonCard(
                            match = match,
                            bundle = predictions,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    item(key = "pred_factors_header") {
                        SectionHeaderRow(
                            title = "Why They Win",
                            actionText = "H2H",
                            onAction = { selectedTab = DetailTab.H2H },
                            modifier = Modifier.padding(top = 18.dp, bottom = 4.dp)
                        )
                    }
                    item(key = "pred_factors_card") {
                        WinningFactorsCard(
                            match = match,
                            factors = predictions.winningFactors,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    item(key = "pred_scorelines_header") {
                        SectionHeaderRow(
                            title = "Likely Scores",
                            actionText = "Stats",
                            onAction = { selectedTab = DetailTab.STATS },
                            modifier = Modifier.padding(top = 18.dp, bottom = 4.dp)
                        )
                    }
                    item(key = "pred_scorelines_card") {
                        ExactScorelinesCard(
                            match = match,
                            topScorelines = predictions.topScorelines,
                            scoreMatrix = predictions.scoreMatrix,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    item(key = "pred_markets_header") {
                        SectionHeaderRow(
                            title = "Goals & Picks",
                            actionText = "Table",
                            onAction = { selectedTab = DetailTab.TABLE },
                            modifier = Modifier.padding(top = 18.dp, bottom = 4.dp)
                        )
                    }
                    item(key = "pred_markets_card") {
                        KeyMarketsCard(
                            match = match,
                            bundle = predictions,
                            selectedBttsPick = selectedBttsPick,
                            selectedOver25Pick = selectedOver25Pick,
                            onSelectBtts = onSelectBtts,
                            onSelectOver25 = onSelectOver25,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    item(key = "pred_paths_header") {
                        SectionHeaderRow(
                            title = "How They Win",
                            actionText = "Lineups",
                            onAction = { selectedTab = DetailTab.LINEUPS },
                            modifier = Modifier.padding(top = 18.dp, bottom = 4.dp)
                        )
                    }
                    item(key = "pred_paths_card") {
                        VictoryPathsAndRiskCard(
                            bundle = predictions,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    item(key = "pred_community_header") {
                        SectionHeaderRow(
                            title = "Community Vote",
                            actionText = "Full table",
                            onAction = { onOpenTable(match.leagueId) },
                            modifier = Modifier.padding(top = 18.dp, bottom = 4.dp)
                        )
                    }
                    item(key = "pred_community_vote") {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            WhoWillWinBanner(
                                match = match,
                                selectedChoice = userPrediction,
                                onVote = onVote
                            )
                        }
                    }

                    item(key = "pred_methodology_gap") {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                    item(key = "pred_methodology_card") {
                        PredictionMethodologyCard(
                            inputsUsed = predictions.inputsUsed,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }

                DetailTab.FORM -> {
                    item(key = "tab_form_header") {
                        SectionHeaderRow(
                            title = "Last 5 Games",
                            actionText = "Standings",
                            onAction = { selectedTab = DetailTab.TABLE },
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    item(key = "tab_form_card") {
                        RecentFormCard(
                            homeForm = insights.homeForm,
                            awayForm = insights.awayForm,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                    item(key = "tab_form_prediction") {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            PredictionInsightCard(
                                match = match,
                                bttsYesPct = predictions.bttsYesPct,
                                over25Pct = predictions.over25Pct,
                                onOpenPredictions = { selectedTab = DetailTab.PREDICTIONS }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            WhoWillWinBanner(
                                match = match,
                                selectedChoice = userPrediction,
                                onVote = onVote
                            )
                        }
                    }
                }

                DetailTab.TABLE -> {
                    item(key = "tab_table_header") {
                        SectionHeaderRow(
                            title = "${match.leagueId.displayName} Table",
                            actionText = "Full table",
                            onAction = { onOpenTable(match.leagueId) },
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    if (insights.miniTable.isNotEmpty()) {
                        item(key = "tab_table_card") {
                            MiniLeagueTableCard(
                                match = match,
                                rows = insights.miniTable,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        item(key = "tab_table_empty") {
                            if (isLoadingDetail) {
                                MatchDetailSectionSkeleton(
                                    rowCount = 6,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            } else {
                                EmptySectionCard(
                                    message = "No table data yet.",
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                    item(key = "tab_table_form_gap") {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                    item(key = "tab_table_form") {
                        RecentFormCard(
                            homeForm = insights.homeForm,
                            awayForm = insights.awayForm,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }

                DetailTab.H2H -> {
                    item(key = "tab_h2h_header") {
                        SectionHeaderRow(
                            title = "Head-to-Head",
                            actionText = "Form",
                            onAction = { selectedTab = DetailTab.FORM },
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    item(key = "tab_h2h_card") {
                        if (isLoadingDetail && match.h2h == null) {
                            MatchDetailSectionSkeleton(
                                rowCount = 5,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        } else {
                            HeadToHeadCard(
                                match = match,
                                h2h = insights.h2h,
                                onRetry = if (match.h2h == null) onRetryH2h else null,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                    item(key = "tab_h2h_info_header") {
                        SectionHeaderRow(
                            title = "Match Info",
                            actionText = "Full table",
                            onAction = { onOpenTable(match.leagueId) },
                            modifier = Modifier.padding(top = 18.dp, bottom = 4.dp)
                        )
                    }
                    item(key = "tab_h2h_info_card") {
                        MatchInfoCard(
                            info = insights.info,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }

                DetailTab.STATS -> {
                    if (stats != null) {
                        item(key = "tab_stats_header") {
                            SectionHeaderRow(
                                title = "Match Stats",
                                actionText = "Lineups",
                                onAction = { selectedTab = DetailTab.LINEUPS },
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                        item(key = "tab_stats_carousel") {
                            MatchStatsCarousel(match = match, stats = stats)
                        }
                        item(key = "tab_stats_gap") {
                            Spacer(modifier = Modifier.height(14.dp))
                        }
                        item(key = "tab_stats_full") {
                            FullStatsCard(
                                stats = stats,
                                homeTeam = match.homeTeam,
                                awayTeam = match.awayTeam
                            )
                        }
                    } else {
                        item(key = "tab_stats_empty") {
                            if (isLoadingDetail) {
                                MatchDetailSectionSkeleton(
                                    rowCount = 5,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            } else {
                                EmptySectionCard(
                                    message = "Stats appear after kickoff.",
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                    if (match.squadRatings.isNotEmpty()) {
                        item(key = "tab_stats_ratings_header") {
                            SectionHeaderRow(
                                title = "Squads ratings",
                                actionText = "Table",
                                onAction = { onOpenTable(match.leagueId) },
                                modifier = Modifier.padding(top = 18.dp, bottom = 4.dp)
                            )
                        }
                        item(key = "tab_stats_ratings_card") {
                            SquadRatingsCard(
                                ratings = match.squadRatings,
                                homeTeam = match.homeTeam,
                                awayTeam = match.awayTeam,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }

                DetailTab.LINEUPS -> {
                    item(key = "tab_lineups_header") {
                        SectionHeaderRow(
                            title = "Lineups",
                            actionText = "Stats",
                            onAction = { selectedTab = DetailTab.STATS },
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    item(key = "tab_lineups_card") {
                        if (isLoadingDetail && match.lineups == null) {
                            MatchDetailSectionSkeleton(
                                rowCount = 6,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        } else {
                            LineupsCard(
                                match = match,
                                lineups = insights.lineups,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                    if (match.squadRatings.isNotEmpty()) {
                        item(key = "tab_lineups_ratings_header") {
                            SectionHeaderRow(
                                title = "Squads ratings",
                                actionText = "Table",
                                onAction = { onOpenTable(match.leagueId) },
                                modifier = Modifier.padding(top = 18.dp, bottom = 4.dp)
                            )
                        }
                        item(key = "tab_lineups_ratings_card") {
                            SquadRatingsCard(
                                ratings = match.squadRatings,
                                homeTeam = match.homeTeam,
                                awayTeam = match.awayTeam,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                    item(key = "tab_lineups_info_header") {
                        SectionHeaderRow(
                            title = "Match Info",
                            actionText = "Full table",
                            onAction = { onOpenTable(match.leagueId) },
                            modifier = Modifier.padding(top = 18.dp, bottom = 4.dp)
                        )
                    }
                    item(key = "tab_lineups_info_card") {
                        MatchInfoCard(
                            info = insights.info,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailTabStrip(
    selectedTab: DetailTab,
    onSelectTab: (DetailTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SurfaceCard)
    ) {
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(DetailTab.entries, key = { it.name }) { tab ->
                val selected = tab == selectedTab
                Column(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onSelectTab(tab) }
                        .testTag("detail_tab_${tab.name.lowercase()}")
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (selected) TextPrimary else TextMuted,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (selected) EmeraldPrimary else Color.Transparent)
                    )
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = DividerHairline)
    }
}

@Composable
private fun MatchStatsCarousel(
    match: Match,
    stats: MatchStats
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            PossessionStatCard(
                homeTeam = match.homeTeam,
                awayTeam = match.awayTeam,
                homePercent = stats.homePossession,
                awayPercent = stats.awayPossession
            )
        }
        item {
            BarStatCard(
                title = "Total shots",
                homeTeam = match.homeTeam,
                awayTeam = match.awayTeam,
                homeValue = stats.homeShots,
                awayValue = stats.awayShots
            )
        }
        item {
            BarStatCard(
                title = "On target",
                homeTeam = match.homeTeam,
                awayTeam = match.awayTeam,
                homeValue = stats.homeShotsOnTarget,
                awayValue = stats.awayShotsOnTarget
            )
        }
        item {
            BarStatCard(
                title = "Corners",
                homeTeam = match.homeTeam,
                awayTeam = match.awayTeam,
                homeValue = stats.homeCorners,
                awayValue = stats.awayCorners
            )
        }
    }
}

@Composable
private fun EmptySectionCard(
    message: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp)
        )
    }
}

@Composable
private fun MatchHeaderCard(
    match: Match,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LeagueBadge(leagueId = match.leagueId, size = 20.dp, logoUrl = match.leagueLogoUrl)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = match.tourLabel,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSecondary,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    )
                }
                Text(
                    text = match.stadium,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextSecondary,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(thickness = 1.dp, color = DividerHairline)
            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    TeamCrestBadge(team = match.homeTeam, size = 56.dp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = match.homeTeam.shortName,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextSecondary,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    if (match.status == MatchStatus.UPCOMING) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = match.dateShort,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextSecondary,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                            Text(
                                text = match.kickoffTime,
                                style = MaterialTheme.typography.displaySmall.copy(
                                    color = TextSecondary,
                                    fontWeight = FontWeight.Normal
                                )
                            )
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${match.homeScore ?: 0}",
                                style = MaterialTheme.typography.displaySmall.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 38.sp
                                )
                            )
                            Text(
                                text = " : ",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = TextMuted,
                                    fontWeight = FontWeight.Normal
                                )
                            )
                            Text(
                                text = "${match.awayScore ?: 0}",
                                style = MaterialTheme.typography.displaySmall.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 38.sp
                                )
                            )
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    TeamCrestBadge(team = match.awayTeam, size = 56.dp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = match.awayTeam.shortName,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextSecondary,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Hairline divided by centered status pill (Screenshot 2 "Finished")
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), thickness = 1.dp, color = DividerHairline)
                val pillBg = when (match.status) {
                    MatchStatus.FINISHED -> StatusFinishedBg
                    MatchStatus.LIVE -> EmeraldPrimary
                    MatchStatus.UPCOMING -> EmeraldSoft
                }
                val pillFg = when (match.status) {
                    MatchStatus.FINISHED -> StatusFinishedText
                    MatchStatus.LIVE -> EmeraldOnPrimary
                    MatchStatus.UPCOMING -> EmeraldDark
                }
                val pillText = when (match.status) {
                    MatchStatus.FINISHED -> "Finished"
                    MatchStatus.LIVE -> "LIVE ${match.liveMinute}'"
                    MatchStatus.UPCOMING -> "Upcoming"
                }
                Box(
                    modifier = Modifier
                        .padding(horizontal = 10.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(pillBg)
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = pillText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = pillFg,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                HorizontalDivider(modifier = Modifier.weight(1f), thickness = 1.dp, color = DividerHairline)
            }
        }
    }
}

@Composable
private fun PredictionInsightCard(
    match: Match,
    bttsYesPct: Int,
    over25Pct: Int,
    onOpenPredictions: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.let { base ->
            if (onOpenPredictions != null) {
                base
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onOpenPredictions)
                    .testTag("prediction_insight_card")
            } else {
                base
            }
        },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(EmeraldSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = "Prediction insight",
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Tip: ${match.predictions.predictedScore}",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(EmeraldSoft)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${match.predictions.modelConfidence} confidence",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(PillBackground)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "BTTS $bttsYesPct%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (bttsYesPct >= 55) EmeraldDark else TextSecondary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(PillBackground)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "O2.5 $over25Pct%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (over25Pct >= 55) EmeraldDark else TextSecondary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = match.predictions.tipsterSummary,
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
            }
        }
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    actionText: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        )
        GreenActionLink(text = actionText, onClick = onAction)
    }
}

@Composable
private fun GoalEventRow(event: GoalEvent) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (event.isHomeTeam) Arrangement.Start else Arrangement.End
    ) {
        if (event.isHomeTeam) {
            Text(
                text = "${event.minute}'",
                style = MaterialTheme.typography.labelLarge.copy(color = TextMuted),
                modifier = Modifier.width(34.dp)
            )
            Icon(
                imageVector = Icons.Rounded.SportsSoccer,
                contentDescription = "Goal",
                tint = TextPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = event.playerName + if (event.isPenalty) " (P)" else "",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                if (!event.assistBy.isNullOrBlank()) {
                    Text(
                        text = "Assists: ${event.assistBy}",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                    )
                }
            }
        } else {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = event.playerName + if (event.isPenalty) " (P)" else "",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                if (!event.assistBy.isNullOrBlank()) {
                    Text(
                        text = "Assists: ${event.assistBy}",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Icon(
                imageVector = Icons.Rounded.SportsSoccer,
                contentDescription = "Goal",
                tint = TextPrimary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "${event.minute}'",
                style = MaterialTheme.typography.labelLarge.copy(color = TextMuted),
                textAlign = TextAlign.End,
                modifier = Modifier.width(34.dp)
            )
        }
    }
}

@Composable
private fun PossessionStatCard(
    homeTeam: Team,
    awayTeam: Team,
    homePercent: Int,
    awayPercent: Int
) {
    Card(
        modifier = Modifier.width(248.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Ball Possession",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium
                )
            )
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(thickness = 1.dp, color = DividerHairline)
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$homePercent%",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
                PossessionRing(team = homeTeam, percent = homePercent, arcColor = EmeraldPrimary)
                Text(
                    text = "vs",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                )
                PossessionRing(team = awayTeam, percent = awayPercent, arcColor = TextMuted)
                Text(
                    text = "$awayPercent%",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = TextSecondary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@Composable
private fun PossessionRing(team: Team, percent: Int, arcColor: Color) {
    val trackColor = DividerHairline
    Box(
        modifier = Modifier.size(50.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 2.6.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = 1.6.dp.toPx())
            )
            drawArc(
                color = arcColor,
                startAngle = -90f,
                sweepAngle = (percent / 100f) * 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        TeamCrestBadge(team = team, size = 28.dp)
    }
}

@Composable
private fun BarStatCard(
    title: String,
    homeTeam: Team,
    awayTeam: Team,
    homeValue: Int,
    awayValue: Int
) {
    val maxVal = maxOf(homeValue, awayValue, 1).toFloat()
    val homeFrac = (homeValue / maxVal).coerceIn(0.18f, 1f)
    val awayFrac = (awayValue / maxVal).coerceIn(0.18f, 1f)
    val homeWins = homeValue >= awayValue

    Card(
        modifier = Modifier.width(214.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium
                )
            )
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(thickness = 1.dp, color = DividerHairline)
            Spacer(modifier = Modifier.height(16.dp))

            StatBarRow(
                team = homeTeam,
                valueText = "$homeValue",
                fraction = homeFrac,
                barColor = if (homeWins) EmeraldPrimary else PillBackground,
                labelColor = if (homeWins) EmeraldOnPrimary else TextPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))
            StatBarRow(
                team = awayTeam,
                valueText = "$awayValue",
                fraction = awayFrac,
                barColor = if (!homeWins) EmeraldPrimary else PillBackground,
                labelColor = if (!homeWins) EmeraldOnPrimary else TextPrimary
            )
        }
    }
}

@Composable
private fun StatBarRow(
    team: Team,
    valueText: String,
    fraction: Float,
    barColor: Color,
    labelColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TeamCrestBadge(team = team, size = 24.dp)
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(22.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(22.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(barColor)
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = labelColor,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@Composable
private fun FullStatsCard(
    stats: MatchStats,
    homeTeam: Team,
    awayTeam: Team
) {
    val rows = listOf(
        Triple("Ball Possession", "${stats.homePossession}%", "${stats.awayPossession}%"),
        Triple("Total Shots", "${stats.homeShots}", "${stats.awayShots}"),
        Triple("Shots on Target", "${stats.homeShotsOnTarget}", "${stats.awayShotsOnTarget}"),
        Triple("Expected Goals (xG)", "%.2f".format(stats.homeXg), "%.2f".format(stats.awayXg)),
        Triple("Corners", "${stats.homeCorners}", "${stats.awayCorners}"),
        Triple("Passes", "${stats.homePasses}", "${stats.awayPasses}"),
        Triple("Fouls", "${stats.homeFouls}", "${stats.awayFouls}")
    )
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TeamCrestBadge(team = homeTeam, size = 26.dp)
                Text(
                    text = "Comparison",
                    style = MaterialTheme.typography.labelLarge.copy(color = TextMuted)
                )
                TeamCrestBadge(team = awayTeam, size = 26.dp)
            }
            Spacer(modifier = Modifier.height(10.dp))
            rows.forEachIndexed { idx, (label, h, a) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = h,
                        style = MaterialTheme.typography.labelLarge.copy(color = TextPrimary),
                        modifier = Modifier.width(54.dp)
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = a,
                        style = MaterialTheme.typography.labelLarge.copy(color = TextPrimary),
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(54.dp)
                    )
                }
                if (idx < rows.lastIndex) {
                    HorizontalDivider(thickness = 1.dp, color = DividerHairline)
                }
            }
        }
    }
}

@Composable
private fun SquadRatingsCard(
    ratings: List<SquadRating>,
    homeTeam: Team,
    awayTeam: Team,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            ratings.forEachIndexed { idx, rating ->
                val total = (rating.homeValue + rating.awayValue).coerceAtLeast(1f)
                val homeLeads = rating.homeValue >= rating.awayValue
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "%.1f".format(rating.homeValue),
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (homeLeads) EmeraldPrimary else TextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = rating.label,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Text(
                        text = "%.1f".format(rating.awayValue),
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (!homeLeads) EmeraldPrimary else TextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(rating.homeValue / total)
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(if (homeLeads) EmeraldPrimary else PillBackground)
                    )
                    Box(
                        modifier = Modifier
                            .weight(rating.awayValue / total)
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(if (!homeLeads) EmeraldPrimary else PillBackground)
                    )
                }
                if (idx < ratings.lastIndex) {
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TeamCrestBadge(team = homeTeam, size = 18.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = homeTeam.shortName,
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = awayTeam.shortName,
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    TeamCrestBadge(team = awayTeam, size = 18.dp)
                }
            }
        }
    }
}
