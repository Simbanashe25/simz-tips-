package com.example.data

import androidx.compose.runtime.Immutable
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

enum class PredictionModelId(
    val shortName: String,
    val fullName: String,
    val subtitle: String,
    val weightLabel: String
) {
    ENSEMBLE(
        shortName = "Combined",
        fullName = "Combined Pick",
        subtitle = "Mix of all 3 models below.",
        weightLabel = "All 3"
    ),
    DIXON_COLES(
        shortName = "Goals+",
        fullName = "Dixon-Coles",
        subtitle = "Adjusts low scores and draws.",
        weightLabel = "40%"
    ),
    ELO_FORM(
        shortName = "Form",
        fullName = "Form & Strength",
        subtitle = "Uses team rating and last 5 games.",
        weightLabel = "35%"
    ),
    POISSON_XG(
        shortName = "Poisson",
        fullName = "Poisson Goals",
        subtitle = "Uses scoring rate and H2H.",
        weightLabel = "25%"
    )
}

enum class FactorAdvantage {
    HOME, DRAW, AWAY
}

enum class FactorCategory {
    HOME_ADVANTAGE,
    FORM,
    ATTACK_DEFENSE,
    SQUAD_QUALITY,
    HEAD_TO_HEAD,
    XG_CONTROL,
    TABLE_MOMENTUM,
    REST_DISCIPLINE
}

@Immutable
data class ModelOutcome(
    val modelId: PredictionModelId,
    val homeProb: Int,
    val drawProb: Int,
    val awayProb: Int,
    val bttsYesProb: Int,
    val bttsNoProb: Int,
    val over25Prob: Int,
    val under25Prob: Int,
    val homeXg: Float,
    val awayXg: Float,
    val predictedScore: String,
    val confidencePercent: Int,
    val confidenceLabel: String
) {
    val recommendedChoice: PredictionChoice
        get() = when {
            homeProb >= awayProb && homeProb >= drawProb -> PredictionChoice.HOME
            awayProb >= homeProb && awayProb >= drawProb -> PredictionChoice.AWAY
            else -> PredictionChoice.DRAW
        }
}

@Immutable
data class ScorelineProbability(
    val homeGoals: Int,
    val awayGoals: Int,
    val probabilityPercent: Float
) {
    val label: String get() = "$homeGoals - $awayGoals"
}

@Immutable
data class MarketProbability(
    val label: String,
    val primaryLabel: String,
    val primaryPercent: Int,
    val secondaryLabel: String,
    val secondaryPercent: Int,
    val leanLabel: String
)

@Immutable
data class DoubleChanceMarket(
    val label: String,
    val subtitle: String,
    val probabilityPercent: Int
)

@Immutable
data class WinningFactor(
    val title: String,
    val category: FactorCategory,
    val advantage: FactorAdvantage,
    /** Normalized -1.0 (strong Away) to +1.0 (strong Home). */
    val balance: Float,
    val impactLabel: String, // "High", "Medium", "Edge"
    val evidence: String,
    val homeMetric: String,
    val awayMetric: String
)

@Immutable
data class VictoryPath(
    val title: String,
    val advantage: FactorAdvantage,
    val summary: String,
    val keyTrigger: String
)

@Immutable
data class MatchPredictionsBundle(
    val ensemble: ModelOutcome,
    val models: List<ModelOutcome>,
    val topScorelines: List<ScorelineProbability>,
    /** 5x5 matrix [homeGoals][awayGoals] as probability percentages (0..100) for heatmap preview. */
    val scoreMatrix: List<List<Float>>,
    val markets: List<MarketProbability>,
    val doubleChance: List<DoubleChanceMarket>,
    val bttsYesPct: Int,
    val over25Pct: Int,
    val homeCleanSheetPct: Int,
    val awayCleanSheetPct: Int,
    val expectedTotalGoals: Float,
    val winningFactors: List<WinningFactor>,
    val victoryPaths: List<VictoryPath>,
    val modelAgreementLabel: String,
    val upsetRiskLabel: String,
    val upsetRiskSummary: String,
    val homeElo: Int,
    val awayElo: Int,
    val edgeSummary: String,
    val inputsUsed: List<String>
)

/**
 * Computes statistical football match predictions using:
 * 1. Independent Poisson goal expectancy (attack/defense + home advantage + xG/H2H prior)
 * 2. Dixon-Coles low-score correlation correction (rho = -0.11 for 0-0, 1-0, 0-1, 1-1)
 * 3. Elo + recency-weighted form momentum logistic model
 * 4. Weighted Ensemble Consensus (40% Dixon-Coles, 35% Elo+Form, 25% Poisson xG)
 */
