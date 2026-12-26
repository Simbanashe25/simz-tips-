package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Sports
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LineupPlayer
import com.example.data.Match
import com.example.data.MatchH2hSummary
import com.example.data.MatchLineups
import com.example.data.MatchMetaInfo
import com.example.data.RankTrend
import com.example.data.StandingRow
import com.example.data.TeamFormSummary
import com.example.ui.theme.DividerHairline
import com.example.ui.theme.EmeraldOnPrimary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.PillBackground
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrendDown
import com.example.ui.theme.TrendFlat
import com.example.ui.theme.TrendUp

@Composable
fun RecentFormCard(
    homeForm: TeamFormSummary,
    awayForm: TeamFormSummary,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            TeamFormRow(summary = homeForm)
            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(thickness = 1.dp, color = DividerHairline)
            Spacer(modifier = Modifier.height(14.dp))
            TeamFormRow(summary = awayForm)
            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(thickness = 1.dp, color = DividerHairline)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FormAvgBlock(
                    label = "Goals Scored",
                    homeVal = "%.1f".format(homeForm.goalsScoredAvg),
                    awayVal = "%.1f".format(awayForm.goalsScoredAvg)
                )
                FormAvgBlock(
                    label = "Goals Allowed",
                    homeVal = "%.1f".format(homeForm.goalsConcededAvg),
                    awayVal = "%.1f".format(awayForm.goalsConcededAvg)
                )
            }
        }
    }
}

