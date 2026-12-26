package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LeagueId
import com.example.data.LeagueSummary
import com.example.data.Match
import com.example.data.MatchStatus
import com.example.ui.components.GreenActionLink
import com.example.ui.components.LeagueBadge
import com.example.ui.components.MatchRow
import com.example.ui.components.ResultsSkeletonContent
import com.example.ui.theme.DividerHairline
import com.example.ui.theme.EmeraldOnPrimary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.PillBackground
import com.example.ui.theme.PillOutline
import com.example.ui.theme.SurfaceCanvas
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private enum class LeagueMatchFilter(val label: String) {
    ALL("All"),
    LIVE("Live"),
    UPCOMING("Fixtures"),
    FINISHED("Results")
}

@Composable
fun LeagueMatchesScreen(
    leagueTarget: LeagueSummary,
    matches: List<Match>,
    isLoading: Boolean,
    onBack: () -> Unit,
    onMatchClick: (String) -> Unit,
    onOpenTable: (LeagueId) -> Unit,
    modifier: Modifier = Modifier
) {
    var filter by remember(leagueTarget.remoteId, leagueTarget.name) { mutableStateOf(LeagueMatchFilter.ALL) }

    val filteredMatches = remember(matches, filter) {
        val base = when (filter) {
            LeagueMatchFilter.ALL -> matches
            LeagueMatchFilter.LIVE -> matches.filter { it.status == MatchStatus.LIVE }
            LeagueMatchFilter.UPCOMING -> matches.filter { it.status == MatchStatus.UPCOMING }
            LeagueMatchFilter.FINISHED -> matches.filter { it.status == MatchStatus.FINISHED }
        }
        base.sortedWith(
            compareBy<Match>(
                {
                    when (it.status) {
                        MatchStatus.LIVE -> 0
                        MatchStatus.UPCOMING -> 1
                        MatchStatus.FINISHED -> 2
                    }
                },
                { if (it.status == MatchStatus.FINISHED) -it.kickoffEpochMillis else it.kickoffEpochMillis }
            )
        )
    }

    val grouped = remember(filteredMatches) {
        filteredMatches.groupBy { it.dateGroupLabel to it.tourLabel }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceCanvas)
    ) {
        // White top bar with real league logo + name + Table link
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceCard)
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("league_matches_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to results",
                        tint = TextPrimary
                    )
                }

                LeagueBadge(
                    leagueId = leagueTarget.leagueId,
                    size = 28.dp,
                    logoUrl = leagueTarget.logoUrl
                )
                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = leagueTarget.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${leagueTarget.country} • ${matches.size} ${if (matches.size == 1) "match" else "matches"}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextMuted,
                            fontSize = 11.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (isLoading) {
                    CircularProgressIndicator(
                        color = EmeraldPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(16.dp)
                            .testTag("league_matches_loading_indicator")
                    )
                }

                if (leagueTarget.leagueId != LeagueId.OTHER) {
                    GreenActionLink(
                        text = "Table",
                        onClick = { onOpenTable(leagueTarget.leagueId) },
                        modifier = Modifier.testTag("league_matches_table_button")
                    )
                }
            }

            // Status filter chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(LeagueMatchFilter.entries) { option ->
                    val selected = filter == option
                    Surface(
                        onClick = { filter = option },
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) EmeraldPrimary else PillBackground,
                        border = if (selected) null else BorderStroke(1.dp, PillOutline),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("league_filter_${option.name.lowercase()}")
                    ) {
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (selected) EmeraldOnPrimary else TextSecondary,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = DividerHairline)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            if (grouped.isEmpty()) {
                if (isLoading) {
                    item(key = "league_matches_skeleton") {
                        ResultsSkeletonContent()
                    }
                } else {
                    item(key = "league_matches_empty") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 64.dp, horizontal = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Rounded.SportsSoccer,
                                    contentDescription = null,
                                    tint = TextMuted,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "No matches found",
                                    style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Try switching between Fixtures, Results, or All.",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                                )
                            }
                        }
                    }
                }
            } else {
                grouped.entries.forEachIndexed { idx, (key, groupMatches) ->
                    val (dateLabel, tourLabel) = key
                    item(key = "lm_header_${idx}_${dateLabel}_$tourLabel") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, top = if (idx == 0) 14.dp else 18.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            )
                            Text(
                                text = tourLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextMuted,
                                    fontSize = 11.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    itemsIndexed(
                        items = groupMatches,
                        key = { _, m -> "lm_row_${m.id}" }
                    ) { rowIdx, match ->
                        MatchRow(
                            match = match,
                            showBottomDivider = rowIdx < groupMatches.lastIndex,
                            onClick = { onMatchClick(match.id) }
                        )
                    }
                }
            }
        }
    }
}
