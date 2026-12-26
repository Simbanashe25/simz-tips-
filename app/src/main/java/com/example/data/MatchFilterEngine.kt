package com.example.data

import androidx.compose.runtime.Immutable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max

enum class FilterPreset(val label: String) {
    ALL("All"),
    BEST_VS_WORST("Best vs Worst"),
    BEST_VS_BEST("Best vs Best"),
    WORST_VS_WORST("Worst vs Worst"),
    HIGH_WIN_PROB("Heavy Fav"),
    ELO_GAP("Elo Gap"),
    H2H_EDGE("H2H Edge"),
    HIGH_GOALS("Goals 2.5+"),
    BTTS_YES("BTTS Yes")
}

enum class TeamConditionMode(val label: String) {
    ANY("Any"),
    BEST("Best form"),
    WORST("Worst form"),
    WINS("Wins"),
    LOSSES("Losses"),
    DRAWS("Draws"),
    PRED_PCT("Pred %")
}

enum class CountMatchType(val symbol: String, val label: String) {
    EXACT("=", "Exact"),
    AT_LEAST("≥", "At least"),
    AT_MOST("≤", "At most")
}

@Immutable
data class TeamFilterRule(
    val mode: TeamConditionMode = TeamConditionMode.ANY,
    val count: Int = 3,
    val percent: Int = 60,
    val matchType: CountMatchType = CountMatchType.EXACT
) {
    val isActive: Boolean get() = mode != TeamConditionMode.ANY

    fun chipLabel(): String = when (mode) {
        TeamConditionMode.ANY -> "Any team"
        TeamConditionMode.BEST -> "Best form"
        TeamConditionMode.WORST -> "Worst form"
        TeamConditionMode.WINS -> {
            val noun = if (count == 1) "win" else "wins"
            when (matchType) {
                CountMatchType.EXACT -> "$count $noun"
                CountMatchType.AT_LEAST -> "$count+ $noun"
                CountMatchType.AT_MOST -> "≤$count $noun"
            }
        }
        TeamConditionMode.LOSSES -> {
            val noun = if (count == 1) "loss" else "losses"
            when (matchType) {
                CountMatchType.EXACT -> "$count $noun"
                CountMatchType.AT_LEAST -> "$count+ $noun"
                CountMatchType.AT_MOST -> "≤$count $noun"
            }
        }
        TeamConditionMode.DRAWS -> {
            val noun = if (count == 1) "draw" else "draws"
            when (matchType) {
                CountMatchType.EXACT -> "$count $noun"
                CountMatchType.AT_LEAST -> "$count+ $noun"
                CountMatchType.AT_MOST -> "≤$count $noun"
            }
        }
        TeamConditionMode.PRED_PCT -> when (matchType) {
            CountMatchType.EXACT -> "$percent% pred"
            CountMatchType.AT_LEAST -> "$percent%+ pred"
            CountMatchType.AT_MOST -> "≤$percent% pred"
        }
    }

    fun matchesTeam(
        form: TeamFormSummary,
        winRate: Int,
        predProb: Int,
        tablePosition: Int?,
        leagueTeamCount: Int
    ): Boolean {
        return when (mode) {
            TeamConditionMode.ANY -> true
            TeamConditionMode.BEST -> isBestPerforming(form, winRate, tablePosition, leagueTeamCount)
            TeamConditionMode.WORST -> isWorstPerforming(form, winRate, tablePosition, leagueTeamCount)
            TeamConditionMode.WINS -> compareCount(form.wins, count, matchType)
            TeamConditionMode.LOSSES -> compareCount(form.losses, count, matchType)
            TeamConditionMode.DRAWS -> compareCount(form.draws, count, matchType)
            TeamConditionMode.PRED_PCT -> compareCount(predProb, percent, matchType)
        }
    }
}

private fun compareCount(actual: Int, target: Int, matchType: CountMatchType): Boolean =
    when (matchType) {
        CountMatchType.EXACT -> actual == target
        CountMatchType.AT_LEAST -> actual >= target
        CountMatchType.AT_MOST -> actual <= target
    }

