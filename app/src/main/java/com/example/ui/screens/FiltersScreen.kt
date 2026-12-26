package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CountMatchType
import com.example.data.EloGapBucket
import com.example.data.EvaluatedMatch
import com.example.data.FilterPreset
import com.example.data.FilterSort
import com.example.data.H2hBucket
import com.example.data.LeagueId
import com.example.data.MatchFilterCriteria
import com.example.data.MatchStatus
import com.example.data.PredictionSide
import com.example.data.StandingRow
import com.example.data.StatusFilter
import com.example.data.TeamConditionMode
import com.example.data.TeamFilterRule
import com.example.data.WinProbBucket
import com.example.data.applyMatchFilters
import com.example.data.evaluateMatches
import com.example.ui.PitchPulseUiState
import com.example.ui.components.DateStripBar
import com.example.ui.components.FiltersSkeletonContent
import com.example.ui.components.LeagueBadge
import com.example.ui.components.TeamCrestBadge
import com.example.ui.components.formatSelectedDateTitle
import com.example.ui.theme.DividerHairline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldOnPrimary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.PillBackground
import com.example.ui.theme.PillOutline
import com.example.ui.theme.SurfaceCanvas
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrendDown

@Composable
fun FiltersScreen(
    uiState: PitchPulseUiState,
    standingsProvider: (LeagueId) -> List<StandingRow>,
    onMatchClick: (String) -> Unit,
    onCriteriaChange: (MatchFilterCriteria) -> Unit = {},
    onFilterDateSelected: (String?) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val criteria = uiState.filterCriteria
    var showTunePanel by remember { mutableStateOf(false) }
    var editingMatchupSide by remember { mutableStateOf<Int?>(null) }

    val evaluated = remember(uiState.matches, uiState.dataSourceStatus) {
        evaluateMatches(uiState.matches, standingsProvider)
    }
    val results = remember(evaluated, criteria) {
        applyMatchFilters(evaluated, criteria)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceCanvas)
    ) {
        // Minimal top header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceCard)
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Filters",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    val dateSuffix = criteria.selectedDate?.let { " • ${formatSelectedDateTitle(it)}" }.orEmpty()
                    Text(
                        text = "${results.size} ${if (results.size == 1) "match" else "matches"}$dateSuffix",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    )
                }

                if (uiState.isLoadingFilterDate) {
                    CircularProgressIndicator(
                        color = EmeraldPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .size(16.dp)
                            .testTag("filters_date_loading_indicator")
                    )
                }

                // Tune toggle button for secondary filters
                Surface(
                    onClick = { showTunePanel = !showTunePanel },
                    shape = RoundedCornerShape(20.dp),
                    color = if (showTunePanel || criteria.activeTuneCount > 0) EmeraldSoft else PillBackground,
                    border = BorderStroke(
                        1.dp,
                        if (showTunePanel || criteria.activeTuneCount > 0) EmeraldPrimary.copy(alpha = 0.4f) else PillOutline
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("filters_tune_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Toggle advanced filters",
                            tint = if (showTunePanel || criteria.activeTuneCount > 0) EmeraldDark else TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (criteria.activeTuneCount > 0) "Tune (${criteria.activeTuneCount})" else "Tune",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (showTunePanel || criteria.activeTuneCount > 0) EmeraldDark else TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        )
                    }
                }
            }

            // Horizontal date scroll just like Results screen (with All Dates option)
            DateStripBar(
                selectedDate = criteria.selectedDate,
                onDateSelected = { dateStr ->
                    val nextDate = if (criteria.selectedDate == dateStr) null else dateStr
                    onFilterDateSelected(nextDate)
                },
                showAllOption = true,
                onAllSelected = { onFilterDateSelected(null) }
            )

            // Quick preset row (All, Best vs Worst, Best vs Best, Worst vs Worst, etc.)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(FilterPreset.entries) { preset ->
                    val selected = criteria.preset == preset
                    FilterChipItem(
                        label = preset.label,
                        selected = selected,
                        onClick = {
                            onCriteriaChange(
                                criteria.copy(
                                    preset = if (selected && preset != FilterPreset.ALL) FilterPreset.ALL else preset
                                )
                            )
                        },
                        testTag = "preset_${preset.name.lowercase()}"
                    )
                }
            }

            HorizontalDivider(thickness = 1.dp, color = DividerHairline)
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Minimal Dynamic Matchup Filter Card (wins/losses/draws/best/worst/pred %)
                item(key = "matchup_builder") {
                    DynamicMatchupCard(
                        teamA = criteria.teamA,
                        teamB = criteria.teamB,
                        editingSide = editingMatchupSide,
                        onSelectSide = { side ->
                            editingMatchupSide = if (editingMatchupSide == side) null else side
                        },
                        onTeamAChange = { onCriteriaChange(criteria.copy(teamA = it)) },
                        onTeamBChange = { onCriteriaChange(criteria.copy(teamB = it)) },
                        onClearMatchup = {
                            onCriteriaChange(
                                criteria.copy(
                                    teamA = TeamFilterRule(),
                                    teamB = TeamFilterRule()
                                )
                            )
                            editingMatchupSide = null
                        },
                        onCloseEditor = { editingMatchupSide = null }
                    )
                }

                // Minimal Team Prediction % quick filter card
                item(key = "prediction_percent_filter") {
                    PredictionPercentFilterCard(
                        minWinProb = criteria.minWinProb,
                        predSide = criteria.predSide,
                        onBucketChange = { bucket ->
                            val next = if (criteria.minWinProb == bucket && bucket != WinProbBucket.ANY) {
                                WinProbBucket.ANY
                            } else {
                                bucket
                            }
                            onCriteriaChange(criteria.copy(minWinProb = next))
                        },
                        onSideChange = { side ->
                            onCriteriaChange(criteria.copy(predSide = side))
                        }
                    )
                }

                // Collapsible secondary tune panel
                item(key = "tune_panel") {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showTunePanel,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        TuneFiltersCard(
                            criteria = criteria,
                            onCriteriaChange = onCriteriaChange,
                            onReset = {
                                onCriteriaChange(MatchFilterCriteria())
                                editingMatchupSide = null
                            }
                        )
                    }
                }

                // Sort row + Reset action
                item(key = "sort_row") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Sort",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        LazyRow(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(FilterSort.entries) { sort ->
                                val selected = criteria.sort == sort
                                Text(
                                    text = sort.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (selected) EmeraldDark else TextSecondary,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 12.sp
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) EmeraldSoft else SurfaceCard)
                                        .clickable { onCriteriaChange(criteria.copy(sort = sort)) }
                                        .padding(horizontal = 10.dp, vertical = 7.dp)
                                        .testTag("sort_${sort.name.lowercase()}")
                                )
                            }
                        }
                        if (criteria.hasAnyFilter) {
                            TextButton(
                                onClick = {
                                    onCriteriaChange(MatchFilterCriteria())
                                    editingMatchupSide = null
                                },
                                modifier = Modifier.testTag("filters_reset_button")
                            ) {
                                Text(
                                    text = "Reset",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = EmeraldDark,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }
                    }
                }

                if (results.isEmpty()) {
                    item(key = "empty") {
                        if (uiState.isLoading || uiState.isLoadingFilterDate) {
                            FiltersSkeletonContent()
                        } else {
                            EmptyFilterStateCard(
                                hasDynamicMatchup = criteria.hasMatchupFilter,
                                onReset = {
                                    onCriteriaChange(MatchFilterCriteria())
                                    editingMatchupSide = null
                                }
                            )
                        }
                    }
                } else {
                    items(
                        items = results,
                        key = { it.match.id }
                    ) { evaluatedMatch ->
                        FilteredMatchCard(
                            item = evaluatedMatch,
                            onClick = { onMatchClick(evaluatedMatch.match.id) }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun DynamicMatchupCard(
    teamA: TeamFilterRule,
    teamB: TeamFilterRule,
    editingSide: Int?,
    onSelectSide: (Int) -> Unit,
    onTeamAChange: (TeamFilterRule) -> Unit,
    onTeamBChange: (TeamFilterRule) -> Unit,
    onClearMatchup: () -> Unit,
    onCloseEditor: () -> Unit
) {
    val hasActive = teamA.isActive || teamB.isActive
    val activeRule = when (editingSide) {
        0 -> teamA
        1 -> teamB
        else -> null
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = BorderStroke(
            width = 1.dp,
            color = if (editingSide != null || hasActive) EmeraldPrimary.copy(alpha = 0.35f) else DividerHairline
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Matchup",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (hasActive) {
                        Text(
                            text = "Clear",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextMuted,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onClearMatchup)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("matchup_clear_button")
                        )
                    }
                    if (editingSide != null) {
                        Text(
                            text = "Done",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = EmeraldDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onCloseEditor)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("matchup_done_button")
                        )
                    }
                }
            }

            // Side-by-side Team A vs Team B selector pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MatchupSidePill(
                    label = teamA.chipLabel(),
                    active = teamA.isActive,
                    editing = editingSide == 0,
                    onClick = { onSelectSide(0) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("matchup_team_a_pill")
                )

                Text(
                    text = "vs",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = TextMuted,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                )

                MatchupSidePill(
                    label = teamB.chipLabel(),
                    active = teamB.isActive,
                    editing = editingSide == 1,
                    onClick = { onSelectSide(1) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("matchup_team_b_pill")
                )
            }

            // Inline editor for selected side
            AnimatedVisibility(
                visible = activeRule != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                val rule = activeRule ?: TeamFilterRule()
                val updateRule: (TeamFilterRule) -> Unit = { updated ->
                    if (editingSide == 0) onTeamAChange(updated) else onTeamBChange(updated)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(thickness = 1.dp, color = DividerHairline)

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(TeamConditionMode.entries) { mode ->
                            val isSelected = rule.mode == mode
                            FilterChipItem(
                                label = mode.label,
                                selected = isSelected,
                                onClick = {
                                    val defaultCount = when (mode) {
                                        TeamConditionMode.WINS -> 3
                                        TeamConditionMode.LOSSES -> 4
                                        TeamConditionMode.DRAWS -> 2
                                        else -> rule.count
                                    }
                                    val nextMatchType = when {
                                        mode == TeamConditionMode.PRED_PCT && rule.mode != TeamConditionMode.PRED_PCT -> CountMatchType.AT_LEAST
                                        mode != TeamConditionMode.PRED_PCT && rule.mode == TeamConditionMode.PRED_PCT -> CountMatchType.EXACT
                                        else -> rule.matchType
                                    }
                                    updateRule(
                                        rule.copy(
                                            mode = mode,
                                            count = if (rule.mode == mode) rule.count else defaultCount,
                                            matchType = nextMatchType
                                        )
                                    )
                                },
                                testTag = "matchup_mode_${mode.name.lowercase()}"
                            )
                        }
                    }

                    val isCountMode = rule.mode == TeamConditionMode.WINS ||
                        rule.mode == TeamConditionMode.LOSSES ||
                        rule.mode == TeamConditionMode.DRAWS
                    val isPredMode = rule.mode == TeamConditionMode.PRED_PCT

                    if (isCountMode || isPredMode) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceSubtle)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Comparator toggle: Exact/At least for counts, At least/At most for Pred %
                            Surface(
                                onClick = {
                                    val next = if (isPredMode) {
                                        if (rule.matchType == CountMatchType.AT_LEAST) {
                                            CountMatchType.AT_MOST
                                        } else {
                                            CountMatchType.AT_LEAST
                                        }
                                    } else {
                                        if (rule.matchType == CountMatchType.EXACT) {
                                            CountMatchType.AT_LEAST
                                        } else {
                                            CountMatchType.EXACT
                                        }
                                    }
                                    updateRule(rule.copy(matchType = next))
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceCard,
                                border = BorderStroke(1.dp, PillOutline),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("matchup_comparator_toggle")
                            ) {
                                Text(
                                    text = "${rule.matchType.label} (${rule.matchType.symbol})",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = TextPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }

                            // Dynamic stepper (0..5 for W/L/D, or 10%..95% in 5% steps for Pred %)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val canDecrement = if (isPredMode) rule.percent > 10 else rule.count > 0
                                val canIncrement = if (isPredMode) rule.percent < 95 else rule.count < 5

                                IconButton(
                                    onClick = {
                                        if (isPredMode && rule.percent > 10) {
                                            updateRule(rule.copy(percent = (rule.percent - 5).coerceAtLeast(10)))
                                        } else if (!isPredMode && rule.count > 0) {
                                            updateRule(rule.copy(count = rule.count - 1))
                                        }
                                    },
                                    enabled = canDecrement,
                                    modifier = Modifier.testTag("matchup_count_minus")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Remove,
                                        contentDescription = "Decrease value",
                                        tint = if (canDecrement) TextPrimary else TextMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Text(
                                    text = if (isPredMode) "${rule.percent}%" else "${rule.count}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = EmeraldDark,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.width(if (isPredMode) 42.dp else 24.dp)
                                )

                                IconButton(
                                    onClick = {
                                        if (isPredMode && rule.percent < 95) {
                                            updateRule(rule.copy(percent = (rule.percent + 5).coerceAtMost(95)))
                                        } else if (!isPredMode && rule.count < 5) {
                                            updateRule(rule.copy(count = rule.count + 1))
                                        }
                                    },
                                    enabled = canIncrement,
                                    modifier = Modifier.testTag("matchup_count_plus")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Increase value",
                                        tint = if (canIncrement) TextPrimary else TextMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Text(
                                text = if (isPredMode) "win prob" else "last 5",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PredictionPercentFilterCard(
    minWinProb: WinProbBucket,
    predSide: PredictionSide,
    onBucketChange: (WinProbBucket) -> Unit,
    onSideChange: (PredictionSide) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = BorderStroke(
            width = 1.dp,
            color = if (minWinProb != WinProbBucket.ANY) EmeraldPrimary.copy(alpha = 0.35f) else DividerHairline
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Prediction %",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                )
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.End)
                ) {
                    items(PredictionSide.entries) { side ->
                        val selected = predSide == side
                        Text(
                            text = side.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (selected) EmeraldDark else TextMuted,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 11.sp
                            ),
                            maxLines = 1,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) EmeraldSoft else SurfaceSubtle)
                                .clickable { onSideChange(side) }
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                                .testTag("pred_side_${side.name.lowercase()}")
                        )
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(WinProbBucket.entries) { bucket ->
                    FilterChipItem(
                        label = bucket.label,
                        selected = minWinProb == bucket,
                        onClick = { onBucketChange(bucket) },
                        testTag = "filter_prob_${bucket.name.lowercase()}"
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchupSidePill(
    label: String,
    active: Boolean,
    editing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        editing -> EmeraldSoft
        active -> EmeraldPrimary
        else -> PillBackground
    }
    val borderColor = when {
        editing -> EmeraldPrimary
        active -> EmeraldPrimary
        else -> PillOutline
    }
    val textColor = when {
        editing -> EmeraldDark
        active -> EmeraldOnPrimary
        else -> TextSecondary
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                color = textColor,
                fontWeight = if (active || editing) FontWeight.Bold else FontWeight.Medium,
                fontSize = 12.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun TuneFiltersCard(
    criteria: MatchFilterCriteria,
    onCriteriaChange: (MatchFilterCriteria) -> Unit,
    onReset: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, DividerHairline),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            FilterGroupRow(title = "Status") {
                StatusFilter.entries.forEach { option ->
                    FilterChipItem(
                        label = option.label,
                        selected = criteria.status == option,
                        onClick = { onCriteriaChange(criteria.copy(status = option)) },
                        testTag = "filter_status_${option.name.lowercase()}"
                    )
                }
            }
            HorizontalDivider(thickness = 1.dp, color = DividerHairline)

            FilterGroupRow(title = "H2H") {
                H2hBucket.entries.forEach { option ->
                    FilterChipItem(
                        label = option.label,
                        selected = criteria.h2h == option,
                        onClick = { onCriteriaChange(criteria.copy(h2h = option)) },
                        testTag = "filter_h2h_${option.name.lowercase()}"
                    )
                }
            }
            HorizontalDivider(thickness = 1.dp, color = DividerHairline)

            FilterGroupRow(title = "Elo gap") {
                EloGapBucket.entries.forEach { option ->
                    FilterChipItem(
                        label = option.label,
                        selected = criteria.eloGap == option,
                        onClick = { onCriteriaChange(criteria.copy(eloGap = option)) },
                        testTag = "filter_elo_${option.name.lowercase()}"
                    )
                }
            }

            if (criteria.hasAnyFilter) {
                HorizontalDivider(thickness = 1.dp, color = DividerHairline)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onReset)
                        .padding(vertical = 12.dp)
                        .testTag("custom_filters_clear_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Clear all filters",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = EmeraldDark,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterGroupRow(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                color = TextSecondary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp
            )
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    content()
                }
            }
        }
    }
}

@Composable
private fun FilterChipItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) EmeraldPrimary else PillBackground,
        border = if (selected) null else BorderStroke(1.dp, PillOutline),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                color = if (selected) EmeraldOnPrimary else TextSecondary,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 12.sp
            ),
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun FilteredMatchCard(
    item: EvaluatedMatch,
    onClick: () -> Unit
) {
    val match = item.match
    val statusText = when (match.status) {
        MatchStatus.LIVE -> "LIVE ${match.liveMinute}'"
        MatchStatus.FINISHED -> "FT"
        MatchStatus.UPCOMING -> match.dateShort
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, DividerHairline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("filtered_match_${match.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top micro row: league + status
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LeagueBadge(leagueId = match.leagueId, size = 18.dp, logoUrl = match.leagueLogoUrl)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = match.leagueId.shortName,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (match.status == MatchStatus.LIVE) EmeraldPrimary else TextMuted,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    )
                )
            }

            // Main teams + score/time row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TeamCrestBadge(team = match.homeTeam, size = 26.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = match.homeTeam.shortName,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 10.dp)
                ) {
                    if (match.status == MatchStatus.UPCOMING) {
                        Text(
                            text = match.kickoffTime,
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        )
                    } else {
                        Text(
                            text = "${match.homeScore ?: 0} - ${match.awayScore ?: 0}",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = if (match.status == MatchStatus.LIVE) EmeraldPrimary else TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = match.awayTeam.shortName,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    TeamCrestBadge(team = match.awayTeam, size = 26.dp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(thickness = 1.dp, color = DividerHairline)

            // Bottom insight strip: form dots + W-L counts + concise metrics
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceSubtle)
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MiniFormDots(results = item.homeForm.results)
                        Text(
                            text = "${item.homeForm.wins}W-${item.homeForm.losses}L",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextMuted,
                                fontSize = 10.sp,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }

                    item.formBadgeText?.let { badge ->
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (item.formBadgeIsNegative) TrendDown else EmeraldDark,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .padding(horizontal = 6.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${item.awayForm.wins}W-${item.awayForm.losses}L",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextMuted,
                                fontSize = 10.sp,
                                fontFeatureSettings = "tnum"
                            )
                        )
                        MiniFormDots(results = item.awayForm.results)
                    }
                }

                Text(
                    text = "Pred ${item.homePredProb}%–${item.drawPredProb}%–${item.awayPredProb}%  •  BTTS ${item.bttsYesProb}%  •  O2.5 ${item.over25Pct}%",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextSecondary,
                        fontSize = 10.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun MiniFormDots(results: List<String>) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        results.takeLast(5).forEach { result ->
            val dotColor = when (result.uppercase()) {
                "W" -> EmeraldPrimary
                "L" -> TrendDown
                else -> TextMuted
            }
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
    }
}

@Composable
private fun EmptyFilterStateCard(
    hasDynamicMatchup: Boolean,
    onReset: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, DividerHairline),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(30.dp)
            )
            Text(
                text = "No matches match these filters.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = TextSecondary,
                    fontSize = 13.sp
                ),
                textAlign = TextAlign.Center
            )
            if (hasDynamicMatchup) {
                Text(
                    text = "Try switching Exact (=) to At least (≥) or adjusting win/loss counts.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextMuted,
                        fontSize = 12.sp
                    ),
                    textAlign = TextAlign.Center
                )
            }
            Surface(
                onClick = onReset,
                shape = RoundedCornerShape(18.dp),
                color = EmeraldSoft,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("empty_reset_filters_button")
            ) {
                Text(
                    text = "Reset filters",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = EmeraldDark,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                )
            }
        }
    }
}
