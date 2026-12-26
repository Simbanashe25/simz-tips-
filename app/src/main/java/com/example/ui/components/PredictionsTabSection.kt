package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.data.FactorAdvantage
import com.example.data.Match
import com.example.data.MatchPredictionsBundle
import com.example.data.PredictionChoice
import com.example.data.PredictionModelId
import com.example.data.ScorelineProbability
import com.example.data.WinningFactor
import com.example.ui.theme.DividerHairline
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldOnPrimary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.PillBackground
import com.example.ui.theme.PillOutline
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Surface
import com.example.ui.theme.EmeraldSoft

@Composable
fun ModelConsensusCard(
    match: Match,
    bundle: MatchPredictionsBundle,
    modifier: Modifier = Modifier,
    selectedBttsPick: Boolean? = null,
    selectedOver25Pick: Boolean? = null,
    onSelectBtts: (Boolean) -> Unit = {},
    onSelectOver25: (Boolean) -> Unit = {}
) {
    var selectedModelId by remember(match.id) { mutableStateOf(PredictionModelId.ENSEMBLE) }
    val active = bundle.models.find { it.modelId == selectedModelId } ?: bundle.ensemble

    val homeWeight by animateFloatAsState(
        targetValue = active.homeProb.coerceAtLeast(1).toFloat(),
        animationSpec = tween(360),
        label = "homeProbAnim"
    )
    val drawWeight by animateFloatAsState(
        targetValue = active.drawProb.coerceAtLeast(1).toFloat(),
        animationSpec = tween(360),
        label = "drawProbAnim"
    )
    val awayWeight by animateFloatAsState(
        targetValue = active.awayProb.coerceAtLeast(1).toFloat(),
        animationSpec = tween(360),
        label = "awayProbAnim"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp)) {
            // Minimal header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = active.modelId.fullName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "${bundle.modelAgreementLabel}  •  ${active.confidenceLabel}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = EmeraldDark,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Clean segmented model switcher inside one subtle track
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceSubtle)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                bundle.models.forEach { model ->
                    val isSelected = model.modelId == active.modelId
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) SurfaceCard else Color.Transparent)
                            .clickable { selectedModelId = model.modelId }
                            .testTag("prediction_model_${model.modelId.name.lowercase()}")
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = model.modelId.shortName,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isSelected) TextPrimary else TextMuted,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Clean unboxed probability numbers
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MinimalProbColumn(
                    label = match.homeTeam.shortName,
                    percent = active.homeProb,
                    highlight = active.recommendedChoice == PredictionChoice.HOME,
                    align = Alignment.Start,
                    modifier = Modifier.weight(1f)
                )
                MinimalProbColumn(
                    label = "Draw",
                    percent = active.drawProb,
                    highlight = active.recommendedChoice == PredictionChoice.DRAW,
                    align = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                )
                MinimalProbColumn(
                    label = match.awayTeam.shortName,
                    percent = active.awayProb,
                    highlight = active.recommendedChoice == PredictionChoice.AWAY,
                    align = Alignment.End,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Razor-clean 6dp segmented bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(homeWeight)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(EmeraldPrimary)
                )
                Box(
                    modifier = Modifier
                        .weight(drawWeight)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(PillOutline)
                )
                Box(
                    modifier = Modifier
                        .weight(awayWeight)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(TextSecondary)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(thickness = 1.dp, color = DividerHairline)
            Spacer(modifier = Modifier.height(12.dp))

            // Single concise metadata line
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Likely ${active.predictedScore}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    )
                )
                Text(
                    text = "${"%.1f".format(active.homeXg)} – ${"%.1f".format(active.awayXg)} xG",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextSecondary,
                        fontFeatureSettings = "tnum"
                    )
                )
                Text(
                    text = "${bundle.homeElo} / ${bundle.awayElo}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextMuted,
                        fontFeatureSettings = "tnum"
                    )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(thickness = 1.dp, color = DividerHairline)
            Spacer(modifier = Modifier.height(14.dp))

            // Dynamic per-model BTTS & Over/Under 2.5 Goals section with interactive picks
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GoalMarketInteractiveTile(
                    title = "BTTS",
                    primaryLabel = "Yes",
                    primaryProb = active.bttsYesProb,
                    secondaryLabel = "No",
                    secondaryProb = active.bttsNoProb,
                    selectedPrimary = selectedBttsPick,
                    onSelectPrimary = onSelectBtts,
                    primaryTestTag = "btts_pick_yes",
                    secondaryTestTag = "btts_pick_no",
                    modifier = Modifier.weight(1f)
                )
                GoalMarketInteractiveTile(
                    title = "Total 2.5",
                    primaryLabel = "O 2.5",
                    primaryProb = active.over25Prob,
                    secondaryLabel = "U 2.5",
                    secondaryProb = active.under25Prob,
                    selectedPrimary = selectedOver25Pick,
                    onSelectPrimary = onSelectOver25,
                    primaryTestTag = "over25_pick_over",
                    secondaryTestTag = "over25_pick_under",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun GoalMarketInteractiveTile(
    title: String,
    primaryLabel: String,
    primaryProb: Int,
    secondaryLabel: String,
    secondaryProb: Int,
    selectedPrimary: Boolean?,
    onSelectPrimary: (Boolean) -> Unit,
    primaryTestTag: String,
    secondaryTestTag: String,
    modifier: Modifier = Modifier
) {
    val primaryWeight by animateFloatAsState(
        targetValue = primaryProb.coerceIn(2, 98).toFloat(),
        animationSpec = tween(360),
        label = "${title}_primary_anim"
    )
    val secondaryWeight by animateFloatAsState(
        targetValue = secondaryProb.coerceIn(2, 98).toFloat(),
        animationSpec = tween(360),
        label = "${title}_secondary_anim"
    )
    val primaryFavored = primaryProb >= secondaryProb

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceSubtle)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TextMuted,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp
                )
            )
            Text(
                text = if (primaryFavored) "$primaryLabel $primaryProb%" else "$secondaryLabel $secondaryProb%",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = EmeraldDark,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    fontFeatureSettings = "tnum"
                )
            )
        }

        // Two-sided split bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(primaryWeight)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (primaryFavored) EmeraldPrimary else EmeraldPrimary.copy(alpha = 0.35f))
            )
            Box(
                modifier = Modifier
                    .weight(secondaryWeight)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (!primaryFavored) TextSecondary else PillOutline)
            )
        }

        // Interactive pick chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MarketPickChip(
                label = "$primaryLabel $primaryProb%",
                selected = selectedPrimary == true,
                onClick = { onSelectPrimary(true) },
                testTag = primaryTestTag,
                modifier = Modifier.weight(1f)
            )
            MarketPickChip(
                label = "$secondaryLabel $secondaryProb%",
                selected = selectedPrimary == false,
                onClick = { onSelectPrimary(false) },
                testTag = secondaryTestTag,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MarketPickChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = if (selected) EmeraldPrimary else SurfaceCard,
        border = BorderStroke(1.dp, if (selected) EmeraldPrimary else PillOutline),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (selected) EmeraldOnPrimary else TextPrimary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 10.sp,
                fontFeatureSettings = "tnum"
            ),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun MinimalProbColumn(
    label: String,
    percent: Int,
    highlight: Boolean,
    align: Alignment.Horizontal,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = align) {
        Text(
            text = "$percent%",
            style = MaterialTheme.typography.headlineMedium.copy(
                color = if (highlight) EmeraldPrimary else TextPrimary,
                fontWeight = if (highlight) FontWeight.Bold else FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
                fontSize = 28.sp
            )
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                color = if (highlight) TextPrimary else TextMuted,
                fontWeight = if (highlight) FontWeight.Medium else FontWeight.Normal
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ModelComparisonCard(
    match: Match,
    bundle: MatchPredictionsBundle,
    modifier: Modifier = Modifier
) {
    var showGoalMarkets by remember(match.id) { mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (showGoalMarkets) "BTTS & Goals" else "Match Result",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SurfaceSubtle)
                        .padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "1X2",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (!showGoalMarkets) TextPrimary else TextMuted,
                            fontWeight = if (!showGoalMarkets) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (!showGoalMarkets) SurfaceCard else Color.Transparent)
                            .clickable { showGoalMarkets = false }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .testTag("compare_mode_1x2")
                    )
                    Text(
                        text = "BTTS / O2.5",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (showGoalMarkets) TextPrimary else TextMuted,
                            fontWeight = if (showGoalMarkets) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (showGoalMarkets) SurfaceCard else Color.Transparent)
                            .clickable { showGoalMarkets = true }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .testTag("compare_mode_goals")
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Model",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontWeight = FontWeight.Medium),
                    modifier = Modifier.weight(1.4f)
                )
                if (!showGoalMarkets) {
                    Text(
                        text = "1",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontWeight = FontWeight.Medium),
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(42.dp)
                    )
                    Text(
                        text = "X",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontWeight = FontWeight.Medium),
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(42.dp)
                    )
                    Text(
                        text = "2",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontWeight = FontWeight.Medium),
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(42.dp)
                    )
                    Text(
                        text = "Score",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontWeight = FontWeight.Medium),
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(52.dp)
                    )
                } else {
                    Text(
                        text = "Yes",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontWeight = FontWeight.Medium),
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(42.dp)
                    )
                    Text(
                        text = "No",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontWeight = FontWeight.Medium),
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(42.dp)
                    )
                    Text(
                        text = "O2.5",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontWeight = FontWeight.Medium),
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(44.dp)
                    )
                    Text(
                        text = "U2.5",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontWeight = FontWeight.Medium),
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(44.dp)
                    )
                }
            }
            HorizontalDivider(thickness = 1.dp, color = DividerHairline)

            bundle.models.forEachIndexed { idx, outcome ->
                val isCombined = outcome.modelId == PredictionModelId.ENSEMBLE
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1.4f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isCombined) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldPrimary)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = outcome.modelId.fullName,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextPrimary,
                                fontWeight = if (isCombined) FontWeight.Bold else FontWeight.Medium
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (!showGoalMarkets) {
                        MinimalProbCell(value = outcome.homeProb, highlight = outcome.recommendedChoice == PredictionChoice.HOME)
                        MinimalProbCell(value = outcome.drawProb, highlight = outcome.recommendedChoice == PredictionChoice.DRAW)
                        MinimalProbCell(value = outcome.awayProb, highlight = outcome.recommendedChoice == PredictionChoice.AWAY)
                        Text(
                            text = outcome.predictedScore,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextSecondary,
                                fontWeight = FontWeight.Medium,
                                fontFeatureSettings = "tnum"
                            ),
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(52.dp)
                        )
                    } else {
                        MinimalProbCell(value = outcome.bttsYesProb, highlight = outcome.bttsYesProb >= outcome.bttsNoProb)
                        MinimalProbCell(value = outcome.bttsNoProb, highlight = outcome.bttsNoProb > outcome.bttsYesProb)
                        MinimalProbCell(value = outcome.over25Prob, highlight = outcome.over25Prob >= outcome.under25Prob, cellWidth = 44.dp)
                        MinimalProbCell(value = outcome.under25Prob, highlight = outcome.under25Prob > outcome.over25Prob, cellWidth = 44.dp)
                    }
                }
                if (idx < bundle.models.lastIndex) {
                    HorizontalDivider(thickness = 1.dp, color = DividerHairline)
                }
            }
        }
    }
}