private fun isBestPerforming(
    form: TeamFormSummary,
    winRate: Int,
    tablePosition: Int?,
    leagueTeamCount: Int
): Boolean {
    val topQuarter = tablePosition != null &&
        leagueTeamCount >= 6 &&
        tablePosition <= maxOf(3, leagueTeamCount / 4)
    return form.pointsLast5 >= 10 || form.wins >= 3 || winRate >= 60 || topQuarter
}

private fun isWorstPerforming(
    form: TeamFormSummary,
    winRate: Int,
    tablePosition: Int?,
    leagueTeamCount: Int
): Boolean {
    val bottomQuarter = tablePosition != null &&
        leagueTeamCount >= 6 &&
        tablePosition >= leagueTeamCount - maxOf(2, leagueTeamCount / 4) + 1
    return form.pointsLast5 <= 4 || form.losses >= 3 || winRate <= 28 || bottomQuarter
}

enum class StatusFilter(val label: String) {
    ALL("All"),
    LIVE("Live"),
    UPCOMING("Upcoming"),
    FINISHED("Finished")
}

enum class H2hBucket(val label: String) {
    ANY("Any"),
    ONE_SIDED("Dominant"),
    CLOSE("Close"),
    HIGH_SCORING("Goals 3+")
}

enum class EloGapBucket(val label: String) {
    ANY("Any"),
    CLOSE("< 60"),
    CLEAR("80+"),
    BIG("130+")
}

enum class WinProbBucket(val label: String, val minPercent: Int) {
    ANY("Any", 0),
    P50("50%+", 50),
    P60("60%+", 60),
    P70("70%+", 70),
    P80("80%+", 80)
}

enum class PredictionSide(val label: String) {
    ANY_TEAM("Either"),
    HOME("Home"),
    AWAY("Away"),
    BTTS("BTTS"),
    OVER_25("O 2.5")
}

enum class FilterSort(val label: String) {
    KICKOFF("Soonest"),
    WIN_PROB("Pred %"),
    CONTRAST("Best vs Worst"),
    WORST_FORM("Worst form"),
    ELO_GAP("Elo gap"),
    H2H_EDGE("H2H edge"),
    MOST_GOALS("Goals")
}

@Immutable
data class MatchFilterCriteria(
    val selectedDate: String? = null,
    val preset: FilterPreset = FilterPreset.ALL,
    val teamA: TeamFilterRule = TeamFilterRule(),
    val teamB: TeamFilterRule = TeamFilterRule(),
    val status: StatusFilter = StatusFilter.ALL,
    val h2h: H2hBucket = H2hBucket.ANY,
    val eloGap: EloGapBucket = EloGapBucket.ANY,
    val minWinProb: WinProbBucket = WinProbBucket.ANY,
    val predSide: PredictionSide = PredictionSide.ANY_TEAM,
    val sort: FilterSort = FilterSort.KICKOFF
) {
    val hasMatchupFilter: Boolean
        get() = teamA.isActive || teamB.isActive

    val activeTuneCount: Int
        get() = listOf(
            status != StatusFilter.ALL,
            h2h != H2hBucket.ANY,
            eloGap != EloGapBucket.ANY
        ).count { it }

    val hasAnyFilter: Boolean
        get() = selectedDate != null ||
            preset != FilterPreset.ALL ||
            hasMatchupFilter ||
            minWinProb != WinProbBucket.ANY ||
            activeTuneCount > 0 ||
            sort != FilterSort.KICKOFF
}

