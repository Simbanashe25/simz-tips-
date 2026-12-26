package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class PitchApiEnvelope<T>(
    val data: T? = null,
    val error: PitchApiError? = null
)

@JsonClass(generateAdapter = true)
data class PitchApiError(
    val code: String? = null,
    val message: String? = null
)

@JsonClass(generateAdapter = true)
data class PitchLeaguesData(
    val leagues: List<PitchLeagueDto>? = null
)

@JsonClass(generateAdapter = true)
data class PitchLeagueDto(
    val id: String? = null,
    val name: String? = null,
    @Json(name = "country_code") val countryCode: String? = null,
    @Json(name = "image_url") val imageUrl: String? = null,
    val seasons: List<String>? = null,
    val season: String? = null,
    @Json(name = "is_free") val isFree: Boolean? = null
)

@JsonClass(generateAdapter = true)
data class PitchMatchesData(
    val league: PitchLeagueRef? = null,
    val date: String? = null,
    val matches: List<PitchMatchDto>? = null
)

@JsonClass(generateAdapter = true)
data class PitchLeagueRef(
    val id: String? = null,
    val name: String? = null,
    val season: String? = null,
    @Json(name = "country_code") val countryCode: String? = null,
    @Json(name = "image_url") val imageUrl: String? = null
)

@JsonClass(generateAdapter = true)
data class PitchTeamRef(
    val id: String? = null,
    val name: String? = null,
    @Json(name = "short_name") val shortName: String? = null,
    val code: String? = null,
    @Json(name = "image_url") val imageUrl: String? = null,
    @Json(name = "logo_url") val logoUrl: String? = null,
    val score: Int? = null
) {
    val resolvedLogoUrl: String?
        get() = imageUrl?.takeIf { it.isNotBlank() }
            ?: logoUrl?.takeIf { it.isNotBlank() }
}

@JsonClass(generateAdapter = true)
data class PitchPlayerRef(
    val id: String? = null,
    val name: String? = null,
    @Json(name = "image_url") val imageUrl: String? = null,
    @Json(name = "position_id") val positionId: Int? = null
)

@JsonClass(generateAdapter = true)
data class PitchMatchDto(
    val id: String? = null,
    val league: PitchLeagueRef? = null,
    @Json(name = "league_id") val leagueId: String? = null,
    @Json(name = "league_name") val leagueName: String? = null,
    val season: String? = null,
    val round: String? = null,
    @Json(name = "round_name") val roundName: String? = null,
    val date: String? = null,
    @Json(name = "time_utc") val timeUtc: String? = null,
    @Json(name = "kickoff") val kickoff: String? = null,
    @Json(name = "start_time") val startTime: String? = null,
    val status: String? = null,
    val minute: Int? = null,
    val venue: String? = null,
    val stadium: String? = null,
    val referee: String? = null,
    val attendance: String? = null,
    val weather: String? = null,
    @Json(name = "home_team") val homeTeam: PitchTeamRef? = null,
    @Json(name = "away_team") val awayTeam: PitchTeamRef? = null,
    @Json(name = "score_home") val scoreHome: Int? = null,
    @Json(name = "score_away") val scoreAway: Int? = null
) {
    val resolvedKickoffRaw: String?
        get() = timeUtc?.takeIf { it.isNotBlank() }
            ?: kickoff?.takeIf { it.isNotBlank() }
            ?: startTime?.takeIf { it.isNotBlank() }
            ?: date?.takeIf { it.isNotBlank() }

    val resolvedRound: String?
        get() = roundName?.takeIf { it.isNotBlank() } ?: round?.takeIf { it.isNotBlank() }

    val resolvedHomeScore: Int?
        get() = scoreHome ?: homeTeam?.score

    val resolvedAwayScore: Int?
        get() = scoreAway ?: awayTeam?.score
}

@JsonClass(generateAdapter = true)
data class PitchEventsData(
    @Json(name = "match_id") val matchId: String? = null,
    val events: List<PitchEventDto>? = null
)