fun buildMatchPredictions(
    match: Match,
    standings: List<StandingRow>,
    insights: MatchInsightsBundle
): MatchPredictionsBundle {
    val homeStanding = standings.find {
        it.team.id == match.homeTeam.id || it.team.name.equals(match.homeTeam.name, ignoreCase = true)
    }
    val awayStanding = standings.find {
        it.team.id == match.awayTeam.id || it.team.name.equals(match.awayTeam.name, ignoreCase = true)
    }

    val leagueAvgGoalsPerTeam = estimateLeagueAvgGoals(match.leagueId)

    // --- 1) Team strength indices from standings, form, squad ratings & match xG ---
    val homeFormScore = recencyWeightedForm(insights.homeForm.results) // 0.0..1.0
    val awayFormScore = recencyWeightedForm(insights.awayForm.results) // 0.0..1.0

    val homePpg = if (homeStanding != null && homeStanding.played > 0) {
        homeStanding.points.toFloat() / homeStanding.played
    } else {
        1.1f + homeFormScore * 1.25f
    }
    val awayPpg = if (awayStanding != null && awayStanding.played > 0) {
        awayStanding.points.toFloat() / awayStanding.played
    } else {
        1.05f + awayFormScore * 1.25f
    }

    val homeGdPerGame = if (homeStanding != null && homeStanding.played > 0) {
        homeStanding.goalDifference.toFloat() / homeStanding.played
    } else {
        insights.homeForm.goalsScoredAvg - insights.homeForm.goalsConcededAvg
    }
    val awayGdPerGame = if (awayStanding != null && awayStanding.played > 0) {
        awayStanding.goalDifference.toFloat() / awayStanding.played
    } else {
        insights.awayForm.goalsScoredAvg - insights.awayForm.goalsConcededAvg
    }

    // Squad ratings average (0..10 scale if provided)
    val homeSquadAvg = if (match.squadRatings.isNotEmpty()) {
        match.squadRatings.map { it.homeValue }.average().toFloat()
    } else {
        (6.4f + homePpg * 0.65f).coerceIn(6.2f, 8.6f)
    }
    val awaySquadAvg = if (match.squadRatings.isNotEmpty()) {
        match.squadRatings.map { it.awayValue }.average().toFloat()
    } else {
        (6.4f + awayPpg * 0.65f).coerceIn(6.2f, 8.6f)
    }

    // Community market prior subtly regularizes unknown clubs
    val communityHomePrior = match.predictions.homePercent / 100f
    val communityAwayPrior = match.predictions.awayPercent / 100f
    val hasCommunityStrongSignal = match.predictions.totalVotes > 50

    // Attack & Defense strength ratios relative to league average
    val homeAttackRaw = ((insights.homeForm.goalsScoredAvg / leagueAvgGoalsPerTeam) * 0.65f +
        ((1.35f + homeGdPerGame * 0.35f) / leagueAvgGoalsPerTeam) * 0.35f).coerceIn(0.55f, 1.95f)
    val homeDefenseRaw = (insights.homeForm.goalsConcededAvg / leagueAvgGoalsPerTeam).coerceIn(0.50f, 1.75f)
    val awayAttackRaw = ((insights.awayForm.goalsScoredAvg / leagueAvgGoalsPerTeam) * 0.65f +
        ((1.35f + awayGdPerGame * 0.35f) / leagueAvgGoalsPerTeam) * 0.35f).coerceIn(0.55f, 1.95f)
    val awayDefenseRaw = (insights.awayForm.goalsConcededAvg / leagueAvgGoalsPerTeam).coerceIn(0.50f, 1.75f)

    // Calibrated home advantage multiplier (~14% scoring boost at home)
    val homeAdvantageBoost = 1.14f
    val awayTravelFactor = 0.94f

    var lambdaHome = leagueAvgGoalsPerTeam * homeAttackRaw * awayDefenseRaw * homeAdvantageBoost
    var lambdaAway = leagueAvgGoalsPerTeam * awayAttackRaw * homeDefenseRaw * awayTravelFactor

    // Blend in live/post-match xG if available
    val stats = match.stats
    if (stats != null && (stats.homeXg > 0f || stats.awayXg > 0f)) {
        val xgWeight = if (match.status == MatchStatus.FINISHED) 0.45f else 0.25f
        lambdaHome = lambdaHome * (1f - xgWeight) + stats.homeXg * xgWeight
        lambdaAway = lambdaAway * (1f - xgWeight) + stats.awayXg * xgWeight
    }

    // Blend tiny H2H goal tilt
    val h2hTotalGames = (insights.h2h.homeWins + insights.h2h.draws + insights.h2h.awayWins).coerceAtLeast(1)
    val h2hHomeDiff = (insights.h2h.totalGoalsHome - insights.h2h.totalGoalsAway).toFloat() / h2hTotalGames
    lambdaHome += (h2hHomeDiff * 0.08f).coerceIn(-0.18f, 0.18f)
    lambdaAway -= (h2hHomeDiff * 0.08f).coerceIn(-0.18f, 0.18f)

    // Subtle squad quality tilt
    val squadGap = (homeSquadAvg - awaySquadAvg).coerceIn(-1.6f, 1.6f)
    lambdaHome += squadGap * 0.18f
    lambdaAway -= squadGap * 0.16f

    // Clamp lambdas to realistic football goal expectancy
    lambdaHome = lambdaHome.coerceIn(0.45f, 3.35f)
    lambdaAway = lambdaAway.coerceIn(0.35f, 2.95f)

    // Slight adjustment for Poisson xG variant incorporating community prior if present
    val poissonLambdaHome = if (hasCommunityStrongSignal) {
        (lambdaHome + (communityHomePrior - communityAwayPrior) * 0.22f).coerceIn(0.45f, 3.4f)
    } else lambdaHome
    val poissonLambdaAway = if (hasCommunityStrongSignal) {
        (lambdaAway - (communityHomePrior - communityAwayPrior) * 0.20f).coerceIn(0.35f, 3.0f)
    } else lambdaAway

    // --- 2) Model A: Independent Poisson (7x7 grid, 0..6 goals) ---
    val poissonMatrix = buildPoissonMatrix(poissonLambdaHome, poissonLambdaAway, maxGoals = 6)
    val poissonTotals = extractOutcomeTotals(poissonMatrix)
    val (pHome, pDraw, pAway) = normalizeTo100(poissonTotals.first, poissonTotals.second, poissonTotals.third)
    val pBttsRaw = sumMatrix(poissonMatrix) { hg, ag -> hg >= 1 && ag >= 1 }
    val pOver25Raw = sumMatrix(poissonMatrix) { hg, ag -> hg + ag >= 3 }
    val (pBttsYes, pBttsNo) = normalizeTwo(pBttsRaw, 1.0 - pBttsRaw)
    val (pOver25, pUnder25) = normalizeTwo(pOver25Raw, 1.0 - pOver25Raw)
    val poissonTopScore = findMostLikelyScore(poissonMatrix)
    val poissonOutcome = ModelOutcome(
        modelId = PredictionModelId.POISSON_XG,
        homeProb = pHome,
        drawProb = pDraw,
        awayProb = pAway,
        bttsYesProb = pBttsYes,
        bttsNoProb = pBttsNo,
        over25Prob = pOver25,
        under25Prob = pUnder25,
        homeXg = poissonLambdaHome,
        awayXg = poissonLambdaAway,
        predictedScore = "${poissonTopScore.first} - ${poissonTopScore.second}",
        confidencePercent = computeConfidence(pHome, pDraw, pAway),
        confidenceLabel = confidenceTier(computeConfidence(pHome, pDraw, pAway))
    )

    // --- 3) Model B: Dixon-Coles Bivariate Adjustment (rho = -0.11) ---
    val dcMatrix = buildDixonColesMatrix(lambdaHome, lambdaAway, rho = -0.11, maxGoals = 6)
    val dcTotals = extractOutcomeTotals(dcMatrix)
    val (dcHome, dcDraw, dcAway) = normalizeTo100(dcTotals.first, dcTotals.second, dcTotals.third)
    val dcBttsRaw = sumMatrix(dcMatrix) { hg, ag -> hg >= 1 && ag >= 1 }
    val dcOver25Raw = sumMatrix(dcMatrix) { hg, ag -> hg + ag >= 3 }
    val (dcBttsYes, dcBttsNo) = normalizeTwo(dcBttsRaw, 1.0 - dcBttsRaw)
    val (dcOver25, dcUnder25) = normalizeTwo(dcOver25Raw, 1.0 - dcOver25Raw)
    val dcTopScore = findMostLikelyScore(dcMatrix)
    val dcOutcome = ModelOutcome(
        modelId = PredictionModelId.DIXON_COLES,
        homeProb = dcHome,
        drawProb = dcDraw,
        awayProb = dcAway,
        bttsYesProb = dcBttsYes,
        bttsNoProb = dcBttsNo,
        over25Prob = dcOver25,
        under25Prob = dcUnder25,
        homeXg = lambdaHome,
        awayXg = lambdaAway,
        predictedScore = "${dcTopScore.first} - ${dcTopScore.second}",
        confidencePercent = computeConfidence(dcHome, dcDraw, dcAway),
        confidenceLabel = confidenceTier(computeConfidence(dcHome, dcDraw, dcAway))
    )

    // --- 4) Model C: Elo + Recency Form Momentum Model ---
    val homeElo = computeTeamElo(
        ppg = homePpg,
        gdPerGame = homeGdPerGame,
        formScore = homeFormScore,
        squadRating = homeSquadAvg,
        league = match.leagueId,
        seed = match.homeTeam.id
    )
    val awayElo = computeTeamElo(
        ppg = awayPpg,
        gdPerGame = awayGdPerGame,
        formScore = awayFormScore,
        squadRating = awaySquadAvg,
        league = match.leagueId,
        seed = match.awayTeam.id
    )
    val homeEloAdvantage = 62f // calibrated football home-field Elo bonus
    val eloDiff = (homeElo + homeEloAdvantage) - awayElo
    val expectedHome = 1.0 / (1.0 + 10.0.pow(-eloDiff / 400.0))
    // Football draw probability peaks around evenly matched teams
    val eloDrawRaw = (0.285 * exp(-(eloDiff / 290.0).pow(2))).coerceIn(0.11, 0.30)
    val eloHomeRaw = (expectedHome * (1.0 - eloDrawRaw * 0.85)).coerceIn(0.05, 0.90)
    val eloAwayRaw = (1.0 - eloHomeRaw - eloDrawRaw).coerceIn(0.04, 0.88)
    val (eHome, eDraw, eAway) = normalizeTo100(eloHomeRaw, eloDrawRaw, eloAwayRaw)
    val eloHomeXg = (leagueAvgGoalsPerTeam + eloDiff / 520f).coerceIn(0.55f, 3.1f)
    val eloAwayXg = (leagueAvgGoalsPerTeam - eloDiff / 520f).coerceIn(0.45f, 2.8f)
    val eloGoalMatrix = buildPoissonMatrix(eloHomeXg, eloAwayXg, maxGoals = 6)
    val eloBttsRaw = sumMatrix(eloGoalMatrix) { hg, ag -> hg >= 1 && ag >= 1 }
    val eloOver25Raw = sumMatrix(eloGoalMatrix) { hg, ag -> hg + ag >= 3 }
    val (eBttsYes, eBttsNo) = normalizeTwo(eloBttsRaw, 1.0 - eloBttsRaw)
    val (eOver25, eUnder25) = normalizeTwo(eloOver25Raw, 1.0 - eloOver25Raw)
    val eloOutcome = ModelOutcome(
        modelId = PredictionModelId.ELO_FORM,
        homeProb = eHome,
        drawProb = eDraw,
        awayProb = eAway,
        bttsYesProb = eBttsYes,
        bttsNoProb = eBttsNo,
        over25Prob = eOver25,
        under25Prob = eUnder25,
        homeXg = eloHomeXg,
        awayXg = eloAwayXg,
        predictedScore = "${eloHomeXg.toInt().coerceAtLeast(if (eloHomeXg > 0.7f) 1 else 0)} - ${eloAwayXg.toInt().coerceAtLeast(if (eloAwayXg > 0.85f) 1 else 0)}",
        confidencePercent = computeConfidence(eHome, eDraw, eAway),
        confidenceLabel = confidenceTier(computeConfidence(eHome, eDraw, eAway))
    )

    // --- 5) Ensemble Consensus (40% Dixon-Coles, 35% Elo+Form, 25% Poisson xG) ---
    val ensHomeRaw = dcTotals.first * 0.40 + eloHomeRaw * 0.35 + poissonTotals.first * 0.25
    val ensDrawRaw = dcTotals.second * 0.40 + eloDrawRaw * 0.35 + poissonTotals.second * 0.25
    val ensAwayRaw = dcTotals.third * 0.40 + eloAwayRaw * 0.35 + poissonTotals.third * 0.25
    val (ensHome, ensDraw, ensAway) = normalizeTo100(ensHomeRaw, ensDrawRaw, ensAwayRaw)
    val ensBttsRaw = dcBttsRaw * 0.40 + eloBttsRaw * 0.35 + pBttsRaw * 0.25
    val ensOver25Raw = dcOver25Raw * 0.40 + eloOver25Raw * 0.35 + pOver25Raw * 0.25
    val (ensBttsYes, ensBttsNo) = normalizeTwo(ensBttsRaw, 1.0 - ensBttsRaw)
    val (ensOver25, ensUnder25) = normalizeTwo(ensOver25Raw, 1.0 - ensOver25Raw)
    val ensHomeXg = lambdaHome * 0.45f + eloHomeXg * 0.30f + poissonLambdaHome * 0.25f
    val ensAwayXg = lambdaAway * 0.45f + eloAwayXg * 0.30f + poissonLambdaAway * 0.25f
    val ensConfidence = computeConfidence(ensHome, ensDraw, ensAway)
    val ensembleOutcome = ModelOutcome(
        modelId = PredictionModelId.ENSEMBLE,
        homeProb = ensHome,
        drawProb = ensDraw,
        awayProb = ensAway,
        bttsYesProb = ensBttsYes,
        bttsNoProb = ensBttsNo,
        over25Prob = ensOver25,
        under25Prob = ensUnder25,
        homeXg = ensHomeXg,
        awayXg = ensAwayXg,
        predictedScore = "${dcTopScore.first} - ${dcTopScore.second}",
        confidencePercent = ensConfidence,
        confidenceLabel = confidenceTier(ensConfidence)
    )

    // --- 6) Scoreline Distribution & Heatmap (from Dixon-Coles matrix) ---
    val allScores = mutableListOf<ScorelineProbability>()
    for (hg in 0..6) {
        for (ag in 0..6) {
            allScores.add(ScorelineProbability(hg, ag, (dcMatrix[hg][ag] * 100.0).toFloat()))
        }
    }
    val topScorelines = allScores.sortedByDescending { it.probabilityPercent }.take(5)
    val scoreMatrix5x5 = (0..4).map { hg ->
        (0..4).map { ag -> (dcMatrix[hg][ag] * 100.0).toFloat() }
    }

    // --- 7) Key Markets (BTTS, O/U 1.5, 2.5, 3.5, Clean Sheets, Double Chance) ---
    val over15 = sumMatrix(dcMatrix) { hg, ag -> hg + ag >= 2 }
    val over35 = sumMatrix(dcMatrix) { hg, ag -> hg + ag >= 4 }
    val homeCleanSheet = sumMatrix(dcMatrix) { _, ag -> ag == 0 }
    val awayCleanSheet = sumMatrix(dcMatrix) { hg, _ -> hg == 0 }

    val bttsYesPct = ensBttsYes
    val bttsNoPct = ensBttsNo
    val (o15Pct, u15Pct) = normalizeTwo(over15, 1.0 - over15)
    val o25Pct = ensOver25
    val u25Pct = ensUnder25
    val (o35Pct, u35Pct) = normalizeTwo(over35, 1.0 - over35)

    val markets = listOf(
        MarketProbability(
            label = "Both Teams Score (BTTS)",
            primaryLabel = "Yes",
            primaryPercent = bttsYesPct,
            secondaryLabel = "No",
            secondaryPercent = bttsNoPct,
            leanLabel = if (bttsYesPct >= 55) "Yes likely" else if (bttsNoPct >= 55) "No likely" else "50/50"
        ),
        MarketProbability(
            label = "Total Goals 1.5",
            primaryLabel = "Over 1.5",
            primaryPercent = o15Pct,
            secondaryLabel = "Under 1.5",
            secondaryPercent = u15Pct,
            leanLabel = if (o15Pct >= 72) "Very likely" else "Possible"
        ),
        MarketProbability(
            label = "Total Goals 2.5",
            primaryLabel = "Over 2.5",
            primaryPercent = o25Pct,
            secondaryLabel = "Under 2.5",
            secondaryPercent = u25Pct,
            leanLabel = if (o25Pct >= 56) "Over likely" else if (u25Pct >= 56) "Under likely" else "50/50"
        ),
        MarketProbability(
            label = "Total Goals 3.5",
            primaryLabel = "Over 3.5",
            primaryPercent = o35Pct,
            secondaryLabel = "Under 3.5",
            secondaryPercent = u35Pct,
            leanLabel = if (u35Pct >= 65) "Under likely" else "High scoring"
        )
    )

    val doubleChance = listOf(
        DoubleChanceMarket(
            label = "1X",
            subtitle = "${match.homeTeam.shortName} or draw",
            probabilityPercent = (ensHome + ensDraw).coerceIn(1, 99)
        ),
        DoubleChanceMarket(
            label = "12",
            subtitle = "No draw",
            probabilityPercent = (ensHome + ensAway).coerceIn(1, 99)
        ),
        DoubleChanceMarket(
            label = "X2",
            subtitle = "Draw or ${match.awayTeam.shortName}",
            probabilityPercent = (ensDraw + ensAway).coerceIn(1, 99)
        )
    )

    // --- 8) Winning Factors Breakdown ("What makes each team win") ---
    val winningFactors = buildWinningFactors(
        match = match,
        insights = insights,
        homeStanding = homeStanding,
        awayStanding = awayStanding,
        homeFormScore = homeFormScore,
        awayFormScore = awayFormScore,
        homeSquadAvg = homeSquadAvg,
        awaySquadAvg = awaySquadAvg,
        homeElo = homeElo,
        awayElo = awayElo
    )

    // --- 9) Model Agreement & Upset Risk ---
    val picks = listOf(dcOutcome.recommendedChoice, eloOutcome.recommendedChoice, poissonOutcome.recommendedChoice)
    val distinctPicks = picks.toSet().size
    val modelAgreementLabel = when (distinctPicks) {
        1 -> "All 3 agree"
        2 -> "2 of 3 agree"
        else -> "Mixed picks"
    }

    val favoriteProb = max(ensHome, ensAway)
    val upsetRiskLabel = when {
        ensDraw >= 28 -> "High draw chance"
        favoriteProb <= 44 -> "Close game"
        favoriteProb <= 58 -> "Upset possible"
        else -> "Clear favorite"
    }
    val underdog = if (ensHome >= ensAway) match.awayTeam.shortName else match.homeTeam.shortName
    val upsetRiskSummary = when {
        ensDraw >= 28 -> "Teams are evenly matched. Draw is $ensDraw%."
        favoriteProb <= 44 -> "Very tight gap (${abs(homeElo - awayElo)} rating pts). Anyone can win."
        favoriteProb <= 58 -> "$underdog can strike on the break if chances are missed."
        else -> "Favorite leads on form, goals, and strength."
    }

    val victoryPaths = buildVictoryPaths(match, insights, ensembleOutcome, homeElo, awayElo)

    val favName = when (ensembleOutcome.recommendedChoice) {
        PredictionChoice.HOME -> match.homeTeam.shortName
        PredictionChoice.AWAY -> match.awayTeam.shortName
        PredictionChoice.DRAW -> "Draw"
    }
    val edgeSummary = if (favName == "Draw") {
        "Close match. Expected goals: ${"%.1f".format(ensHomeXg + ensAwayXg)}."
    } else {
        "$favName leads by ${abs(ensHome - ensAway)}% (${"%.1f".format(ensHomeXg)} - ${"%.1f".format(ensAwayXg)} xG)."
    }

    val inputsUsed = buildList {
        add(if (standings.isNotEmpty()) "Table rank and goal difference" else "League scoring averages")
        add("Last 5 game results")
        add("Low-score draw fix (Dixon-Coles)")
        add(if (match.stats != null) "Match shots and xG" else "Team ratings and squad strength")
        add("Last ${insights.h2h.meetings.size} H2H games")
    }

    return MatchPredictionsBundle(
        ensemble = ensembleOutcome,
        models = listOf(ensembleOutcome, dcOutcome, eloOutcome, poissonOutcome),
        topScorelines = topScorelines,
        scoreMatrix = scoreMatrix5x5,
        markets = markets,
        doubleChance = doubleChance,
        bttsYesPct = bttsYesPct,
        over25Pct = o25Pct,
        homeCleanSheetPct = (homeCleanSheet * 100.0).toInt().coerceIn(3, 85),
        awayCleanSheetPct = (awayCleanSheet * 100.0).toInt().coerceIn(3, 85),
        expectedTotalGoals = ensHomeXg + ensAwayXg,
        winningFactors = winningFactors,
        victoryPaths = victoryPaths,
        modelAgreementLabel = modelAgreementLabel,
        upsetRiskLabel = upsetRiskLabel,
        upsetRiskSummary = upsetRiskSummary,
        homeElo = homeElo,
        awayElo = awayElo,
        edgeSummary = edgeSummary,
        inputsUsed = inputsUsed
    )
}