@Immutable
data class EvaluatedMatch(
    val match: Match,
    val homeForm: TeamFormSummary,
    val awayForm: TeamFormSummary,
    val h2h: MatchH2hSummary,
    val homeWinRate: Int,
    val awayWinRate: Int,
    val homePosition: Int?,
    val awayPosition: Int?,
    val leagueTeamCount: Int,
    val homeElo: Int,
    val awayElo: Int,
    val homePredProb: Int,
    val drawPredProb: Int,
    val awayPredProb: Int,
    val maxWinProb: Int,
    val favoriteShortName: String,
    val bttsYesProb: Int,
    val over25Pct: Int,
    val h2hDominancePct: Int,
    val h2hAvgGoals: Float,
    val expectedGoals: Float,
    val formBadgeText: String?,
    val formBadgeIsNegative: Boolean
) {
    val eloGap: Int get() = abs(homeElo - awayElo)
    val minFormPts: Int get() = minOf(homeForm.pointsLast5, awayForm.pointsLast5)
    val maxFormPts: Int get() = maxOf(homeForm.pointsLast5, awayForm.pointsLast5)
    val formContrast: Int get() = abs(homeForm.pointsLast5 - awayForm.pointsLast5)
    val minWinRate: Int get() = minOf(homeWinRate, awayWinRate)

    val homeIsBest: Boolean
        get() = isBestPerforming(homeForm, homeWinRate, homePosition, leagueTeamCount)
    val awayIsBest: Boolean
        get() = isBestPerforming(awayForm, awayWinRate, awayPosition, leagueTeamCount)
    val homeIsWorst: Boolean
        get() = isWorstPerforming(homeForm, homeWinRate, homePosition, leagueTeamCount)
    val awayIsWorst: Boolean
        get() = isWorstPerforming(awayForm, awayWinRate, awayPosition, leagueTeamCount)

    val isBestVsWorst: Boolean
        get() = (homeIsBest && awayIsWorst) || (awayIsBest && homeIsWorst)
    val isBestVsBest: Boolean
        get() = homeIsBest && awayIsBest
    val isWorstVsWorst: Boolean
        get() = homeIsWorst && awayIsWorst

    fun matchesTeamRuleOnHome(rule: TeamFilterRule): Boolean =
        rule.matchesTeam(homeForm, homeWinRate, homePredProb, homePosition, leagueTeamCount)

    fun matchesTeamRuleOnAway(rule: TeamFilterRule): Boolean =
        rule.matchesTeam(awayForm, awayWinRate, awayPredProb, awayPosition, leagueTeamCount)
}

