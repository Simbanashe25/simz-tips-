package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Match
import com.example.data.PredictionChoice
import com.example.ui.theme.TextPrimary

/**
 * Dramatic tinted photo prediction banner inspired directly by Screenshot 4:
 * Centered "Who will win?" over 3 circular vote rings where the selected option fills solid white.
 */
@Composable
fun WhoWillWinBanner(
    match: Match,
    selectedChoice: PredictionChoice?,
    onVote: (PredictionChoice) -> Unit,
    modifier: Modifier = Modifier
) {
    val tintBase = match.homeTeam.primaryColor
    val darkTint = tintBase.copy(alpha = 0.86f)
    val deepTint = Color(
        red = (tintBase.red * 0.72f).coerceIn(0f, 1f),
        green = (tintBase.green * 0.72f).coerceIn(0f, 1f),
        blue = (tintBase.blue * 0.72f).coerceIn(0f, 1f),
        alpha = 0.80f
    )
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_prediction_stadium_1798277839832)
    } else {
        null
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(172.dp)
            .clip(RoundedCornerShape(14.dp))
    ) {
        AsyncImage(
            model = R.drawable.img_prediction_stadium_1798277839832,
            contentDescription = "Stadium celebration background",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(darkTint, deepTint, darkTint)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Who will win?",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PredictionVoteRing(
                    label = match.homeTeam.shortName,
                    percent = match.predictions.homePercent,
                    isSelected = selectedChoice == PredictionChoice.HOME,
                    onClick = { onVote(PredictionChoice.HOME) },
                    testTag = "vote_home_${match.id}"
                )
                PredictionVoteRing(
                    label = "Draw",
                    percent = match.predictions.drawPercent,
                    isSelected = selectedChoice == PredictionChoice.DRAW,
                    onClick = { onVote(PredictionChoice.DRAW) },
                    testTag = "vote_draw_${match.id}"
                )
                PredictionVoteRing(
                    label = match.awayTeam.shortName,
                    percent = match.predictions.awayPercent,
                    isSelected = selectedChoice == PredictionChoice.AWAY,
                    onClick = { onVote(PredictionChoice.AWAY) },
                    testTag = "vote_away_${match.id}"
                )
            }
        }
    }
}

@Composable
private fun PredictionVoteRing(
    label: String,
    percent: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (percent.coerceIn(0, 100) / 100f) * 360f,
        animationSpec = tween(durationMillis = 480),
        label = "vote_sweep"
    )
    val fillBg by animateColorAsState(
        targetValue = if (isSelected) Color.White else Color.Transparent,
        animationSpec = tween(220),
        label = "vote_fill"
    )
    val percentColor by animateColorAsState(
        targetValue = if (isSelected) Color(0xFF14171A) else Color.White.copy(alpha = 0.92f),
        animationSpec = tween(220),
        label = "vote_text"
    )

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(64.dp),
            contentAlignment = Alignment.Center
        ) {
            // Subtle inner filled white circle when voted (matches Screenshot 4 Liverpool 91%)
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(fillBg)
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                val trackStroke = 1.6.dp.toPx()
                val arcStroke = 2.6.dp.toPx()
                drawArc(
                    color = Color.White.copy(alpha = 0.36f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = trackStroke)
                )
                drawArc(
                    color = Color.White,
                    startAngle = -90f,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    style = Stroke(width = arcStroke, cap = StrokeCap.Round)
                )
            }
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = percentColor,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 17.sp
                )
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.85f),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                fontSize = 13.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