@Composable
private fun TeamFormRow(summary: TeamFormSummary) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TeamCrestBadge(team = summary.team, size = 26.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = summary.team.shortName,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = if (summary.results.isEmpty()) "No recent games yet"
                        else "${summary.wins}W  ${summary.draws}D  ${summary.losses}L  •  ${summary.pointsLast5} pts",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                summary.results.forEachIndexed { idx, res ->
                    val bg = when (res) {
                        "W" -> EmeraldPrimary
                        "D" -> TextMuted
                        else -> TrendDown
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(bg),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = res,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (res == "W") EmeraldOnPrimary else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = summary.recentScores.getOrElse(idx) { "" },
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextMuted,
                                fontSize = 9.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FormAvgBlock(label: String, homeVal: String, awayVal: String) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = homeVal,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = EmeraldPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "  vs  ",
                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
            )
            Text(
                text = awayVal,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
fun MiniLeagueTableCard(
    match: Match,
    rows: List<StandingRow>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Nº",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.width(40.dp)
                )
                Text(
                    text = "Team",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "M",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(26.dp)
                )
                Text(
                    text = "GD",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(36.dp)
                )
                Text(
                    text = "Pts",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(34.dp)
                )
            }
            HorizontalDivider(thickness = 1.dp, color = DividerHairline)

            rows.forEachIndexed { idx, row ->
                val isMatchTeam = row.team.id == match.homeTeam.id ||
                    row.team.id == match.awayTeam.id ||
                    row.team.name.equals(match.homeTeam.name, true) ||
                    row.team.name.equals(match.awayTeam.name, true)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isMatchTeam) EmeraldSoft.copy(alpha = 0.65f) else SurfaceCard)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.width(40.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        when (row.trend) {
                            RankTrend.UP -> Icon(
                                imageVector = Icons.Rounded.KeyboardArrowUp,
                                contentDescription = null,
                                tint = TrendUp,
                                modifier = Modifier.size(14.dp)
                            )
                            RankTrend.DOWN -> Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = null,
                                tint = TrendDown,
                                modifier = Modifier.size(14.dp)
                            )
                            RankTrend.FLAT -> Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = null,
                                tint = TrendFlat,
                                modifier = Modifier.size(10.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "${row.position}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = if (isMatchTeam) TextPrimary else TextSecondary,
                                fontWeight = if (isMatchTeam) FontWeight.Bold else FontWeight.Medium,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TeamCrestBadge(team = row.team, size = 22.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = row.team.shortName,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = if (isMatchTeam) TextPrimary else TextSecondary,
                                fontWeight = if (isMatchTeam) FontWeight.Bold else FontWeight.Medium
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = "${row.played}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSecondary,
                            fontFeatureSettings = "tnum"
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(26.dp)
                    )
                    Text(
                        text = if (row.goalDifference > 0) "+${row.goalDifference}" else "${row.goalDifference}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSecondary,
                            fontFeatureSettings = "tnum"
                        ),
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(36.dp)
                    )
                    Text(
                        text = "${row.points}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(34.dp)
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
fun HeadToHeadCard(
    match: Match,
    h2h: MatchH2hSummary,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            val totalSummary = h2h.homeWins + h2h.draws + h2h.awayWins
            if (h2h.meetings.isEmpty() && totalSummary == 0) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "No past meetings recorded yet.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                        textAlign = TextAlign.Center
                    )
                    if (onRetry != null) {
                        androidx.compose.material3.TextButton(onClick = onRetry) {
                            Text(
                                text = "Refresh H2H",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = EmeraldPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }
                return@Column
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                H2hCounter(value = "${h2h.homeWins}", label = "${match.homeTeam.shortName} Wins", color = EmeraldPrimary)
                H2hCounter(value = "${h2h.draws}", label = "Draws", color = TextMuted)
                H2hCounter(value = "${h2h.awayWins}", label = "${match.awayTeam.shortName} Wins", color = match.awayTeam.primaryColor)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                if (h2h.homeWins > 0) {
                    Box(
                        modifier = Modifier
                            .weight(h2h.homeWins.toFloat())
                            .height(8.dp)
                            .background(EmeraldPrimary)
                    )
                }
                if (h2h.draws > 0) {
                    Box(
                        modifier = Modifier
                            .weight(h2h.draws.toFloat())
                            .height(8.dp)
                            .background(TextMuted.copy(alpha = 0.5f))
                    )
                }
                if (h2h.awayWins > 0) {
                    Box(
                        modifier = Modifier
                            .weight(h2h.awayWins.toFloat())
                            .height(8.dp)
                            .background(match.awayTeam.primaryColor)
                    )
                }
            }
            if (h2h.meetings.isEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Summary across $totalSummary past meetings.",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(thickness = 1.dp, color = DividerHairline)
            }

            h2h.meetings.forEachIndexed { idx, meeting ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.width(66.dp)) {
                        Text(
                            text = meeting.dateLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                        )
                        Text(
                            text = meeting.competition,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                        )
                    }
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = meeting.homeTeam.shortName,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextPrimary,
                                fontWeight = if (meeting.homeScore > meeting.awayScore) FontWeight.Bold else FontWeight.Normal
                            ),
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        TeamCrestBadge(team = meeting.homeTeam, size = 20.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(PillBackground)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "${meeting.homeScore} : ${meeting.awayScore}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        TeamCrestBadge(team = meeting.awayTeam, size = 20.dp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = meeting.awayTeam.shortName,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextPrimary,
                                fontWeight = if (meeting.awayScore > meeting.homeScore) FontWeight.Bold else FontWeight.Normal
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                if (idx < h2h.meetings.lastIndex) {
                    HorizontalDivider(thickness = 1.dp, color = DividerHairline)
                }
            }
        }
    }
}

@Composable
private fun H2hCounter(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(
                color = color,
                fontWeight = FontWeight.ExtraBold
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
        )
    }
}