@JsonClass(generateAdapter = true)
data class PitchEventDto(
    val id: String? = null,
    val minute: Int? = null,
    @Json(name = "minute_added") val minuteAdded: Int? = null,
    val period: String? = null,
    @Json(name = "event_type") val eventType: String? = null,
    val type: String? = null,
    @Json(name = "team_id") val teamId: String? = null,
    @Json(name = "is_home") val isHome: Boolean? = null,
    val side: String? = null,
    val player: PitchPlayerRef? = null,
    @Json(name = "player_name") val playerName: String? = null,
    @Json(name = "sub_in_player") val subInPlayer: PitchPlayerRef? = null,
    @Json(name = "assist_name") val assistName: String? = null,
    @Json(name = "is_penalty") val isPenalty: Boolean? = null,
    @Json(name = "is_own_goal") val isOwnGoal: Boolean? = null
)

@JsonClass(generateAdapter = true)
data class PitchStatsData(
    @Json(name = "match_id") val matchId: String? = null,
    val periods: List<PitchStatsPeriodDto>? = null,
    val stats: List<PitchStatItemDto>? = null
)

@JsonClass(generateAdapter = true)
data class PitchStatsPeriodDto(
    val period: String? = null,
    val groups: List<PitchStatsGroupDto>? = null
)

@JsonClass(generateAdapter = true)
data class PitchStatsGroupDto(
    @Json(name = "group_name") val groupName: String? = null,
    val name: String? = null,
    val title: String? = null,
    val items: List<PitchStatItemDto>? = null
)

@JsonClass(generateAdapter = true)
data class PitchStatItemDto(
    val title: String? = null,
    val name: String? = null,
    val key: String? = null,
    val label: String? = null,
    val home: String? = null,
    val away: String? = null,
    @Json(name = "format_type") val formatType: String? = null,
    @Json(name = "home_value") val homeValue: Double? = null,
    @Json(name = "away_value") val awayValue: Double? = null
)

/**
 * Matches PitchAPI's OpenAPI schema for GET /v1/matches/{id}/h2h and common variants:
 * { match_id, home_team, away_team, home_wins, draws, away_wins, total_matches, recent_matches[], summary }
 */
@JsonClass(generateAdapter = true)
data class PitchH2hSummaryDto(
    @Json(name = "home_wins") val homeWins: Int? = null,
    val draws: Int? = null,
    @Json(name = "away_wins") val awayWins: Int? = null,
    @Json(name = "team1_wins") val team1Wins: Int? = null,
    @Json(name = "team2_wins") val team2Wins: Int? = null,
    @Json(name = "total_matches") val totalMatches: Int? = null
)

@JsonClass(generateAdapter = true)
data class PitchScoreDto(
    val home: Int? = null,
    val away: Int? = null,
    @Json(name = "home_score") val homeScore: Int? = null,
    @Json(name = "away_score") val awayScore: Int? = null
)

@JsonClass(generateAdapter = true)
data class PitchH2hData(
    @Json(name = "match_id") val matchId: String? = null,
    @Json(name = "home_team") val homeTeam: PitchTeamRef? = null,
    @Json(name = "away_team") val awayTeam: PitchTeamRef? = null,
    @Json(name = "home_wins") val homeWins: Int? = null,
    val draws: Int? = null,
    @Json(name = "away_wins") val awayWins: Int? = null,
    @Json(name = "team1_wins") val team1Wins: Int? = null,
    @Json(name = "team2_wins") val team2Wins: Int? = null,
    @Json(name = "total_matches") val totalMatches: Int? = null,
    val summary: PitchH2hSummaryDto? = null,
    @Json(name = "recent_matches") val recentMatches: List<PitchH2hMeetingDto>? = null,
    val history: List<PitchH2hMeetingDto>? = null,
    val matches: List<PitchH2hMeetingDto>? = null,
    val meetings: List<PitchH2hMeetingDto>? = null,
    val h2h: List<PitchH2hMeetingDto>? = null,
    @Json(name = "past_meetings") val pastMeetings: List<PitchH2hMeetingDto>? = null,
    @Json(name = "previous_matches") val previousMatches: List<PitchH2hMeetingDto>? = null,
    val fixtures: List<PitchH2hMeetingDto>? = null
) {
    val resolvedHomeWins: Int?
        get() = homeWins ?: team1Wins ?: summary?.homeWins ?: summary?.team1Wins

    val resolvedDraws: Int?
        get() = draws ?: summary?.draws

    val resolvedAwayWins: Int?
        get() = awayWins ?: team2Wins ?: summary?.awayWins ?: summary?.team2Wins

    val resolvedHistory: List<PitchH2hMeetingDto>
        get() = listOfNotNull(
            recentMatches,
            history,
            meetings,
            matches,
            h2h,
            pastMeetings,
            previousMatches,
            fixtures
        ).firstOrNull { it.isNotEmpty() }.orEmpty()
}