private fun buildWinningFactors(
    match: Match,
    insights: MatchInsightsBundle,
    homeStanding: StandingRow?,
    awayStanding: StandingRow?,
    homeFormScore: Float,
    awayFormScore: Float,
    homeSquadAvg: Float,
    awaySquadAvg: Float,
    homeElo: Int,
    awayElo: Int
): List<WinningFactor> {
    val homeName = match.homeTeam.shortName
    val awayName = match.awayTeam.shortName

    // 1. Home Advantage
    val homeAdvFactor = WinningFactor(
        title = "Home Ground",
        category = FactorCategory.HOME_ADVANTAGE,
        advantage = FactorAdvantage.HOME,
        balance = 0.42f,
        impactLabel = "High",
        evidence = "Playing at ${match.stadium} gives the hosts a clear boost.",
        homeMetric = "+14%",
        awayMetric = "Away"
    )

    // 2. Recent Form Momentum
    val formDiff = (homeFormScore - awayFormScore).coerceIn(-1f, 1f)
    val formAdv = when {
        formDiff > 0.08f -> FactorAdvantage.HOME
        formDiff < -0.08f -> FactorAdvantage.AWAY
        else -> FactorAdvantage.DRAW
    }
    val formFactor = WinningFactor(
        title = "Last 5 Form",
        category = FactorCategory.FORM,
        advantage = formAdv,
        balance = (formDiff * 1.45f).coerceIn(-1f, 1f),
        impactLabel = impactFromDiff(abs(formDiff), 0.25f, 0.12f),
        evidence = "${insights.homeForm.pointsLast5} pts vs ${insights.awayForm.pointsLast5} pts in recent games.",
        homeMetric = "${insights.homeForm.pointsLast5}/15",
        awayMetric = "${insights.awayForm.pointsLast5}/15"
    )

    // 3. Attack vs Defense Efficiency
    val homeNetAtkDef = insights.homeForm.goalsScoredAvg - insights.homeForm.goalsConcededAvg
    val awayNetAtkDef = insights.awayForm.goalsScoredAvg - insights.awayForm.goalsConcededAvg
    val atkDefDiff = (homeNetAtkDef - awayNetAtkDef).coerceIn(-2.5f, 2.5f) / 2.5f
    val atkFactor = WinningFactor(
        title = "Goals & Defense",
        category = FactorCategory.ATTACK_DEFENSE,
        advantage = when {
            atkDefDiff > 0.06f -> FactorAdvantage.HOME
            atkDefDiff < -0.06f -> FactorAdvantage.AWAY
            else -> FactorAdvantage.DRAW
        },
        balance = (atkDefDiff * 1.2f).coerceIn(-1f, 1f),
        impactLabel = impactFromDiff(abs(atkDefDiff), 0.35f, 0.15f),
        evidence = "$homeName scores ${"%.1f".format(insights.homeForm.goalsScoredAvg)} / game. $awayName scores ${"%.1f".format(insights.awayForm.goalsScoredAvg)} / game.",
        homeMetric = "${"%.1f".format(insights.homeForm.goalsScoredAvg)} GF",
        awayMetric = "${"%.1f".format(insights.awayForm.goalsScoredAvg)} GF"
    )

    // 4. Squad Quality / Elo Rating
    val eloBalance = ((homeElo - awayElo) / 220f).coerceIn(-1f, 1f)
    val squadFactor = WinningFactor(
        title = "Team Strength",
        category = FactorCategory.SQUAD_QUALITY,
        advantage = when {
            eloBalance > 0.08f -> FactorAdvantage.HOME
            eloBalance < -0.08f -> FactorAdvantage.AWAY
            else -> FactorAdvantage.DRAW
        },
        balance = eloBalance,
        impactLabel = impactFromDiff(abs(eloBalance), 0.40f, 0.18f),
        evidence = "Strength score: $homeElo vs $awayElo.",
        homeMetric = "$homeElo",
        awayMetric = "$awayElo"
    )

    // 5. Head-to-Head Edge
    val h2hGames = (insights.h2h.homeWins + insights.h2h.draws + insights.h2h.awayWins).coerceAtLeast(1)
    val h2hBalance = ((insights.h2h.homeWins - insights.h2h.awayWins).toFloat() / h2hGames).coerceIn(-1f, 1f)
    val h2hFactor = WinningFactor(
        title = "Head-to-Head",
        category = FactorCategory.HEAD_TO_HEAD,
        advantage = when {
            h2hBalance > 0.12f -> FactorAdvantage.HOME
            h2hBalance < -0.12f -> FactorAdvantage.AWAY
            else -> FactorAdvantage.DRAW
        },
        balance = h2hBalance,
        impactLabel = impactFromDiff(abs(h2hBalance), 0.45f, 0.20f),
        evidence = "Last $h2hGames meetings: ${insights.h2h.homeWins} - ${insights.h2h.draws} - ${insights.h2h.awayWins}.",
        homeMetric = "${insights.h2h.homeWins}W",
        awayMetric = "${insights.h2h.awayWins}W"
    )

    // 6. Control & Shot Creation
    val stats = match.stats
    val controlFactor = if (stats != null) {
        val possDiff = ((stats.homePossession - stats.awayPossession) / 36f).coerceIn(-1f, 1f)
        val shotDiff = ((stats.homeShotsOnTarget - stats.awayShotsOnTarget) / 8f).coerceIn(-1f, 1f)
        val bal = (possDiff * 0.45f + shotDiff * 0.55f).coerceIn(-1f, 1f)
        WinningFactor(
            title = "Ball & Chances",
            category = FactorCategory.XG_CONTROL,
            advantage = when {
                bal > 0.08f -> FactorAdvantage.HOME
                bal < -0.08f -> FactorAdvantage.AWAY
                else -> FactorAdvantage.DRAW
            },
            balance = bal,
            impactLabel = impactFromDiff(abs(bal), 0.35f, 0.16f),
            evidence = "${stats.homePossession}% vs ${stats.awayPossession}% ball. ${"%.1f".format(stats.homeXg)} vs ${"%.1f".format(stats.awayXg)} xG.",
            homeMetric = "${"%.1f".format(stats.homeXg)} xG",
            awayMetric = "${"%.1f".format(stats.awayXg)} xG"
        )
    } else {
        val bal = ((homeSquadAvg - awaySquadAvg) / 1.4f).coerceIn(-1f, 1f)
        WinningFactor(
            title = "Attack Threat",
            category = FactorCategory.XG_CONTROL,
            advantage = when {
                bal > 0.08f -> FactorAdvantage.HOME
                bal < -0.08f -> FactorAdvantage.AWAY
                else -> FactorAdvantage.DRAW
            },
            balance = bal,
            impactLabel = impactFromDiff(abs(bal), 0.32f, 0.15f),
            evidence = "Slightly better attack edge for ${if (bal >= 0f) homeName else awayName}.",
            homeMetric = "${"%.1f".format(homeSquadAvg)}",
            awayMetric = "${"%.1f".format(awaySquadAvg)}"
        )
    }

    // 7. Table Position & Stakes
    val tableFactor = if (homeStanding != null && awayStanding != null) {
        val rankDiff = (awayStanding.position - homeStanding.position).toFloat() // positive = home higher in table
        val bal = (rankDiff / 12f).coerceIn(-1f, 1f)
        WinningFactor(
            title = "Table Rank",
            category = FactorCategory.TABLE_MOMENTUM,
            advantage = when {
                rankDiff >= 2f -> FactorAdvantage.HOME
                rankDiff <= -2f -> FactorAdvantage.AWAY
                else -> FactorAdvantage.DRAW
            },
            balance = bal,
            impactLabel = impactFromDiff(abs(bal), 0.45f, 0.20f),
            evidence = "#${homeStanding.position} (${homeStanding.points} pts) vs #${awayStanding.position} (${awayStanding.points} pts).",
            homeMetric = "#${homeStanding.position}",
            awayMetric = "#${awayStanding.position}"
        )
    } else {
        null
    }

    return listOfNotNull(
        homeAdvFactor,
        formFactor,
        atkFactor,
        squadFactor,
        controlFactor,
        h2hFactor,
        tableFactor
    )
}