@Composable
private fun MinimalProbCell(
    value: Int,
    highlight: Boolean,
    cellWidth: androidx.compose.ui.unit.Dp = 42.dp
) {
    Text(
        text = "$value%",
        style = MaterialTheme.typography.bodySmall.copy(
            color = if (highlight) EmeraldPrimary else TextSecondary,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal,
            fontFeatureSettings = "tnum"
        ),
        textAlign = TextAlign.End,
        modifier = Modifier.width(cellWidth)
    )
}

@Composable
fun WinningFactorsCard(
    match: Match,
    factors: List<WinningFactor>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.homeTeam.shortName,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = EmeraldDark,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Text(
                    text = match.awayTeam.shortName,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(thickness = 1.dp, color = DividerHairline)

            factors.forEachIndexed { idx, factor ->
                MinimalFactorRow(factor = factor)
                if (idx < factors.lastIndex) {
                    HorizontalDivider(thickness = 1.dp, color = DividerHairline)
                }
            }
        }
    }
}

@Composable
private fun MinimalFactorRow(factor: WinningFactor) {
    val homeBias = ((factor.balance + 1f) / 2f).coerceIn(0.10f, 0.90f)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = factor.title,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Text(
                text = factor.impactLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (factor.impactLabel == "High") EmeraldDark else TextMuted,
                    fontWeight = FontWeight.Medium
                )
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = factor.homeMetric,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (factor.advantage == FactorAdvantage.HOME) TextPrimary else TextMuted,
                    fontWeight = if (factor.advantage == FactorAdvantage.HOME) FontWeight.Bold else FontWeight.Normal,
                    fontFeatureSettings = "tnum"
                ),
                modifier = Modifier.width(54.dp)
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(homeBias)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            if (factor.advantage == FactorAdvantage.HOME) EmeraldPrimary
                            else EmeraldPrimary.copy(alpha = 0.25f)
                        )
                )
                Box(
                    modifier = Modifier
                        .weight(1f - homeBias)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            if (factor.advantage == FactorAdvantage.AWAY) TextSecondary
                            else PillOutline
                        )
                )
            }
            Text(
                text = factor.awayMetric,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (factor.advantage == FactorAdvantage.AWAY) TextPrimary else TextMuted,
                    fontWeight = if (factor.advantage == FactorAdvantage.AWAY) FontWeight.Bold else FontWeight.Normal,
                    fontFeatureSettings = "tnum"
                ),
                textAlign = TextAlign.End,
                modifier = Modifier.width(54.dp)
            )
        }
    }
}