@Composable
fun LineupsCard(
    match: Match,
    lineups: MatchLineups,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (lineups.homePlayers.isEmpty() && lineups.awayPlayers.isEmpty()) {
                Text(
                    text = "Lineups not published yet.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                )
                return@Column
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TeamCrestBadge(team = match.homeTeam, size = 22.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = lineups.homeFormation,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Text(
                    text = "Formation",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = lineups.awayFormation,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    TeamCrestBadge(team = match.awayTeam, size = 22.dp)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Clean miniature football pitch graphic drawn via Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF199E76))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val line = Color.White.copy(alpha = 0.42f)
                    val sw = 1.6.dp.toPx()

                    drawRect(line, Offset(6f, 6f), Size(w - 12f, h - 12f), style = Stroke(sw))
                    drawLine(line, Offset(w / 2f, 6f), Offset(w / 2f, h - 6f), sw)
                    drawCircle(line, radius = h * 0.17f, center = Offset(w / 2f, h / 2f), style = Stroke(sw))
                    // Penalty boxes
                    drawRect(line, Offset(6f, h * 0.24f), Size(w * 0.14f, h * 0.52f), style = Stroke(sw))
                    drawRect(line, Offset(w - w * 0.14f - 6f, h * 0.24f), Size(w * 0.14f, h * 0.52f), style = Stroke(sw))

                    // Home 4-3-3 positional markers
                    val homeCoords = listOf(
                        0.09f to 0.50f,
                        0.22f to 0.18f, 0.20f to 0.39f, 0.20f to 0.61f, 0.22f to 0.82f,
                        0.33f to 0.26f, 0.32f to 0.50f, 0.33f to 0.74f,
                        0.43f to 0.22f, 0.44f to 0.50f, 0.43f to 0.78f
                    )
                    homeCoords.forEach { (fx, fy) ->
                        drawCircle(Color.White, 6.5.dp.toPx(), Offset(w * fx, h * fy))
                        drawCircle(match.homeTeam.primaryColor, 4.8.dp.toPx(), Offset(w * fx, h * fy))
                    }

                    // Away 4-2-3-1 positional markers
                    val awayCoords = listOf(
                        0.91f to 0.50f,
                        0.78f to 0.18f, 0.80f to 0.39f, 0.80f to 0.61f, 0.78f to 0.82f,
                        0.69f to 0.36f, 0.69f to 0.64f,
                        0.61f to 0.22f, 0.60f to 0.50f, 0.61f to 0.78f,
                        0.54f to 0.50f
                    )
                    awayCoords.forEach { (fx, fy) ->
                        drawCircle(Color.White, 6.5.dp.toPx(), Offset(w * fx, h * fy))
                        drawCircle(match.awayTeam.primaryColor, 4.8.dp.toPx(), Offset(w * fx, h * fy))
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = match.homeTeam.shortName,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    lineups.homePlayers.forEach { p ->
                        LineupPlayerRow(player = p, isHome = true)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = match.awayTeam.shortName,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        ),
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    lineups.awayPlayers.forEach { p ->
                        LineupPlayerRow(player = p, isHome = false)
                    }
                }
            }
        }
    }
}

@Composable
private fun LineupPlayerRow(player: LineupPlayer, isHome: Boolean) {
    val ratingBg = if (player.rating >= 7.8f) EmeraldSoft else PillBackground
    val ratingFg = if (player.rating >= 7.8f) EmeraldPrimary else TextSecondary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (isHome) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Text(
                    text = "${player.number}",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted),
                    modifier = Modifier.width(20.dp)
                )
                Text(
                    text = player.name,
                    style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(ratingBg)
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "%.1f".format(player.rating),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = ratingFg,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(ratingBg)
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "%.1f".format(player.rating),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = ratingFg,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = player.name,
                    style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${player.number}",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted),
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(20.dp)
                )
            }
        }
    }
}

@Composable
fun MatchInfoCard(
    info: MatchMetaInfo,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            InfoRow(icon = Icons.Rounded.EmojiEvents, label = "Competition", value = info.competition)
            HorizontalDivider(thickness = 1.dp, color = DividerHairline)
            InfoRow(icon = Icons.Rounded.CalendarMonth, label = "Kickoff", value = info.dateTime)
            HorizontalDivider(thickness = 1.dp, color = DividerHairline)
            InfoRow(icon = Icons.Rounded.LocationOn, label = "Stadium", value = info.stadium)
            HorizontalDivider(thickness = 1.dp, color = DividerHairline)
            InfoRow(icon = Icons.Rounded.Sports, label = "Referee", value = info.referee)
            HorizontalDivider(thickness = 1.dp, color = DividerHairline)
            InfoRow(icon = Icons.Rounded.Groups, label = "Attendance", value = info.attendance)
            HorizontalDivider(thickness = 1.dp, color = DividerHairline)
            InfoRow(icon = Icons.Rounded.Cloud, label = "Weather", value = info.weather)
        }
    }
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = EmeraldPrimary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
            modifier = Modifier.width(92.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}