private fun buildVictoryPaths(
    match: Match,
    insights: MatchInsightsBundle,
    ensemble: ModelOutcome,
    homeElo: Int,
    awayElo: Int
): List<VictoryPath> {
    val home = match.homeTeam.shortName
    val away = match.awayTeam.shortName

    return listOf(
        VictoryPath(
            title = "How $home wins",
            advantage = FactorAdvantage.HOME,
            summary = "Push the pace early at ${match.stadium} and score first.",
            keyTrigger = if (insights.homeForm.goalsConcededAvg <= 1.0f) {
                "Stay tight at the back."
            } else {
                "Take early chances before halftime."
            }
        ),
        VictoryPath(
            title = "How $away wins",
            advantage = FactorAdvantage.AWAY,
            summary = "Defend well and attack fast on the counter.",
            keyTrigger = if (awayElo >= homeElo) {
                "Control the ball in midfield."
            } else {
                "Keep it level late and use set pieces."
            }
        ),
        VictoryPath(
            title = "Draw (${ensemble.drawProb}%)",
            advantage = FactorAdvantage.DRAW,
            summary = "Both sides play safe with few clear shots.",
            keyTrigger = "1-1 and 0-0 are most likely."
        )
    )
}

private fun estimateLeagueAvgGoals(leagueId: LeagueId): Float = when (leagueId) {
    LeagueId.BUNDESLIGA, LeagueId.EREDIVISIE, LeagueId.SWISS_SUPER, LeagueId.AUSTRIAN_BUNDES -> 1.54f
    LeagueId.PREMIER_LEAGUE, LeagueId.CHAMPIONS_LEAGUE, LeagueId.EUROPA_LEAGUE, LeagueId.MLS -> 1.46f
    LeagueId.SERIE_A, LeagueId.LIGUE_1, LeagueId.PRIMEIRA_LIGA, LeagueId.SUPER_LIG -> 1.38f
    LeagueId.LA_LIGA, LeagueId.ARGENTINA_PRIMERA, LeagueId.BRASILEIRAO, LeagueId.K_LEAGUE -> 1.29f
    else -> 1.39f
}