@Composable
fun ExactScorelinesCard(
    match: Match,
    topScorelines: List<ScorelineProbability>,
    scoreMatrix: List<List<Float>>,
    modifier: Modifier = Modifier
) {
    var showMatrix by remember { mutableStateOf(false) }
    val maxProb = (topScorelines.maxOfOrNull { it.probabilityPercent } ?: 1f).coerceAtLeast(1f)
    val maxCell = scoreMatrix.flatten().maxOrNull()?.coerceAtLeast(1f) ?: 1f

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
            topScorelines.forEachIndexed { idx, score ->
                val fill = (score.probabilityPercent / maxProb).coerceIn(0.08f, 1f)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = score.label,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = if (idx == 0) EmeraldDark else TextPrimary,
                            fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.Medium,
                            fontFeatureSettings = "tnum"
                        ),
                        modifier = Modifier.width(46.dp)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(SurfaceSubtle)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fill)
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    if (idx == 0) EmeraldPrimary
                                    else EmeraldPrimary.copy(alpha = 0.45f)
                                )
                        )
                    }
                    Text(
                        text = "${"%.1f".format(score.probabilityPercent)}%",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = if (idx == 0) TextPrimary else TextSecondary,
                            fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.Normal,
                            fontFeatureSettings = "tnum"
                        ),
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(48.dp)
                    )
                }
            }

            if (scoreMatrix.size == 5) {
                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(thickness = 1.dp, color = DividerHairline)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clickable { showMatrix = !showMatrix }
                        .testTag("toggle_score_matrix")
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (showMatrix) "Hide score grid" else "Show score grid (0–4)",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Icon(
                        imageVector = if (showMatrix) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (showMatrix) "Collapse score grid" else "Expand score grid",
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                AnimatedVisibility(visible = showMatrix) {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${match.homeTeam.code.take(3)}/${match.awayTeam.code.take(3)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextMuted,
                                    fontSize = 9.sp
                                ),
                                modifier = Modifier.width(38.dp)
                            )
                            for (ag in 0..4) {
                                Text(
                                    text = "$ag",
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        for (hg in 0..4) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "$hg",
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.width(34.dp)
                                )
                                for (ag in 0..4) {
                                    val cellPct = scoreMatrix[hg][ag]
                                    val intensity = (cellPct / maxCell).coerceIn(0f, 1f)
                                    val bgColor = if (intensity > 0.1f) {
                                        EmeraldPrimary.copy(alpha = 0.08f + intensity * 0.78f)
                                    } else SurfaceSubtle
                                    val fgColor = if (intensity >= 0.6f) EmeraldOnPrimary else TextPrimary
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(28.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(bgColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${"%.0f".format(cellPct)}%",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = fgColor,
                                                fontSize = 10.sp,
                                                fontFeatureSettings = "tnum"
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KeyMarketsCard(
    match: Match,
    bundle: MatchPredictionsBundle,
    modifier: Modifier = Modifier,
    selectedBttsPick: Boolean? = null,
    selectedOver25Pick: Boolean? = null,
    onSelectBtts: (Boolean) -> Unit = {},
    onSelectOver25: (Boolean) -> Unit = {}
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            // Minimal Double Chance strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                bundle.doubleChance.forEachIndexed { idx, dc ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = dc.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextMuted,
                                fontWeight = FontWeight.Medium
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${dc.probabilityPercent}%",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            )
                        )
                        Text(
                            text = dc.subtitle,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextMuted,
                                fontSize = 10.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (idx < bundle.doubleChance.lastIndex) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(34.dp)
                                .background(DividerHairline)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(thickness = 1.dp, color = DividerHairline)

            bundle.markets.forEachIndexed { idx, market ->
                val isBttsMarket = market.label.contains("BTTS", ignoreCase = true)
                val isOver25Market = market.label.contains("2.5")
                val primaryLeads = market.primaryPercent >= market.secondaryPercent

                Column(modifier = Modifier.padding(vertical = 11.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = market.label,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Medium
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${market.primaryLabel} ${market.primaryPercent}%  •  ${market.secondaryLabel} ${market.secondaryPercent}%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (primaryLeads) EmeraldDark else TextSecondary,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(7.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(market.primaryPercent.coerceIn(2, 98).toFloat())
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (primaryLeads) EmeraldPrimary else EmeraldPrimary.copy(alpha = 0.35f))
                        )
                        Box(
                            modifier = Modifier
                                .weight(market.secondaryPercent.coerceIn(2, 98).toFloat())
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (!primaryLeads) TextSecondary else PillOutline)
                        )
                    }
                    if (isBttsMarket || isOver25Market) {
                        Spacer(modifier = Modifier.height(8.dp))
                        val currentPick = if (isBttsMarket) selectedBttsPick else selectedOver25Pick
                        val onPick: (Boolean) -> Unit = if (isBttsMarket) onSelectBtts else onSelectOver25
                        val tagPrefix = if (isBttsMarket) "market_btts" else "market_over25"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MarketPickChip(
                                label = "Pick ${market.primaryLabel} (${market.primaryPercent}%)",
                                selected = currentPick == true,
                                onClick = { onPick(true) },
                                testTag = "${tagPrefix}_primary",
                                modifier = Modifier.weight(1f)
                            )
                            MarketPickChip(
                                label = "Pick ${market.secondaryLabel} (${market.secondaryPercent}%)",
                                selected = currentPick == false,
                                onClick = { onPick(false) },
                                testTag = "${tagPrefix}_secondary",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                if (idx < bundle.markets.lastIndex) {
                    HorizontalDivider(thickness = 1.dp, color = DividerHairline)
                }
            }

            HorizontalDivider(thickness = 1.dp, color = DividerHairline)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Clean sheet  ${match.homeTeam.shortName}",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                )
                Text(
                    text = "${bundle.homeCleanSheetPct}%  •  ${bundle.awayCleanSheetPct}%",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    )
                )
                Text(
                    text = match.awayTeam.shortName,
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                )
            }
        }
    }
}

@Composable
fun VictoryPathsAndRiskCard(
    bundle: MatchPredictionsBundle,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
            bundle.victoryPaths.forEachIndexed { idx, path ->
                val dotColor = when (path.advantage) {
                    FactorAdvantage.HOME -> EmeraldPrimary
                    FactorAdvantage.AWAY -> TextPrimary
                    FactorAdvantage.DRAW -> TextMuted
                }
                Column(modifier = Modifier.padding(vertical = 11.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = path.title,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = path.summary,
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                        modifier = Modifier.padding(start = 14.dp)
                    )
                }
                if (idx < bundle.victoryPaths.lastIndex) {
                    HorizontalDivider(thickness = 1.dp, color = DividerHairline)
                }
            }
            HorizontalDivider(thickness = 1.dp, color = DividerHairline)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 11.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = bundle.upsetRiskLabel,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Text(
                    text = bundle.upsetRiskSummary,
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted),
                    textAlign = TextAlign.End,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                )
            }
        }
    }
}

@Composable
fun PredictionMethodologyCard(
    inputsUsed: List<String>,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable { expanded = !expanded }
                    .testTag("toggle_methodology")
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "How this works",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Hide details" else "Show details",
                    tint = TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(bottom = 14.dp)) {
                    inputsUsed.forEach { input ->
                        Text(
                            text = "•  $input",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Estimates only. Real results may differ.",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                    )
                }
            }
        }
    }
}
