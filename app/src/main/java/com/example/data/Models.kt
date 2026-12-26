package com.example.data

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class LeagueId(
    val displayName: String,
    val shortName: String,
    val accentColor: Color,
    val apiCode: String,
    val badgeCode: String,
    val country: String
) {
    PREMIER_LEAGUE("Barclays Premier League", "BPL", Color(0xFF3D195B), "epl", "PL", "England"),
    LA_LIGA("La Liga", "La Liga", Color(0xFFFF4B44), "laliga", "LL", "Spain"),
    SERIE_A("Serie A", "Serie A", Color(0xFF0052A5), "seriea", "SA", "Italy"),
    BUNDESLIGA("Bundesliga", "Bundesliga", Color(0xFFD20515), "bundesliga", "BL", "Germany"),
    LIGUE_1("Ligue 1", "Ligue 1", Color(0xFF091C3E), "ligue1", "L1", "France"),
    CHAMPIONS_LEAGUE("UEFA Champions League", "UCL", Color(0xFF0E1E5B), "ucl", "CL", "Europe"),
    EUROPA_LEAGUE("UEFA Europa League", "UEL", Color(0xFFF36F21), "uel", "EL", "Europe"),
    CONFERENCE_LEAGUE("UEFA Conference League", "UECL", Color(0xFF00C853), "uecl", "EC", "Europe"),
    EREDIVISIE("Eredivisie", "Eredivisie", Color(0xFFE3611F), "eredivisie", "NL", "Netherlands"),
    PRIMEIRA_LIGA("Liga Portugal", "Liga PT", Color(0xFF006633), "primeiraliga", "PT", "Portugal"),
    CHAMPIONSHIP("EFL Championship", "EFL", Color(0xFF1E3A8A), "championship", "CH", "England"),
    MLS("Major League Soccer", "MLS", Color(0xFF0B2240), "mls", "ML", "USA"),
    BRASILEIRAO("Brasileirao Serie A", "Serie A BR", Color(0xFF009C3B), "brasileirao", "BR", "Brazil"),
    ARGENTINA_PRIMERA("Liga Profesional", "Liga AR", Color(0xFF38A3E8), "argentina", "AR", "Argentina"),
    SCOTTISH_PREM("Scottish Premiership", "SPFL", Color(0xFF002F6C), "spfl", "SC", "Scotland"),
    SUPER_LIG("Super Lig", "Super Lig", Color(0xFFE30A17), "superlig", "TR", "Turkey"),
    BELGIAN_PRO("Belgian Pro League", "Pro League", Color(0xFF1F2937), "proleague", "BE", "Belgium"),
    LIGA_MX("Liga MX", "Liga MX", Color(0xFF006847), "ligamx", "MX", "Mexico"),
    SAUDI_PRO("Saudi Pro League", "Saudi Pro", Color(0xFF006C35), "saudipro", "SA", "Saudi Arabia"),
    J_LEAGUE("J1 League", "J1", Color(0xFFB91C1C), "jleague", "J1", "Japan"),
    K_LEAGUE("K League 1", "K1", Color(0xFF0F172A), "kleague", "K1", "South Korea"),
    SWISS_SUPER("Swiss Super League", "Swiss SL", Color(0xFFDC2626), "swiss", "SL", "Switzerland"),
    AUSTRIAN_BUNDES("Austrian Bundesliga", "AT BL", Color(0xFFC8102E), "austria", "AT", "Austria"),
    FA_CUP("FA Cup", "FA Cup", Color(0xFF991B1B), "facup", "FA", "England"),
    OTHER("Football", "Other", Color(0xFF00C853), "football", "FC", "World")
}

@Immutable
data class Team(
    val id: String,
    val name: String,
    val shortName: String,
    val code: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color = Color.White,
    val crestStyle: CrestStyle = CrestStyle.SHIELD,
    val logoUrl: String? = null
)

enum class CrestStyle {
    CIRCLE, SHIELD, DIAMOND, HEXAGON, MONOGRAM, STRIPES
}

enum class MatchStatus {
    FINISHED, LIVE, UPCOMING
}

enum class PredictionChoice {
    HOME, DRAW, AWAY
}

enum class RankTrend {
    UP, DOWN, FLAT
}

