package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Match
import com.example.data.MatchStatus
import com.example.ui.theme.DividerHairline
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.PillBackground
import com.example.ui.theme.PillOutline
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Clean horizontal match row matching the Results feed screenshot:
 * Home Team  [Crest]  [ Score / Live Arc / Time Pill ]  [Crest]  Away Team
 */
@Composable
fun MatchRow(
    match: Match,
    showBottomDivider: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLive = match.status == MatchStatus.LIVE
    val nameWeight = if (isLive) FontWeight.Bold else FontWeight.Medium
    val nameColor = if (isLive) TextPrimary else TextSecondary

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(SurfaceCard)
            .clickable(onClick = onClick)
            .testTag("match_row_${match.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = match.homeTeam.name,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = nameWeight,
                    color = nameColor
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(12.dp))
            TeamCrestBadge(team = match.homeTeam, size = 28.dp)
            Spacer(modifier = Modifier.width(12.dp))

            when (match.status) {
                MatchStatus.LIVE -> LiveScorePill(
                    homeScore = match.homeScore ?: 0,
                    awayScore = match.awayScore ?: 0,
                    minute = match.liveMinute
                )
                MatchStatus.FINISHED -> FinishedScorePill(
                    homeScore = match.homeScore ?: 0,
                    awayScore = match.awayScore ?: 0
                )
                MatchStatus.UPCOMING -> UpcomingTimePill(
                    kickoffTime = match.kickoffTime
                )
            }

            Spacer(modifier = Modifier.width(12.dp))
            TeamCrestBadge(team = match.awayTeam, size = 28.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = match.awayTeam.name,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = nameWeight,
                    color = nameColor
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Start,
                modifier = Modifier.weight(1f)
            )
        }

        if (showBottomDivider) {
            HorizontalDivider(
                modifier = Modifier.align(Alignment.BottomCenter),
                thickness = 1.dp,
                color = DividerHairline
            )
        }
    }
}

@Composable
private fun FinishedScorePill(homeScore: Int, awayScore: Int) {
    Row(
        modifier = Modifier
            .width(68.dp)
            .height(34.dp)
            .background(PillBackground, RoundedCornerShape(17.dp)),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$homeScore",
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary
            )
        )
        Text(
            text = "  :  ",
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = TextMuted
            )
        )
        Text(
            text = "$awayScore",
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary
            )
        )
    }
}

@Composable
private fun UpcomingTimePill(kickoffTime: String) {
    Box(
        modifier = Modifier
            .width(68.dp)
            .height(34.dp)
            .background(SurfaceCard, RoundedCornerShape(17.dp))
            .border(1.dp, PillOutline, RoundedCornerShape(17.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = kickoffTime,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary
            )
        )
    }
}

@Composable
private fun LiveScorePill(homeScore: Int, awayScore: Int, minute: Int) {
    val infinite = rememberInfiniteTransition(label = "live_pulse")
    val pulseAlpha by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    val progress = (minute.coerceIn(5, 90) / 90f)

    val pillOutlineColor = PillOutline
    val surfaceCardColor = SurfaceCard

    Box(
        modifier = Modifier
            .width(72.dp)
            .height(38.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val stroke = 2.dp.toPx()
            val inset = 3.dp.toPx()
            val pillW = size.width - inset * 2
            val pillH = size.height - inset * 2
            val radius = pillH / 2f

            // Background subtle rounded pill outline
            drawRoundRect(
                color = pillOutlineColor,
                topLeft = Offset(inset, inset),
                size = Size(pillW, pillH),
                cornerRadius = CornerRadius(radius, radius),
                style = Stroke(width = 1.2.dp.toPx())
            )

            // Progress path starting from top-center sweeping counter-clockwise down the left side
            val fullPath = Path().apply {
                moveTo(size.width / 2f, inset)
                lineTo(inset + radius, inset)
                arcTo(
                    rect = androidx.compose.ui.geometry.Rect(
                        inset,
                        inset,
                        inset + pillH,
                        inset + pillH
                    ),
                    startAngleDegrees = -90f,
                    sweepAngleDegrees = -180f,
                    forceMoveTo = false
                )
                lineTo(size.width - inset - radius, inset + pillH)
                arcTo(
                    rect = androidx.compose.ui.geometry.Rect(
                        size.width - inset - pillH,
                        inset,
                        size.width - inset,
                        inset + pillH
                    ),
                    startAngleDegrees = 90f,
                    sweepAngleDegrees = -180f,
                    forceMoveTo = false
                )
                close()
            }
            val pm = PathMeasure()
            pm.setPath(fullPath, false)
            val segment = Path()
            pm.getSegment(0f, pm.length * progress.coerceIn(0.18f, 0.95f), segment, true)
            drawPath(
                path = segment,
                color = EmeraldPrimary,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )

            // Pulsing live dot at top-center
            drawCircle(
                color = EmeraldPrimary.copy(alpha = pulseAlpha),
                radius = 3.2.dp.toPx(),
                center = Offset(size.width / 2f, inset)
            )
            drawCircle(
                color = surfaceCardColor,
                radius = 1.dp.toPx(),
                center = Offset(size.width / 2f, inset)
            )
        }

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$homeScore",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
            )
            Text(
                text = " : ",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextMuted
                )
            )
            Text(
                text = "$awayScore",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
            )
        }
    }
}