fun evaluateMatches(
    matches: List<Match>,
    standingsProvider: (LeagueId) -> List<StandingRow>
): List<EvaluatedMatch> {
    val standingsCache = mutableMapOf<LeagueId, List<StandingRow>>()
    return matches.map { match ->
        val effectiveMatch = if (match.h2h != null) match else {
            match.copy(h2h = com.example.data.remote.computeH2hFromMatches(match, matches))
        }
        val standings = standingsCache.getOrPut(effectiveMatch.leagueId) { standingsProvider(effectiveMatch.leagueId) }
        val insights = buildMatchInsights(effectiveMatch, standings)
        val preds = buildMatchPredictions(effectiveMatch, standings, insights)

        val homeStanding = standings.find {
            it.team.id == match.homeTeam.id || it.team.name.equals(match.homeTeam.name, true)
        }
        val awayStanding = standings.find {
            it.team.id == match.awayTeam.id || it.team.name.equals(match.awayTeam.name, true)
        }

        val homeWinRate = if (homeStanding != null && homeStanding.played > 0) {
            ((homeStanding.won.toFloat() / homeStanding.played) * 100f).toInt()
        } else {
            ((insights.homeForm.wins.toFloat() / insights.homeForm.results.size.coerceAtLeast(1)) * 100f).toInt()
        }
        val awayWinRate = if (awayStanding != null && awayStanding.played > 0) {
            ((awayStanding.won.toFloat() / awayStanding.played) * 100f).toInt()
        } else {
            ((insights.awayForm.wins.toFloat() / insights.awayForm.results.size.coerceAtLeast(1)) * 100f).toInt()
        }

        val h2hGames = (insights.h2h.homeWins + insights.h2h.draws + insights.h2h.awayWins).coerceAtLeast(1)
        val h2hDom = ((max(insights.h2h.homeWins, insights.h2h.awayWins).toFloat() / h2hGames) * 100f).toInt()
        val h2hGoals = (insights.h2h.totalGoalsHome + insights.h2h.totalGoalsAway).toFloat() / h2hGames

        val favName = if (preds.ensemble.homeProb >= preds.ensemble.awayProb) {
            match.homeTeam.shortName
        } else {
            match.awayTeam.shortName
        }
        val maxWin = max(preds.ensemble.homeProb, preds.ensemble.awayProb)

        val homeBest = isBestPerforming(insights.homeForm, homeWinRate, homeStanding?.position, standings.size)
        val awayBest = isBestPerforming(insights.awayForm, awayWinRate, awayStanding?.position, standings.size)
        val homePoor = isWorstPerforming(insights.homeForm, homeWinRate, homeStanding?.position, standings.size)
        val awayPoor = isWorstPerforming(insights.awayForm, awayWinRate, awayStanding?.position, standings.size)

        val (badge, isNeg) = when {
            homeBest && awayPoor -> "${match.homeTeam.shortName} hot vs ${match.awayTeam.shortName} slump" to false
            awayBest && homePoor -> "${match.awayTeam.shortName} hot vs ${match.homeTeam.shortName} slump" to false
            homePoor && awayPoor -> "Both struggling" to true
            homeBest && awayBest -> "Top form duel" to false
            homePoor -> "${match.homeTeam.shortName}: ${insights.homeForm.losses}L in ${insights.homeForm.results.size.coerceAtLeast(1)}" to true
            awayPoor -> "${match.awayTeam.shortName}: ${insights.awayForm.losses}L in ${insights.awayForm.results.size.coerceAtLeast(1)}" to true
            homeBest -> "${match.homeTeam.shortName}: ${insights.homeForm.wins}W in ${insights.homeForm.results.size.coerceAtLeast(1)}" to false
            awayBest -> "${match.awayTeam.shortName}: ${insights.awayForm.wins}W in ${insights.awayForm.results.size.coerceAtLeast(1)}" to false
            else -> null to false
        }

        EvaluatedMatch(
            match = match,
            homeForm = insights.homeForm,
            awayForm = insights.awayForm,
            h2h = insights.h2h,
            homeWinRate = homeWinRate,
            awayWinRate = awayWinRate,
            homePosition = homeStanding?.position,
            awayPosition = awayStanding?.position,
            leagueTeamCount = standings.size,
            homeElo = preds.homeElo,
            awayElo = preds.awayElo,
            homePredProb = preds.ensemble.homeProb,
            drawPredProb = preds.ensemble.drawProb,
            awayPredProb = preds.ensemble.awayProb,
            maxWinProb = maxWin,
            favoriteShortName = favName,
            bttsYesProb = preds.bttsYesPct,
            over25Pct = preds.over25Pct,
            h2hDominancePct = h2hDom,
            h2hAvgGoals = h2hGoals,
            expectedGoals = preds.expectedTotalGoals,
            formBadgeText = badge,
            formBadgeIsNegative = isNeg
        )
    }
}