/**
 * Exponentially weighted form score in [0..1] where most recent match counts most.
 */
private fun recencyWeightedForm(results: List<String>): Float {
    if (results.isEmpty()) return 0.5f
    var weightedPoints = 0f
    var totalWeight = 0f
    results.forEachIndexed { idx, res ->
        val weight = 0.7f + idx * 0.2f // later items are newer
        val pts = when (res.uppercase()) {
            "W" -> 1.0f
            "D" -> 0.48f
            else -> 0.0f
        }
        weightedPoints += pts * weight
        totalWeight += weight
    }
    return (weightedPoints / totalWeight).coerceIn(0.05f, 0.98f)
}

private fun computeTeamElo(
    ppg: Float,
    gdPerGame: Float,
    formScore: Float,
    squadRating: Float,
    league: LeagueId,
    seed: String
): Int {
    val leagueBase = when (league) {
        LeagueId.PREMIER_LEAGUE, LeagueId.CHAMPIONS_LEAGUE -> 1680
        LeagueId.LA_LIGA, LeagueId.BUNDESLIGA, LeagueId.SERIE_A -> 1640
        LeagueId.LIGUE_1, LeagueId.EUROPA_LEAGUE, LeagueId.PRIMEIRA_LIGA, LeagueId.EREDIVISIE -> 1580
        else -> 1500
    }
    val jitter = (abs(seed.hashCode()) % 18) - 9
    val raw = leagueBase +
        (ppg - 1.38f) * 185f +
        gdPerGame * 52f +
        (formScore - 0.5f) * 110f +
        (squadRating - 7.1f) * 115f +
        jitter
    return raw.toInt().coerceIn(1280, 2040)
}