enum class TableFilter(val label: String) {
    FULL("Full"),
    HOME("Home"),
    AWAY("Away"),
    FORM("Form")
}

@Immutable
data class GoalEvent(
    val id: String,
    val minute: Int,
    val playerName: String,
    val assistBy: String? = null,
    val isHomeTeam: Boolean,
    val isPenalty: Boolean = false,
    val isYellowCard: Boolean = false,
    val isRedCard: Boolean = false
)

@Immutable
data class MatchStats(
    val homePossession: Int,
    val awayPossession: Int,
    val homeShots: Int,
    val awayShots: Int,
    val homeShotsOnTarget: Int,
    val awayShotsOnTarget: Int,
    val homeCorners: Int,
    val awayCorners: Int,
    val homeFouls: Int,
    val awayFouls: Int,
    val homeXg: Float,
    val awayXg: Float,
    val homePasses: Int,
    val awayPasses: Int
)

@Immutable
data class SquadRating(
    val label: String,
    val homeValue: Float,
    val awayValue: Float
)

@Immutable
data class PredictionVotes(
    val homeVotes: Int,
    val drawVotes: Int,
    val awayVotes: Int,
    val modelConfidence: String = "High",
    val predictedScore: String = "2 - 0",
    val tipsterSummary: String = "Strong home form and attacking efficiency favor the hosts."
) {
    val totalVotes: Int get() = (homeVotes + drawVotes + awayVotes).coerceAtLeast(1)

    val homePercent: Int
        get() = ((homeVotes.toFloat() / totalVotes) * 100f).toInt()

    val drawPercent: Int
        get() = ((drawVotes.toFloat() / totalVotes) * 100f).toInt()

    val awayPercent: Int
        get() = (100 - homePercent - drawPercent).coerceAtLeast(0)
}

@Immutable
data class LeagueSummary(
    val leagueId: LeagueId,
    val remoteId: String? = null,
    val name: String = leagueId.displayName,
    val shortName: String = leagueId.shortName,
    val country: String = leagueId.country,
    val logoUrl: String? = null
)

@Immutable
data class Match(
    val id: String,
    val leagueId: LeagueId,
    val tourLabel: String,
    val dateGroupLabel: String,
    val dateShort: String,
    val kickoffTime: String,
    val stadium: String,
    val homeTeam: Team,
    val awayTeam: Team,
    val homeScore: Int? = null,
    val awayScore: Int? = null,
    val status: MatchStatus,
    val liveMinute: Int = 0,
    val events: List<GoalEvent> = emptyList(),
    val stats: MatchStats? = null,
    val squadRatings: List<SquadRating> = emptyList(),
    val predictions: PredictionVotes,
    val h2h: MatchH2hSummary? = null,
    val lineups: MatchLineups? = null,
    val homeForm: TeamFormSummary? = null,
    val awayForm: TeamFormSummary? = null,
    val referee: String? = null,
    val attendance: String? = null,
    val weather: String? = null,
    val showDateHeader: Boolean = false,
    val kickoffEpochMillis: Long = 0L,
    val isToday: Boolean = dateGroupLabel == "Today",
    val remoteLeagueId: String? = null,
    val leagueName: String = leagueId.displayName,
    val leagueLogoUrl: String? = null,
    val matchDateIso: String = ""
)

@Immutable
data class StandingRow(
    val position: Int,
    val trend: RankTrend,
    val team: Team,
    val played: Int,
    val won: Int,
    val drawn: Int,
    val lost: Int,
    val goalDifference: Int,
    val points: Int,
    val homeRecord: String,
    val awayRecord: String,
    val homePoints: Int,
    val awayPoints: Int,
    val form: List<String> // "W", "D", "L"
)

@Immutable
data class TransferNews(
    val id: String,
    val playerName: String,
    val position: String,
    val age: Int,
    val fromTeam: Team,
    val toTeam: Team,
    val fee: String,
    val statusLabel: String,
    val probabilityPercent: Int,
    val dateLabel: String
)

@Immutable
data class UserPredictionRecord(
    val matchId: String,
    val homeTeamName: String,
    val awayTeamName: String,
    val choice: PredictionChoice,
    val chosenLabel: String,
    val isCorrect: Boolean?, // null if pending
    val pointsEarned: Int
)
