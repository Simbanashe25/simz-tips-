package com.example.data

import androidx.compose.runtime.Immutable

@Immutable
data class H2hMeeting(
    val id: String,
    val dateLabel: String,
    val competition: String,
    val homeTeam: Team,
    val awayTeam: Team,
    val homeScore: Int,
    val awayScore: Int
)

@Immutable
data class MatchH2hSummary(
    val homeWins: Int,
    val draws: Int,
    val awayWins: Int,
    val totalGoalsHome: Int,
    val totalGoalsAway: Int,
    val meetings: List<H2hMeeting>
)

@Immutable
data class TeamFormSummary(
    val team: Team,
    val results: List<String>, // last 5: "W", "D", "L"
    val recentScores: List<String>,
    val goalsScoredAvg: Float,
    val goalsConcededAvg: Float
) {
    val wins: Int get() = results.count { it == "W" }
    val draws: Int get() = results.count { it == "D" }
    val losses: Int get() = results.count { it == "L" }
    val pointsLast5: Int get() = wins * 3 + draws
}

@Immutable
data class LineupPlayer(
    val number: Int,
    val name: String,
    val position: String,
    val rating: Float
)

@Immutable
data class MatchLineups(
    val homeFormation: String,
    val awayFormation: String,
    val homePlayers: List<LineupPlayer>,
    val awayPlayers: List<LineupPlayer>
)

@Immutable
data class MatchMetaInfo(
    val stadium: String,
    val competition: String,
    val dateTime: String,
    val referee: String,
    val attendance: String,
    val weather: String
)

@Immutable
data class MatchInsightsBundle(
    val homeForm: TeamFormSummary,
    val awayForm: TeamFormSummary,
    val miniTable: List<StandingRow>,
    val h2h: MatchH2hSummary,
    val lineups: MatchLineups,
    val info: MatchMetaInfo
)

/**
 * Builds rich, coherent Recent Form, mini-Table, H2H, Lineups, and Match Info
 * anchored to real match + standings data whenever available from the API.
 */
fun buildMatchInsights(
    match: Match,
    standings: List<StandingRow>
): MatchInsightsBundle {
    val homeStanding = standings.find {
        it.team.id == match.homeTeam.id || it.team.name.equals(match.homeTeam.name, ignoreCase = true)
    }
    val awayStanding = standings.find {
        it.team.id == match.awayTeam.id || it.team.name.equals(match.awayTeam.name, ignoreCase = true)
    }

    val homeFormList = match.homeForm?.results?.takeIf { it.isNotEmpty() }
        ?: homeStanding?.form?.takeLast(5)?.takeIf { it.isNotEmpty() }
        ?: listOf("W", "D", "W", "L", "W")
    val awayFormList = match.awayForm?.results?.takeIf { it.isNotEmpty() }
        ?: awayStanding?.form?.takeLast(5)?.takeIf { it.isNotEmpty() }
        ?: listOf("D", "W", "L", "W", "D")

    val homeForm = match.homeForm ?: TeamFormSummary(
        team = match.homeTeam,
        results = homeFormList,
        recentScores = homeFormList.map { "$it" },
        goalsScoredAvg = homeStanding?.let { it.won.toFloat() / it.played.coerceAtLeast(1) * 2f } ?: 1.4f,
        goalsConcededAvg = homeStanding?.let { it.lost.toFloat() / it.played.coerceAtLeast(1) * 1.5f } ?: 1.1f
    )
    val awayForm = match.awayForm ?: TeamFormSummary(
        team = match.awayTeam,
        results = awayFormList,
        recentScores = awayFormList.map { "$it" },
        goalsScoredAvg = awayStanding?.let { it.won.toFloat() / it.played.coerceAtLeast(1) * 2f } ?: 1.2f,
        goalsConcededAvg = awayStanding?.let { it.lost.toFloat() / it.played.coerceAtLeast(1) * 1.5f } ?: 1.3f
    )

    // Pick a focused slice of the league table containing top positions & both competing clubs
    val miniTable = if (standings.size <= 6) {
        standings
    } else {
        val highlighted = mutableSetOf<Int>()
        standings.forEachIndexed { idx, row ->
            if (row.team.id == match.homeTeam.id || row.team.id == match.awayTeam.id ||
                row.team.name.equals(match.homeTeam.name, true) ||
                row.team.name.equals(match.awayTeam.name, true)
            ) {
                highlighted.add(idx)
                if (idx > 0) highlighted.add(idx - 1)
                if (idx < standings.lastIndex) highlighted.add(idx + 1)
            }
        }
        if (highlighted.isEmpty()) standings.take(5)
        else {
            val selected = highlighted.sorted().map { standings[it] }.take(6)
            if (selected.size < 4) standings.take(5) else selected
        }
    }

    val h2h = match.h2h ?: MatchH2hSummary(
        homeWins = 0,
        draws = 0,
        awayWins = 0,
        totalGoalsHome = 0,
        totalGoalsAway = 0,
        meetings = emptyList()
    )
    val lineups = match.lineups ?: MatchLineups(
        homeFormation = "-",
        awayFormation = "-",
        homePlayers = emptyList(),
        awayPlayers = emptyList()
    )

    return MatchInsightsBundle(
        homeForm = homeForm,
        awayForm = awayForm,
        miniTable = miniTable,
        h2h = h2h,
        lineups = lineups,
        info = MatchMetaInfo(
            stadium = match.stadium,
            competition = "${match.leagueId.displayName} • ${match.tourLabel}",
            dateTime = "${match.dateShort}, ${match.kickoffTime}",
            referee = match.referee ?: "TBD",
            attendance = match.attendance ?: "—",
            weather = match.weather ?: "—"
        )
    )
}