private fun poissonPmf(k: Int, lambda: Double): Double {
    var fact = 1.0
    for (i in 2..k) fact *= i
    return exp(-lambda) * lambda.pow(k) / fact
}

private fun buildPoissonMatrix(
    lambdaHome: Float,
    lambdaAway: Float,
    maxGoals: Int
): Array<DoubleArray> {
    val lH = lambdaHome.toDouble().coerceIn(0.15, 4.5)
    val lA = lambdaAway.toDouble().coerceIn(0.15, 4.5)
    val matrix = Array(maxGoals + 1) { DoubleArray(maxGoals + 1) }
    var sum = 0.0
    for (hg in 0..maxGoals) {
        val pH = poissonPmf(hg, lH)
        for (ag in 0..maxGoals) {
            val v = pH * poissonPmf(ag, lA)
            matrix[hg][ag] = v
            sum += v
        }
    }
    normalizeMatrix(matrix, sum)
    return matrix
}

/**
 * Applies the Dixon-Coles tau correlation correction for low-scoring outcomes (0-0, 1-0, 0-1, 1-1).
 */
private fun buildDixonColesMatrix(
    lambdaHome: Float,
    lambdaAway: Float,
    rho: Double,
    maxGoals: Int
): Array<DoubleArray> {
    val lH = lambdaHome.toDouble().coerceIn(0.15, 4.5)
    val lA = lambdaAway.toDouble().coerceIn(0.15, 4.5)
    val matrix = Array(maxGoals + 1) { DoubleArray(maxGoals + 1) }
    var sum = 0.0
    for (hg in 0..maxGoals) {
        val pH = poissonPmf(hg, lH)
        for (ag in 0..maxGoals) {
            val tau = when {
                hg == 0 && ag == 0 -> 1.0 - lH * lA * rho
                hg == 0 && ag == 1 -> 1.0 + lH * rho
                hg == 1 && ag == 0 -> 1.0 + lA * rho
                hg == 1 && ag == 1 -> 1.0 - rho
                else -> 1.0
            }.coerceAtLeast(0.05)
            val v = pH * poissonPmf(ag, lA) * tau
            matrix[hg][ag] = v
            sum += v
        }
    }
    normalizeMatrix(matrix, sum)
    return matrix
}

