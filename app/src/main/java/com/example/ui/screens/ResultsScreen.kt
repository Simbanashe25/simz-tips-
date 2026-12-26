package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LeagueId
import com.example.data.LeagueSummary
import com.example.ui.PitchPulseUiState
import com.example.ui.components.DateStripBar
import com.example.ui.components.GreenActionLink
import com.example.ui.components.LeagueBadge
import com.example.ui.components.MatchRow
import com.example.ui.components.ResultsSkeletonContent
import com.example.ui.components.formatSelectedDateTitle
import com.example.ui.theme.DividerHairline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.PillOutline
import com.example.ui.theme.SurfaceCanvas
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Primary "Today" / Results feed:
 * - DateStripBar for navigating Yesterday, Today, Tomorrow, and future/past days
 * - Real league logos across league chips & section headers
 * - Tapping any league opens that league's full matches screen
 * - Shows strictly the selected day's games on the Results feed
 */
@Composable
fun ResultsScreen(
    uiState: PitchPulseUiState,
    onMatchClick: (String) -> Unit,
    onOpenTable: (LeagueId) -> Unit,
    onOpenLeague: (LeagueId, String?, String?, String?) -> Unit,
    onSearchToggle: (Boolean) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onDateSelected: (String) -> Unit,
    onRefresh: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Group strictly the selected day's matches by unique league identity & tourLabel
    val sections = uiState.filteredDayMatches
        .groupBy { Triple(it.leagueId, it.remoteLeagueId ?: it.leagueName.lowercase(), it.tourLabel) }

    val leagueChips = uiState.remoteLeagues.ifEmpty {
        LeagueId.entries.filter { it != LeagueId.OTHER }.map { LeagueSummary(leagueId = it) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceCanvas)
    ) {
        // Top bar with refresh and search actions
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceCard)
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onRefresh,
                        enabled = !uiState.isLoading,
                        modifier = Modifier.testTag("results_refresh_button")
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                color = EmeraldPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier
                                    .size(18.dp)
                                    .testTag("results_loading_indicator")
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Refresh live scores",
                                tint = TextPrimary,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = { onSearchToggle(!uiState.isSearchActive) },
                        modifier = Modifier.testTag("results_search_button")
                    ) {
                        Icon(
                            imageVector = if (uiState.isSearchActive) Icons.Rounded.Close else Icons.Rounded.Search,
                            contentDescription = if (uiState.isSearchActive) "Close search" else "Search matches",
                            tint = TextPrimary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = uiState.isSearchActive) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = "Search clubs or leagues...",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = PillOutline,
                        focusedContainerColor = SurfaceCanvas,
                        unfocusedContainerColor = SurfaceCanvas
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("results_search_input")
                )
            }

            // Flashscore-style horizontal scrollable date selector
            DateStripBar(
                selectedDate = uiState.selectedDate,
                onDateSelected = onDateSelected
            )

            // Horizontal leagues bar with real league logos — tapping opens that league's matches
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item(key = "league_chip_all") {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(34.dp)
                            .clip(RoundedCornerShape(17.dp))
                            .background(EmeraldSoft)
                            .clickable { onRefresh() }
                            .testTag("league_chip_all")
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "All",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = EmeraldDark,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                items(
                    items = leagueChips,
                    key = { "chip_${it.leagueId.name}_${it.remoteId ?: it.name}" }
                ) { league ->
                    LeagueShortcutChip(
                        league = league,
                        onClick = {
                            onOpenLeague(
                                league.leagueId,
                                league.remoteId,
                                league.name,
                                league.logoUrl
                            )
                        }
                    )
                }
            }

            HorizontalDivider(thickness = 1.dp, color = DividerHairline)
        }

        // Compact status strip when awaiting PITCHAPI_API_KEY or after a fetch error
        val noticeText = when (val s = uiState.dataSourceStatus) {
            is com.example.data.DataSourceStatus.MissingApiKey ->
                "Preview mode — add PITCHAPI_API_KEY in Secrets for live matches."
            is com.example.data.DataSourceStatus.FallbackMock ->
                "Offline preview (${s.reason})"
            else -> null
        }
        if (noticeText != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EmeraldSoft)
                    .clickable(onClick = onRefresh)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = noticeText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Retry",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = EmeraldDark,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            if (sections.isEmpty()) {
                if (uiState.isLoading) {
                    item(key = "results_skeleton_item") {
                        ResultsSkeletonContent()
                    }
                } else {
                    item(key = "results_empty_day") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 64.dp, horizontal = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = TextMuted,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = if (uiState.searchQuery.isNotBlank()) {
                                        "No matches found"
                                    } else {
                                        "No games scheduled for ${formatSelectedDateTitle(uiState.selectedDate)}"
                                    },
                                    style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (uiState.searchQuery.isNotBlank()) {
                                        "Try clearing your search or picking another day."
                                    } else {
                                        "Pick another day above or tap a league to browse all fixtures."
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                                )
                            }
                        }
                    }
                }
            } else {
                sections.entries.forEachIndexed { sectionIndex, (key, groupMatches) ->
                    val (leagueId, remoteOrName, tourLabel) = key
                    val firstMatch = groupMatches.first()

                    item(key = "header_${leagueId.name}_${remoteOrName}_$sectionIndex") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 10.dp, end = 10.dp, top = if (sectionIndex == 0) 8.dp else 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onOpenLeague(
                                            leagueId,
                                            firstMatch.remoteLeagueId,
                                            firstMatch.leagueName,
                                            firstMatch.leagueLogoUrl
                                        )
                                    }
                                    .testTag("open_league_${leagueId.name}_$sectionIndex")
                                    .padding(horizontal = 6.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LeagueBadge(
                                    leagueId = leagueId,
                                    size = 22.dp,
                                    logoUrl = firstMatch.leagueLogoUrl
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = tourLabel,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = TextPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.5.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "Open ${firstMatch.leagueName} matches",
                                    tint = TextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            if (leagueId != LeagueId.OTHER) {
                                GreenActionLink(
                                    text = "Full table",
                                    onClick = { onOpenTable(leagueId) },
                                    modifier = Modifier.testTag("open_table_${leagueId.name}_$sectionIndex")
                                )
                            }
                        }
                    }

                    itemsIndexed(
                        items = groupMatches,
                        key = { _, m -> "row_${m.id}" }
                    ) { index, match ->
                        MatchRow(
                            match = match,
                            showBottomDivider = index < groupMatches.lastIndex,
                            onClick = { onMatchClick(match.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LeagueShortcutChip(
    league: LeagueSummary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(34.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(SurfaceCanvas)
            .clickable(onClick = onClick)
            .testTag("league_chip_${league.leagueId.name}_${league.remoteId ?: league.shortName}")
            .padding(start = 8.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LeagueBadge(
            leagueId = league.leagueId,
            size = 18.dp,
            logoUrl = league.logoUrl
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = league.shortName,
            style = MaterialTheme.typography.labelLarge.copy(
                color = TextSecondary,
                fontWeight = FontWeight.Medium
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