@JsonClass(generateAdapter = true)
data class PitchH2hMeetingDto(
    val id: String? = null,
    val date: String? = null,
    @Json(name = "time_utc") val timeUtc: String? = null,
    @Json(name = "kickoff") val kickoff: String? = null,
    val league: PitchLeagueRef? = null,
    @Json(name = "league_name") val leagueName: String? = null,
    val competition: String? = null,
    val finished: Boolean? = null,
    val status: String? = null,
    val home: PitchTeamRef? = null,
    val away: PitchTeamRef? = null,
    @Json(name = "home_team") val homeTeam: PitchTeamRef? = null,
    @Json(name = "away_team") val awayTeam: PitchTeamRef? = null,
    @Json(name = "score_home") val scoreHome: Int? = null,
    @Json(name = "score_away") val scoreAway: Int? = null,
    @Json(name = "home_score") val homeScore: Int? = null,
    @Json(name = "away_score") val awayScore: Int? = null,
    @Json(name = "goals_home") val goalsHome: Int? = null,
    @Json(name = "goals_away") val goalsAway: Int? = null,
    val score: PitchScoreDto? = null,
    val goals: PitchScoreDto? = null
) {
    val resolvedHomeTeam: PitchTeamRef? get() = home ?: homeTeam
    val resolvedAwayTeam: PitchTeamRef? get() = away ?: awayTeam

    val resolvedDateRaw: String?
        get() = timeUtc?.takeIf { it.isNotBlank() }
            ?: date?.takeIf { it.isNotBlank() }
            ?: kickoff?.takeIf { it.isNotBlank() }

    val resolvedHomeScore: Int?
        get() = scoreHome
            ?: homeScore
            ?: goalsHome
            ?: resolvedHomeTeam?.score
            ?: score?.home
            ?: score?.homeScore
            ?: goals?.home
            ?: goals?.homeScore

    val resolvedAwayScore: Int?
        get() = scoreAway
            ?: awayScore
            ?: goalsAway
            ?: resolvedAwayTeam?.score
            ?: score?.away
            ?: score?.awayScore
            ?: goals?.away
            ?: goals?.awayScore

    val isPlayed: Boolean
        get() = when {
            finished == false -> false
            resolvedHomeScore == null || resolvedAwayScore == null -> false
            finished == true -> true
            else -> {
                val s = status?.lowercase().orEmpty().trim()
                val isUnplayed = s.contains("sched") ||
                    s.contains("not_start") ||
                    s == "ns" ||
                    s.contains("upcoming") ||
                    s.contains("fixture") ||
                    s == "tbd" ||
                    s.contains("postpon") ||
                    s.contains("cancel") ||
                    s.contains("abandon")
                !isUnplayed
            }
        }
}

@JsonClass(generateAdapter = true)
data class PitchLineupsData(
    @Json(name = "match_id") val matchId: String? = null,
    val home: PitchTeamLineupDto? = null,
    val away: PitchTeamLineupDto? = null
)

@JsonClass(generateAdapter = true)
data class PitchTeamLineupDto(
    val formation: String? = null,
    val confirmed: Boolean? = null,
    @Json(name = "lineup_type") val lineupType: String? = null,
    val starters: List<PitchLineupPlayerDto>? = null,
    val subs: List<PitchLineupPlayerDto>? = null,
    @Json(name = "starting_xi") val startingXi: List<PitchLineupPlayerDto>? = null,
    val players: List<PitchLineupPlayerDto>? = null
) {
    val resolvedStarters: List<PitchLineupPlayerDto>
        get() = starters?.takeIf { it.isNotEmpty() }
            ?: startingXi?.takeIf { it.isNotEmpty() }
            ?: players.orEmpty()
}

@JsonClass(generateAdapter = true)
data class PitchLineupPlayerDto(
    @Json(name = "player_id") val playerId: String? = null,
    val id: String? = null,
    val name: String? = null,
    @Json(name = "player_name") val playerName: String? = null,
    @Json(name = "shirt_number") val shirtNumber: String? = null,
    val number: Int? = null,
    @Json(name = "position_id") val positionId: Int? = null,
    val position: String? = null,
    @Json(name = "is_captain") val isCaptain: Boolean? = null,
    val rating: Double? = null
)