private fun normalizeMatrix(matrix: Array<DoubleArray>, sum: Double) {
    if (sum <= 0.0) return
    for (hg in matrix.indices) {
        for (ag in matrix[hg].indices) {
            matrix[hg][ag] /= sum
        }
    }
}

private fun extractOutcomeTotals(matrix: Array<DoubleArray>): Triple<Double, Double, Double> {
    var home = 0.0
    var draw = 0.0
    var away = 0.0
    for (hg in matrix.indices) {
        for (ag in matrix[hg].indices) {
            when {
                hg > ag -> home += matrix[hg][ag]
                hg == ag -> draw += matrix[hg][ag]
                else -> away += matrix[hg][ag]
            }
        }
    }
    return Triple(home, draw, away)
}

private fun sumMatrix(matrix: Array<DoubleArray>, predicate: (Int, Int) -> Boolean): Double {
    var acc = 0.0
    for (hg in matrix.indices) {
        for (ag in matrix[hg].indices) {
            if (predicate(hg, ag)) acc += matrix[hg][ag]
        }
    }
    return acc
}

private fun findMostLikelyScore(matrix: Array<DoubleArray>): Pair<Int, Int> {
    var bestHg = 1
    var bestAg = 0
    var bestP = -1.0
    for (hg in matrix.indices) {
        for (ag in matrix[hg].indices) {
            if (matrix[hg][ag] > bestP) {
                bestP = matrix[hg][ag]
                bestHg = hg
                bestAg = ag
            }
        }
    }
    return bestHg to bestAg
}

