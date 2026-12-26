package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LeagueId
import com.example.data.RankTrend
import com.example.data.StandingRow
import com.example.data.TableFilter
import com.example.ui.components.GreenActionLink
import com.example.ui.components.LeagueBadge
import com.example.ui.components.LeagueTableSkeletonRows
import com.example.ui.components.TeamCrestBadge
import com.example.ui.theme.DividerHairline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldOnPrimary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.SurfaceCanvas
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrendDown
import com.example.ui.theme.TrendFlat
import com.example.ui.theme.TrendUp

/**
 * Standings screen faithfully mirroring Screenshot 3 (Barclays Premier League Table).
 */
@Composable
fun LeagueTableScreen(
    leagueId: LeagueId,
    activeFilter: TableFilter,
    standings: List<StandingRow>,
    favoriteTeamIds: Set<String>,
    onBack: () -> Unit,
    onLeagueSelect: (LeagueId) -> Unit,
    onFilterSelect: (TableFilter) -> Unit,
    onToggleFavoriteTeam: (String) -> Unit,
    isLoading: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceCanvas)
    ) {
        // White Top Bar matching Screenshot 3
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceCard)
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("table_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    LeagueBadge(leagueId = leagueId, size = 22.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = leagueId.displayName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        ),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = {
                        val next = TableFilter.entries[(activeFilter.ordinal + 1) % TableFilter.entries.size]
                        onFilterSelect(next)
                    },
                    modifier = Modifier.testTag("table_cycle_filter_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Sort,
                        contentDescription = "Cycle table view",
                        tint = TextPrimary
                    )
                }
                IconButton(
                    onClick = {
                        val nextLeague = LeagueId.entries[(leagueId.ordinal + 1) % LeagueId.entries.size]
                        onLeagueSelect(nextLeague)
                    },
                    modifier = Modifier.testTag("table_cycle_league_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = "Switch league",
                        tint = TextPrimary
                    )
                }
            }

            // League selector pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LeagueId.entries.filter { it != LeagueId.OTHER }.forEach { l ->
                    val selected = l == leagueId
                    Row(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(RoundedCornerShape(17.dp))
                            .background(if (selected) EmeraldSoft else SurfaceCanvas)
                            .clickable { onLeagueSelect(l) }
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LeagueBadge(leagueId = l, size = 16.dp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = l.shortName,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (selected) EmeraldDark else TextSecondary,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = DividerHairline)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            item(key = "table_title_row") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 10.dp, top = 12.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (activeFilter == TableFilter.FULL) "Table" else "Table • ${activeFilter.label}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        )
                    )
                    GreenActionLink(
                        text = if (activeFilter == TableFilter.FORM) "Full table" else "Form view",
                        onClick = {
                            onFilterSelect(
                                if (activeFilter == TableFilter.FORM) TableFilter.FULL else TableFilter.FORM
                            )
                        }
                    )
                }
            }

            // Column headers row (Screenshot 3: Nº | Team | M | W/D/L | GD | Pts)
            item(key = "table_columns") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceCard)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Nº",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.width(44.dp)
                        )
                        Text(
                            text = "Team",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        if (activeFilter == TableFilter.FORM) {
                            Text(
                                text = "Last 5",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(106.dp)
                            )
                            Text(
                                text = "Pts",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                ),
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(34.dp)
                            )
                        } else {
                            Text(
                                text = "M",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(28.dp)
                            )
                            Text(
                                text = "W/D/L",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(56.dp)
                            )
                            Text(
                                text = "GD",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                ),
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(38.dp)
                            )
                            Text(
                                text = "Pts",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                ),
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(34.dp)
                            )
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = DividerHairline)
                }
            }

            if (standings.isEmpty()) {
                item(key = "table_empty_or_skeleton") {
                    if (isLoading) {
                        LeagueTableSkeletonRows()
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SurfaceCard)
                                .padding(horizontal = 24.dp, vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No table data available for this league yet.",
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(standings, key = { _, row -> "${leagueId.name}_${row.team.id}" }) { index, row ->
                    val isFav = row.team.id in favoriteTeamIds
                    val displayPos = index + 1
                    StandingTableRow(
                        rank = displayPos,
                        row = row,
                        activeFilter = activeFilter,
                        isFavorite = isFav,
                        onClick = { onToggleFavoriteTeam(row.team.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StandingTableRow(
    rank: Int,
    row: StandingRow,
    activeFilter: TableFilter,
    isFavorite: Boolean,
    onClick: () -> Unit
) {
    val gdFormatted = when {
        row.goalDifference > 0 -> "+${row.goalDifference}"
        else -> "${row.goalDifference}"
    }
    val recordText = when (activeFilter) {
        TableFilter.HOME -> row.homeRecord
        TableFilter.AWAY -> row.awayRecord
        else -> "${row.won}/${row.drawn}/${row.lost}"
    }
    val ptsValue = when (activeFilter) {
        TableFilter.HOME -> row.homePoints
        TableFilter.AWAY -> row.awayPoints
        else -> row.points
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isFavorite) EmeraldSoft.copy(alpha = 0.45f) else SurfaceCard)
            .clickable(onClick = onClick)
            .testTag("table_row_${row.team.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Trend chevron + rank number (Screenshot 3)
            Row(
                modifier = Modifier.width(44.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                when (row.trend) {
                    RankTrend.UP -> Icon(
                        imageVector = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = "Rank up",
                        tint = TrendUp,
                        modifier = Modifier.size(16.dp)
                    )
                    RankTrend.DOWN -> Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Rank down",
                        tint = TrendDown,
                        modifier = Modifier.size(16.dp)
                    )
                    RankTrend.FLAT -> Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Rank unchanged",
                        tint = TrendFlat,
                        modifier = Modifier.size(12.dp)
                    )
                }
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "$rank",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextSecondary,
                        fontWeight = FontWeight.Medium,
                        fontFeatureSettings = "tnum"
                    )
                )
            }

            // Team crest + name
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TeamCrestBadge(team = row.team, size = 26.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = row.team.shortName,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = if (isFavorite) TextPrimary else TextSecondary,
                        fontWeight = if (isFavorite) FontWeight.Bold else FontWeight.Medium
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (activeFilter == TableFilter.FORM) {
                Row(
                    modifier = Modifier.width(106.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
                ) {
                    row.form.forEach { result ->
                        val bg = when (result) {
                            "W" -> EmeraldPrimary
                            "D" -> TextMuted
                            else -> TrendDown
                        }
                        Box(
                            modifier = Modifier
                                .size(17.dp)
                                .clip(CircleShape)
                                .background(bg),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = result,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (result == "W") EmeraldOnPrimary else Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
                Text(
                    text = "$ptsValue",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(34.dp)
                )
            } else {
                Text(
                    text = "${row.played}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextSecondary,
                        fontFeatureSettings = "tnum"
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(28.dp)
                )
                Text(
                    text = recordText,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextSecondary,
                        fontSize = 13.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(56.dp)
                )
                Text(
                    text = gdFormatted,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextSecondary,
                        fontFeatureSettings = "tnum"
                    ),
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(38.dp)
                )
                Text(
                    text = "$ptsValue",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(34.dp)
                )
            }
        }
        HorizontalDivider(thickness = 1.dp, color = DividerHairline)
    }
}