fun applyMatchFilters(
    items: List<EvaluatedMatch>,
    criteria: MatchFilterCriteria,
    todayIso: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
): List<EvaluatedMatch> {
    val filtered = items.filter { em ->
        val dateOk = criteria.selectedDate == null ||
            em.match.matchDateIso == criteria.selectedDate ||
            (em.match.matchDateIso.isBlank() && criteria.selectedDate == todayIso && em.match.isToday)

        val presetOk = when (criteria.preset) {
            FilterPreset.ALL -> true
            FilterPreset.BEST_VS_WORST -> em.isBestVsWorst
            FilterPreset.BEST_VS_BEST -> em.isBestVsBest
            FilterPreset.WORST_VS_WORST -> em.isWorstVsWorst
            FilterPreset.HIGH_WIN_PROB -> em.maxWinProb >= 62
            FilterPreset.ELO_GAP -> em.eloGap >= 100
            FilterPreset.H2H_EDGE -> em.h2hDominancePct >= 60
            FilterPreset.HIGH_GOALS -> em.over25Pct >= 60
            FilterPreset.BTTS_YES -> em.bttsYesProb >= 58
        }

        val matchupOk = when {
            !criteria.teamA.isActive && !criteria.teamB.isActive -> true
            criteria.teamA.isActive && !criteria.teamB.isActive ->
                em.matchesTeamRuleOnHome(criteria.teamA) || em.matchesTeamRuleOnAway(criteria.teamA)
            !criteria.teamA.isActive && criteria.teamB.isActive ->
                em.matchesTeamRuleOnHome(criteria.teamB) || em.matchesTeamRuleOnAway(criteria.teamB)
            else ->
                (em.matchesTeamRuleOnHome(criteria.teamA) && em.matchesTeamRuleOnAway(criteria.teamB)) ||
                    (em.matchesTeamRuleOnHome(criteria.teamB) && em.matchesTeamRuleOnAway(criteria.teamA))
        }

        val statusOk = when (criteria.status) {
            StatusFilter.ALL -> true
            StatusFilter.LIVE -> em.match.status == MatchStatus.LIVE
            StatusFilter.UPCOMING -> em.match.status == MatchStatus.UPCOMING
            StatusFilter.FINISHED -> em.match.status == MatchStatus.FINISHED
        }

        val h2hTotal = em.h2h.homeWins + em.h2h.draws + em.h2h.awayWins
        val h2hOk = when (criteria.h2h) {
            H2hBucket.ANY -> true
            H2hBucket.ONE_SIDED -> h2hTotal > 0 && em.h2hDominancePct >= 60
            H2hBucket.CLOSE -> h2hTotal > 0 && em.h2hDominancePct <= 50
            H2hBucket.HIGH_SCORING -> h2hTotal > 0 && em.h2hAvgGoals >= 3.0f
        }

        val eloOk = when (criteria.eloGap) {
            EloGapBucket.ANY -> true
            EloGapBucket.CLOSE -> em.eloGap < 60
            EloGapBucket.CLEAR -> em.eloGap >= 80
            EloGapBucket.BIG -> em.eloGap >= 130
        }

        val minP = criteria.minWinProb.minPercent
        val probOk = if (minP <= 0) true else when (criteria.predSide) {
            PredictionSide.ANY_TEAM -> em.homePredProb >= minP || em.awayPredProb >= minP
            PredictionSide.HOME -> em.homePredProb >= minP
            PredictionSide.AWAY -> em.awayPredProb >= minP
            PredictionSide.BTTS -> em.bttsYesProb >= minP
            PredictionSide.OVER_25 -> em.over25Pct >= minP
        }

        dateOk && presetOk && matchupOk && statusOk && h2hOk && eloOk && probOk
    }

    return when (criteria.sort) {
        FilterSort.KICKOFF -> filtered.sortedWith(
            compareBy<EvaluatedMatch>({ if (it.match.isToday) 0 else 1 }, { it.match.kickoffEpochMillis })
        )
        FilterSort.CONTRAST -> filtered.sortedByDescending { it.formContrast * 100 + it.eloGap }
        FilterSort.WORST_FORM -> filtered.sortedBy { it.minFormPts * 100 + it.minWinRate }
        FilterSort.ELO_GAP -> filtered.sortedByDescending { it.eloGap }
        FilterSort.WIN_PROB -> filtered.sortedByDescending {
            when (criteria.predSide) {
                PredictionSide.ANY_TEAM -> it.maxWinProb
                PredictionSide.HOME -> it.homePredProb
                PredictionSide.AWAY -> it.awayPredProb
                PredictionSide.BTTS -> it.bttsYesProb
                PredictionSide.OVER_25 -> it.over25Pct
            }
        }
        FilterSort.H2H_EDGE -> filtered.sortedByDescending { it.h2hDominancePct }
        FilterSort.MOST_GOALS -> filtered.sortedByDescending { it.expectedGoals }
    }
}