private fun normalizeTo100(h: Double, d: Double, a: Double): Triple<Int, Int, Int> {
    val total = (h + d + a).coerceAtLeast(1e-6)
    val hp = ((h / total) * 100.0).toInt().coerceIn(1, 98)
    val dp = ((d / total) * 100.0).toInt().coerceIn(1, 98 - hp)
    val ap = (100 - hp - dp).coerceAtLeast(1)
    return Triple(hp, dp, ap)
}

private fun normalizeTwo(a: Double, b: Double): Pair<Int, Int> {
    val total = (a + b).coerceAtLeast(1e-6)
    val ap = ((a / total) * 100.0).toInt().coerceIn(1, 99)
    return ap to (100 - ap)
}

private fun computeConfidence(h: Int, d: Int, a: Int): Int {
    val sorted = listOf(h, d, a).sortedDescending()
    val lead = sorted[0] - sorted[1]
    return min(95, max(44, (sorted[0] * 0.65f + lead * 0.72f + 16f).toInt()))
}

private fun confidenceTier(conf: Int): String = when {
    conf >= 76 -> "High"
    conf >= 60 -> "Medium"
    else -> "Close"
}

private fun impactFromDiff(absDiff: Float, highThreshold: Float, medThreshold: Float): String = when {
    absDiff >= highThreshold -> "High"
    absDiff >= medThreshold -> "Medium"
    else -> "Low"
}
