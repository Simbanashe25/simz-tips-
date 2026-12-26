package com.example.data.remote

import androidx.compose.ui.graphics.Color
import com.example.data.CrestStyle
import com.example.data.GoalEvent
import com.example.data.H2hMeeting
import com.example.data.LeagueId
import com.example.data.LineupPlayer
import com.example.data.Match
import com.example.data.MatchH2hSummary
import com.example.data.MatchLineups
import com.example.data.MatchStats
import com.example.data.MatchStatus
import com.example.data.MockSoccerRepository
import com.example.data.PredictionVotes
import com.example.data.RankTrend
import com.example.data.SquadRating
import com.example.data.StandingRow
import com.example.data.Team
import com.example.data.TeamFormSummary
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

fun resolveLeagueId(
    rawLeague: String?,
    fallback: LeagueId = LeagueId.OTHER,
    countryCode: String? = null
): LeagueId {
    val key = rawLeague?.lowercase(Locale.ROOT)
        ?.replace("-", "")
        ?.replace("_", "")
        ?.replace(" ", "")
        .orEmpty()
    val country = countryCode?.trim()?.lowercase(Locale.ROOT).orEmpty()
    val isWomenOrYouthOrReserve = key.contains("women") ||
        key.contains("feminin") ||
        key.contains("femminile") ||
        key.contains("femenin") ||
        key.contains("frauen") ||
        key.contains("wsl") ||
        key.contains("nwsl") ||
        key.contains("u23") ||
        key.contains("u21") ||
        key.contains("u20") ||
        key.contains("u19") ||
        key.contains("youth") ||
        key.contains("reserve")
    if (isWomenOrYouthOrReserve) return fallback

    val isSecondOrLowerTier = key.startsWith("2") ||
        key.contains("ligue2") ||
        key.contains("laliga2") ||
        key.contains("segunda") ||
        key.contains("serieb") ||
        key.contains("leagueone") ||
        key.contains("leaguetwo") ||
        key.contains("hypermotion")
    if (isSecondOrLowerTier) return fallback

    val isEngland = country.isEmpty() || country in setOf("gb", "uk", "eng", "england", "gb-eng")
    val isGermany = country.isEmpty() || country in setOf("de", "ger", "germany")
    val isSpain = country.isEmpty() || country in setOf("es", "esp", "spain")
    val isItaly = country.isEmpty() || country in setOf("it", "ita", "italy")
    val isFrance = country.isEmpty() || country in setOf("fr", "fra", "france")
    val isScotland = country.isEmpty() || country in setOf("sc", "sco", "scotland", "gb-sct")
    val isSwitzerland = country in setOf("ch", "sui", "switzerland")
    val isTurkey = country.isEmpty() || country in setOf("tr", "tur", "turkey")
    val isAustria = country in setOf("at", "aut", "austria")
    val isPortugal = country.isEmpty() || country in setOf("pt", "por", "portugal")
    val isBrazil = country in setOf("br", "bra", "brazil")
    val isArgentina = country in setOf("ar", "arg", "argentina")

    return when {
        key.isEmpty() -> fallback
        key.contains("spfl") || (key.contains("scottish") && key.contains("prem")) -> LeagueId.SCOTTISH_PREM
        key == "epl" || key == "bpl" || key.contains("barclayspremier") || key.contains("englishpremier") ||
            (key == "premierleague" && isEngland) -> LeagueId.PREMIER_LEAGUE
        (key == "laliga" || key == "laligaea" || key == "laligasantander" || (key.contains("primera") && isSpain && !isArgentina)) -> LeagueId.LA_LIGA
        (key == "seriea" || key == "italianseriea") && isItaly && !isBrazil && !key.contains("br") -> LeagueId.SERIE_A
        (key.contains("austria") || key.contains("tipico") || (key.contains("bundesliga") && isAustria)) -> LeagueId.AUSTRIAN_BUNDES
        key == "bundesliga" && isGermany -> LeagueId.BUNDESLIGA
        key == "ligue1" && isFrance -> LeagueId.LIGUE_1
        key == "ucl" || (key.contains("championsleague") && !key.contains("afc") && !key.contains("caf") && !key.contains("concacaf") && !key.contains("ofc") && !key.contains("arab")) -> LeagueId.CHAMPIONS_LEAGUE
        key == "uecl" || (key.contains("conferenceleague") && !key.contains("south")) -> LeagueId.CONFERENCE_LEAGUE
        key == "uel" || key.contains("europaleague") -> LeagueId.EUROPA_LEAGUE
        key.contains("eredivisie") -> LeagueId.EREDIVISIE
        (key.contains("primeiraliga") || key.contains("ligaportugal")) && isPortugal -> LeagueId.PRIMEIRA_LIGA
        key.contains("eflchampionship") || (key == "championship" && isEngland && !isScotland) -> LeagueId.CHAMPIONSHIP
        key == "mls" || key.contains("majorleaguesoccer") -> LeagueId.MLS
        key.contains("brasileir") || key.contains("serieabr") || (key.contains("seriea") && isBrazil) -> LeagueId.BRASILEIRAO
        key.contains("ligaprofesional") || (key.contains("primera") && isArgentina) -> LeagueId.ARGENTINA_PRIMERA
        key.contains("superlig") && isTurkey -> LeagueId.SUPER_LIG
        key.contains("jupiler") || key.contains("belgianpro") -> LeagueId.BELGIAN_PRO
        key.contains("ligamx") -> LeagueId.LIGA_MX
        key.contains("saudipro") || (key.contains("proleague") && country in setOf("sa", "ksa")) -> LeagueId.SAUDI_PRO
        key == "j1league" || key == "jleague" -> LeagueId.J_LEAGUE
        key == "kleague1" || key == "kleague" -> LeagueId.K_LEAGUE
        (key.contains("swisssuper") || (key.contains("superleague") && isSwitzerland)) -> LeagueId.SWISS_SUPER
        key == "facup" && isEngland -> LeagueId.FA_CUP
        else -> fallback
    }
}

private val knownTeams = listOf(
    MockSoccerRepository.Teams.liverpool,
    MockSoccerRepository.Teams.leicester,
    MockSoccerRepository.Teams.manCity,
    MockSoccerRepository.Teams.chelsea,
    MockSoccerRepository.Teams.manUtd,
    MockSoccerRepository.Teams.wolves,
    MockSoccerRepository.Teams.tottenham,
    MockSoccerRepository.Teams.sheffield,
    MockSoccerRepository.Teams.arsenal,
    MockSoccerRepository.Teams.crystalPalace,
    MockSoccerRepository.Teams.newcastle,
    MockSoccerRepository.Teams.brighton,
    MockSoccerRepository.Teams.burnley,
    MockSoccerRepository.Teams.westHam,
    MockSoccerRepository.Teams.astonVilla,
    MockSoccerRepository.Teams.southampton,
    MockSoccerRepository.Teams.norwich,
    MockSoccerRepository.Teams.everton,
    MockSoccerRepository.Teams.watford,
    MockSoccerRepository.Teams.inter,
    MockSoccerRepository.Teams.roma,
    MockSoccerRepository.Teams.juventus,
    MockSoccerRepository.Teams.lazio,
    MockSoccerRepository.Teams.milan,
    MockSoccerRepository.Teams.napoli,
    MockSoccerRepository.Teams.realMadrid,
    MockSoccerRepository.Teams.barcelona,
    MockSoccerRepository.Teams.atletico,
    MockSoccerRepository.Teams.sevilla
)

private val crestPalette = listOf(
    Color(0xFFC8102E) to Color(0xFFFFFFFF),
    Color(0xFF0052A5) to Color(0xFFFDBE11),
    Color(0xFF132257) to Color(0xFF95BFE5),
    Color(0xFF00C853) to Color(0xFF14171A),
    Color(0xFF670E36) to Color(0xFF95BFE5),
    Color(0xFFD97706) to Color(0xFF1F2937),
    Color(0xFF0F766E) to Color(0xFFE0FFF0),
    Color(0xFF334155) to Color(0xFFCBD5E1)
)

fun resolvePitchTeam(ref: PitchTeamRef?): Team {
    val cleanName = ref?.name?.trim().orEmpty().ifBlank { "Club" }
    val lower = cleanName.lowercase(Locale.ROOT)
    val matched = knownTeams.firstOrNull { team ->
        val tName = team.name.lowercase(Locale.ROOT)
        val tShort = team.shortName.lowercase(Locale.ROOT)
        lower == tName || lower == tShort
    }
    if (matched != null) {
        return matched.copy(
            id = ref?.id?.takeIf { it.isNotBlank() } ?: matched.id,
            logoUrl = ref?.resolvedLogoUrl ?: matched.logoUrl
        )
    }

    val hash = abs(cleanName.hashCode())
    val (primary, secondary) = crestPalette[hash % crestPalette.size]
    val style = CrestStyle.entries[hash % CrestStyle.entries.size]
    val code = ref?.code?.takeIf { it.isNotBlank() }?.uppercase(Locale.ROOT)?.take(3)
        ?: cleanName.split(" ", "-")
            .filter { it.isNotBlank() }
            .let { parts ->
                if (parts.size >= 2) parts.take(3).joinToString("") { it.first().toString() }
                else cleanName.take(3)
            }.uppercase(Locale.ROOT)

    val shortName = ref?.shortName?.takeIf { it.isNotBlank() }
        ?: if (cleanName.length > 14) cleanName.replace(" FC", "").replace("AFC ", "").take(13).trim() else cleanName

    return Team(
        id = ref?.id?.takeIf { it.isNotBlank() } ?: lower.replace(Regex("[^a-z0-9]"), "_"),
        name = cleanName,
        shortName = shortName,
        code = code,
        primaryColor = primary,
        secondaryColor = secondary,
        crestStyle = style,
        logoUrl = ref?.resolvedLogoUrl
    )
}

fun PitchMatchDto.toDomainMatch(
    fallbackLeague: LeagueId = LeagueId.OTHER,
    leagueLogoOverride: String? = null,
    dateIsoOverride: String? = null,
    remoteLeagueIdOverride: String? = null,
    leagueNameOverride: String? = null
): Match? {
    val resolvedId = id?.takeIf { it.isNotBlank() } ?: return null
    val rawLeagueName = league?.name?.takeIf { it.isNotBlank() }
        ?: leagueName?.takeIf { it.isNotBlank() }
        ?: leagueNameOverride?.takeIf { it.isNotBlank() }
    val resolvedRemoteLeagueId = league?.id?.takeIf { it.isNotBlank() }
        ?: leagueId?.takeIf { it.isNotBlank() }
        ?: remoteLeagueIdOverride?.takeIf { it.isNotBlank() }
    val resolvedLeague = resolveLeagueId(
        rawLeague = rawLeagueName ?: resolvedRemoteLeagueId,
        fallback = fallbackLeague,
        countryCode = league?.countryCode
    )
    val displayLeagueName = rawLeagueName ?: resolvedLeague.displayName
    val resolvedLeagueLogoUrl = league?.imageUrl?.takeIf { it.isNotBlank() }
        ?: leagueLogoOverride?.takeIf { it.isNotBlank() }

    val home = resolvePitchTeam(homeTeam)
    val away = resolvePitchTeam(awayTeam)

    val hScoreRaw = resolvedHomeScore
    val aScoreRaw = resolvedAwayScore
    val statusNorm = status?.lowercase(Locale.ROOT).orEmpty()
    val matchStatus = when {
        statusNorm.contains("live") || statusNorm.contains("progress") ||
            statusNorm == "1h" || statusNorm == "2h" || statusNorm == "ht" -> MatchStatus.LIVE
        statusNorm.contains("finish") || statusNorm.contains("played") ||
            statusNorm.contains("final") || statusNorm.contains("ended") ||
            statusNorm.contains("complet") || statusNorm == "ft" ||
            statusNorm == "aet" || statusNorm == "pen" -> MatchStatus.FINISHED
        statusNorm.isBlank() && hScoreRaw != null && aScoreRaw != null -> MatchStatus.FINISHED
        else -> MatchStatus.UPCOMING
    }

    val parsedDate = parsePitchDate(resolvedKickoffRaw)
    val isoFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val now = Calendar.getInstance()
    val todayIso = isoFmt.format(now.time)
    val matchCal = Calendar.getInstance().apply { if (parsedDate != null) time = parsedDate }
    val parsedIso = parsedDate?.let { isoFmt.format(it) }
    val matchDateIso = dateIsoOverride?.takeIf { it.isNotBlank() } ?: parsedIso ?: todayIso

    val isSameDayLocal = if (dateIsoOverride != null) {
        dateIsoOverride == todayIso
    } else {
        parsedDate != null &&
            now.get(Calendar.YEAR) == matchCal.get(Calendar.YEAR) &&
            now.get(Calendar.DAY_OF_YEAR) == matchCal.get(Calendar.DAY_OF_YEAR)
    }
    val isToday = isSameDayLocal || (dateIsoOverride == null && (matchStatus == MatchStatus.LIVE || parsedDate == null))

    val dateGroup = if (isToday) {
        "Today"
    } else if (parsedDate != null) {
        SimpleDateFormat("d MMMM, EEEE", Locale.ENGLISH).format(parsedDate)
    } else {
        matchDateIso
    }
    val dateShort = if (parsedDate != null) {
        SimpleDateFormat("d MMMM", Locale.ENGLISH).format(parsedDate)
    } else {
        matchDateIso
    }
    val kickoffTime = if (parsedDate != null) {
        SimpleDateFormat("HH:mm", Locale.ENGLISH).format(parsedDate)
    } else {
        "--:--"
    }

    val hScore = resolvedHomeScore
    val aScore = resolvedAwayScore
    val leaguePrefix = if (resolvedLeague == LeagueId.OTHER) displayLeagueName else resolvedLeague.shortName
    val tour = when {
        !resolvedRound.isNullOrBlank() -> "$leaguePrefix, $resolvedRound"
        !rawLeagueName.isNullOrBlank() -> rawLeagueName
        else -> resolvedLeague.shortName
    }

    val hBase = if (matchStatus == MatchStatus.FINISHED && (hScore ?: 0) > (aScore ?: 0)) 64 else 48
    val aBase = if (matchStatus == MatchStatus.FINISHED && (aScore ?: 0) > (hScore ?: 0)) 58 else 28
    val dBase = (100 - hBase - aBase).coerceAtLeast(12)

    return Match(
        id = resolvedId,
        leagueId = resolvedLeague,
        tourLabel = tour,
        dateGroupLabel = dateGroup,
        dateShort = dateShort,
        kickoffTime = kickoffTime,
        stadium = venue ?: stadium ?: "Stadium TBD",
        homeTeam = home,
        awayTeam = away,
        homeScore = hScore,
        awayScore = aScore,
        status = matchStatus,
        liveMinute = minute ?: if (matchStatus == MatchStatus.LIVE) 45 else 0,
        predictions = PredictionVotes(
            homeVotes = hBase * 10,
            drawVotes = dBase * 10,
            awayVotes = aBase * 10,
            modelConfidence = "Community",
            predictedScore = if (hScore != null && aScore != null) "$hScore - $aScore" else "2 - 1",
            tipsterSummary = "Tap a circle above to vote for ${home.shortName}, Draw, or ${away.shortName}."
        ),
        kickoffEpochMillis = parsedDate?.time ?: System.currentTimeMillis(),
        isToday = isToday,
        referee = referee?.takeIf { it.isNotBlank() },
        attendance = attendance?.takeIf { it.isNotBlank() },
        weather = weather?.takeIf { it.isNotBlank() },
        remoteLeagueId = resolvedRemoteLeagueId,
        leagueName = displayLeagueName,
        leagueLogoUrl = resolvedLeagueLogoUrl,
        matchDateIso = matchDateIso
    )
}

fun PitchEventsData.toGoalEvents(matchId: String, homeTeamId: String): List<GoalEvent> =
    events.orEmpty().mapIndexedNotNull { idx, ev ->
        val rawType = (ev.eventType ?: ev.type)?.lowercase(Locale.ROOT).orEmpty()
        val isGoal = rawType.contains("goal") || rawType.contains("pen")
        val isYellow = rawType.contains("yellow")
        val isRed = rawType.contains("red")
        if (!isGoal && !isYellow && !isRed) return@mapIndexedNotNull null

        val player = (ev.player?.name ?: ev.playerName)?.takeIf { it.isNotBlank() } ?: return@mapIndexedNotNull null
        val isHome = ev.isHome
            ?: ev.side?.equals("home", ignoreCase = true)?.takeIf { it || ev.side.equals("away", ignoreCase = true) }
            ?: (ev.teamId != null && ev.teamId == homeTeamId)

        GoalEvent(
            id = ev.id ?: "${matchId}_ev_$idx",
            minute = ev.minute ?: 0,
            playerName = player,
            assistBy = ev.assistName,
            isHomeTeam = isHome,
            isPenalty = ev.isPenalty == true || rawType.contains("pen"),
            isYellowCard = isYellow,
            isRedCard = isRed
        )
    }

fun PitchStatsData.toMatchStats(): MatchStats? {
    val allItems = buildList {
        periods.orEmpty().forEach { period ->
            period.groups.orEmpty().forEach { group ->
                addAll(group.items.orEmpty())
            }
        }
        addAll(stats.orEmpty())
    }
    if (allItems.isEmpty()) return null

    fun findPair(vararg keywords: String): Pair<Double, Double>? {
        val item = allItems.firstOrNull { entry ->
            val key = (entry.key ?: entry.title ?: entry.name ?: entry.label).orEmpty().lowercase(Locale.ROOT)
            keywords.any { kw -> key.contains(kw) }
        } ?: return null
        val h = item.homeValue ?: item.home?.replace("%", "")?.trim()?.toDoubleOrNull() ?: return null
        val a = item.awayValue ?: item.away?.replace("%", "")?.trim()?.toDoubleOrNull() ?: return null
        return h to a
    }

    val poss = findPair("possession", "ball_poss") ?: (50.0 to 50.0)
    val shots = findPair("total_shots", "shots_total", "shots") ?: (0.0 to 0.0)
    val sot = findPair("on_target", "shots_on_goal") ?: (0.0 to 0.0)
    val corners = findPair("corner") ?: (0.0 to 0.0)
    val fouls = findPair("foul") ?: (0.0 to 0.0)
    val xg = findPair("xg", "expected_goals") ?: (0.0 to 0.0)
    val passes = findPair("total_passes", "passes") ?: (0.0 to 0.0)

    return MatchStats(
        homePossession = poss.first.toInt().coerceIn(0, 100),
        awayPossession = poss.second.toInt().coerceIn(0, 100),
        homeShots = shots.first.toInt(),
        awayShots = shots.second.toInt(),
        homeShotsOnTarget = sot.first.toInt(),
        awayShotsOnTarget = sot.second.toInt(),
        homeCorners = corners.first.toInt(),
        awayCorners = corners.second.toInt(),
        homeFouls = fouls.first.toInt(),
        awayFouls = fouls.second.toInt(),
        homeXg = xg.first.toFloat(),
        awayXg = xg.second.toFloat(),
        homePasses = passes.first.toInt(),
        awayPasses = passes.second.toInt()
    )
}

private fun normalizeTeamKey(raw: String): String {
    val decomposed = Normalizer.normalize(raw, Normalizer.Form.NFD)
        .replace("\\p{Mn}+".toRegex(), "")
        .lowercase(Locale.ROOT)
        .replace("[^a-z0-9 ]".toRegex(), " ")
        .trim()
    val stopWords = setOf("fc", "cf", "sc", "ac", "afc", "ssc", "fk", "sk", "bk", "ik", "club", "de", "la")
    return decomposed.split("\\s+".toRegex())
        .filter { it.isNotBlank() && it !in stopWords }
        .joinToString(" ")
}

fun teamsMatch(a: Team, b: Team): Boolean {
    if (a.id.isNotBlank() && b.id.isNotBlank() && a.id.equals(b.id, ignoreCase = true)) return true
    if (a.name.equals(b.name, ignoreCase = true)) return true
    if (a.shortName.isNotBlank() && a.shortName.equals(b.shortName, ignoreCase = true)) return true

    val na = normalizeTeamKey(a.name)
    val nb = normalizeTeamKey(b.name)
    if (na.isNotBlank() && nb.isNotBlank()) {
        if (na == nb) return true
        if (na.length >= 5 && nb.length >= 5 && (na.contains(nb) || nb.contains(na))) return true
    }
    return false
}

private fun teamRefMatches(ref: PitchTeamRef?, team: Team): Boolean {
    if (ref == null) return false
    if (!ref.id.isNullOrBlank() && ref.id.equals(team.id, ignoreCase = true)) return true
    val refName = ref.name?.takeIf { it.isNotBlank() } ?: ref.shortName?.takeIf { it.isNotBlank() } ?: return false
    return teamsMatch(resolvePitchTeam(ref), team) || refName.equals(team.name, ignoreCase = true)
}

fun PitchH2hData.toMatchH2hSummary(match: Match): MatchH2hSummary? {
    val playedMeetings = resolvedHistory
        .filter { it.isPlayed }
        .sortedByDescending { parsePitchDate(it.resolvedDateRaw)?.time ?: 0L }
    val apiHomeWinsRaw = resolvedHomeWins
    val apiDrawsRaw = resolvedDraws
    val apiAwayWinsRaw = resolvedAwayWins
    val hasApiCounts = (apiHomeWinsRaw ?: 0) + (apiDrawsRaw ?: 0) + (apiAwayWinsRaw ?: 0) > 0
    if (playedMeetings.isEmpty() && !hasApiCounts) return null

    var computedHomeWins = 0
    var computedDraws = 0
    var computedAwayWins = 0
    var totalGoalsHome = 0
    var totalGoalsAway = 0

    val dateOut = SimpleDateFormat("MMM yyyy", Locale.ENGLISH)

    val mapped = playedMeetings.mapIndexed { idx, dto ->
        val hTeam = resolvePitchTeam(dto.resolvedHomeTeam)
        val aTeam = resolvePitchTeam(dto.resolvedAwayTeam)
        val hScore = dto.resolvedHomeScore ?: 0
        val aScore = dto.resolvedAwayScore ?: 0

        val isMatchHomeOnHomeSide = teamsMatch(hTeam, match.homeTeam) ||
            (!teamsMatch(hTeam, match.awayTeam) && teamsMatch(aTeam, match.awayTeam))

        if (isMatchHomeOnHomeSide) {
            totalGoalsHome += hScore
            totalGoalsAway += aScore
            when {
                hScore > aScore -> computedHomeWins++
                hScore < aScore -> computedAwayWins++
                else -> computedDraws++
            }
        } else {
            totalGoalsHome += aScore
            totalGoalsAway += hScore
            when {
                aScore > hScore -> computedHomeWins++
                aScore < hScore -> computedAwayWins++
                else -> computedDraws++
            }
        }

        val parsed = parsePitchDate(dto.resolvedDateRaw)
        val dateLabel = if (parsed != null) dateOut.format(parsed) else (dto.resolvedDateRaw ?: "Past")
        val compLabel = (dto.league?.name ?: dto.leagueName ?: dto.competition)
            ?.takeIf { it.isNotBlank() }
            ?: match.leagueId.shortName

        H2hMeeting(
            id = dto.id ?: "${match.id}_h2h_$idx",
            dateLabel = dateLabel,
            competition = compLabel,
            homeTeam = hTeam,
            awayTeam = aTeam,
            homeScore = hScore,
            awayScore = aScore
        )
    }

    // Align API summary wins if API returned home_team/away_team swapped relative to this match
    val apiIsSwapped = homeTeam != null && teamRefMatches(homeTeam, match.awayTeam) && !teamRefMatches(homeTeam, match.homeTeam)
    val alignedApiHome = if (apiIsSwapped) apiAwayWinsRaw else apiHomeWinsRaw
    val alignedApiAway = if (apiIsSwapped) apiHomeWinsRaw else apiAwayWinsRaw

    val useApiCounts = hasApiCounts && (mapped.isEmpty() || (alignedApiHome ?: 0) + (apiDrawsRaw ?: 0) + (alignedApiAway ?: 0) >= mapped.size)

    return MatchH2hSummary(
        homeWins = if (useApiCounts) (alignedApiHome ?: computedHomeWins) else computedHomeWins,
        draws = if (useApiCounts) (apiDrawsRaw ?: computedDraws) else computedDraws,
        awayWins = if (useApiCounts) (alignedApiAway ?: computedAwayWins) else computedAwayWins,
        totalGoalsHome = totalGoalsHome,
        totalGoalsAway = totalGoalsAway,
        meetings = mapped.take(10)
    )
}

/**
 * Computes real Head-to-Head meetings and totals between two teams from loaded finished matches
 * whenever the dedicated H2H endpoint is unavailable or returns empty history.
 */
fun computeH2hFromMatches(match: Match, allMatches: List<Match>): MatchH2hSummary? {
    val pastMeetings = allMatches
        .filter { m ->
            if (m.id == match.id) return@filter false
            if (m.status != MatchStatus.FINISHED || m.homeScore == null || m.awayScore == null) return@filter false
            val normalOrder = teamsMatch(m.homeTeam, match.homeTeam) && teamsMatch(m.awayTeam, match.awayTeam)
            val reverseOrder = teamsMatch(m.homeTeam, match.awayTeam) && teamsMatch(m.awayTeam, match.homeTeam)
            normalOrder || reverseOrder
        }
        .sortedByDescending { it.kickoffEpochMillis }

    if (pastMeetings.isEmpty()) return null

    var homeWins = 0
    var draws = 0
    var awayWins = 0
    var totalGoalsHome = 0
    var totalGoalsAway = 0

    val mapped = pastMeetings.map { m ->
        val hs = m.homeScore ?: 0
        val ascore = m.awayScore ?: 0
        val matchHomeWasHome = teamsMatch(m.homeTeam, match.homeTeam)
        if (matchHomeWasHome) {
            totalGoalsHome += hs
            totalGoalsAway += ascore
            when {
                hs > ascore -> homeWins++
                hs < ascore -> awayWins++
                else -> draws++
            }
        } else {
            totalGoalsHome += ascore
            totalGoalsAway += hs
            when {
                ascore > hs -> homeWins++
                ascore < hs -> awayWins++
                else -> draws++
            }
        }

        H2hMeeting(
            id = "${match.id}_h2h_${m.id}",
            dateLabel = m.dateShort.ifBlank { m.dateGroupLabel },
            competition = m.leagueId.shortName,
            homeTeam = m.homeTeam,
            awayTeam = m.awayTeam,
            homeScore = hs,
            awayScore = ascore
        )
    }

    return MatchH2hSummary(
        homeWins = homeWins,
        draws = draws,
        awayWins = awayWins,
        totalGoalsHome = totalGoalsHome,
        totalGoalsAway = totalGoalsAway,
        meetings = mapped.take(10)
    )
}

fun PitchLineupsData.toMatchLineups(): MatchLineups? {
    fun positionFromId(posId: Int?): String = when (posId) {
        0, 1, 11 -> "GK"
        2, 3, 4, 5, 31, 32, 38 -> "DEF"
        6, 7, 8, 9, 10, 62, 64, 65, 66, 71, 72, 73, 74, 75, 76, 77, 78, 79 -> "MID"
        null -> "MID"
        else -> if (posId >= 80) "FWD" else "MID"
    }

    fun mapPlayers(list: List<PitchLineupPlayerDto>): List<LineupPlayer> =
        list.mapIndexedNotNull { idx, p ->
            val pName = (p.playerName ?: p.name)?.takeIf { it.isNotBlank() } ?: return@mapIndexedNotNull null
            val pos = p.position?.uppercase(Locale.ROOT)?.take(3)?.ifBlank { null }
                ?: positionFromId(p.positionId)
            LineupPlayer(
                number = p.shirtNumber?.toIntOrNull() ?: p.number ?: (idx + 1),
                name = pName,
                position = pos,
                rating = (p.rating ?: 7.0).toFloat().coerceIn(5.0f, 10.0f)
            )
        }.take(11)

    val homePlayers = mapPlayers(home?.resolvedStarters.orEmpty())
    val awayPlayers = mapPlayers(away?.resolvedStarters.orEmpty())
    if (homePlayers.isEmpty() && awayPlayers.isEmpty()) return null

    return MatchLineups(
        homeFormation = home?.formation?.takeIf { it.isNotBlank() } ?: "4-3-3",
        awayFormation = away?.formation?.takeIf { it.isNotBlank() } ?: "4-2-3-1",
        homePlayers = homePlayers,
        awayPlayers = awayPlayers
    )
}

fun buildSquadRatingsFromLineups(lineups: MatchLineups?): List<SquadRating> {
    if (lineups == null || lineups.homePlayers.isEmpty() || lineups.awayPlayers.isEmpty()) return emptyList()

    fun avgFor(players: List<LineupPlayer>, vararg posHints: String): Float {
        val group = players.filter { p ->
            val pos = p.position.uppercase(Locale.ROOT)
            posHints.any { pos.contains(it) }
        }
        val target = if (group.isNotEmpty()) group else players
        return target.map { it.rating }.average().toFloat()
    }

    val homeOverall = lineups.homePlayers.map { it.rating }.average().toFloat()
    val awayOverall = lineups.awayPlayers.map { it.rating }.average().toFloat()

    return listOf(
        SquadRating("Overall", homeOverall, awayOverall),
        SquadRating("Attack", avgFor(lineups.homePlayers, "F", "ST", "W"), avgFor(lineups.awayPlayers, "F", "ST", "W")),
        SquadRating("Midfield", avgFor(lineups.homePlayers, "M"), avgFor(lineups.awayPlayers, "M")),
        SquadRating("Defense", avgFor(lineups.homePlayers, "D", "CB", "B", "GK"), avgFor(lineups.awayPlayers, "D", "CB", "B", "GK"))
    )
}

/**
 * Builds real last-5 team form (results, exact scorelines, avg goals scored/allowed)
 * directly from finished PitchAPI matches involving this team.
 */
fun computeTeamFormFromMatches(team: Team, allMatches: List<Match>): TeamFormSummary? {
    val tId = team.id.lowercase(Locale.ROOT)
    val tName = team.name.lowercase(Locale.ROOT)
    val tShort = team.shortName.lowercase(Locale.ROOT)
    val teamMatches = allMatches
        .filter { m ->
            val h = m.homeTeam
            val a = m.awayTeam
            val homeMatch = h.id.lowercase(Locale.ROOT) == tId || h.name.lowercase(Locale.ROOT).contains(tName) || tName.contains(h.name.lowercase(Locale.ROOT)) || h.shortName.lowercase(Locale.ROOT) == tShort
            val awayMatch = a.id.lowercase(Locale.ROOT) == tId || a.name.lowercase(Locale.ROOT).contains(tName) || tName.contains(a.name.lowercase(Locale.ROOT)) || a.shortName.lowercase(Locale.ROOT) == tShort
            m.status == MatchStatus.FINISHED &&
                m.homeScore != null &&
                m.awayScore != null &&
                (homeMatch || awayMatch)
        }
        .sortedBy { it.kickoffEpochMillis }
        .takeLast(5)

    if (teamMatches.isEmpty()) return null

    val results = mutableListOf<String>()
    val scores = mutableListOf<String>()
    var goalsFor = 0
    var goalsAgainst = 0

    teamMatches.forEach { m ->
        val hs = m.homeScore ?: return@forEach
        val ascore = m.awayScore ?: return@forEach
        val isHome = m.homeTeam.id == team.id || m.homeTeam.name.equals(team.name, ignoreCase = true)
        val gf = if (isHome) hs else ascore
        val ga = if (isHome) ascore else hs
        goalsFor += gf
        goalsAgainst += ga
        results.add(when {
            gf > ga -> "W"
            gf < ga -> "L"
            else -> "D"
        })
        scores.add("$gf-$ga")
    }

    val count = teamMatches.size.coerceAtLeast(1)
    return TeamFormSummary(
        team = team,
        results = results,
        recentScores = scores,
        goalsScoredAvg = goalsFor.toFloat() / count,
        goalsConcededAvg = goalsAgainst.toFloat() / count
    )
}

/**
 * Computes real league standings directly from finished PitchAPI matches,
 * since PitchAPI omits a dedicated /standings endpoint.
 */
fun buildStandingsFromMatches(matches: List<Match>): List<StandingRow> {
    val finished = matches.filter {
        it.status != MatchStatus.LIVE && it.homeScore != null && it.awayScore != null
    }
    if (finished.isEmpty()) return emptyList()

    data class Acc(
        val team: Team,
        var played: Int = 0,
        var won: Int = 0,
        var drawn: Int = 0,
        var lost: Int = 0,
        var gf: Int = 0,
        var ga: Int = 0,
        var hw: Int = 0,
        var hd: Int = 0,
        var hl: Int = 0,
        var aw: Int = 0,
        var ad: Int = 0,
        var al: Int = 0,
        val form: MutableList<String> = mutableListOf()
    )

    val table = mutableMapOf<String, Acc>()
    finished.sortedBy { it.kickoffEpochMillis }.forEach { m ->
        val hs = m.homeScore ?: return@forEach
        val ascore = m.awayScore ?: return@forEach
        val hAcc = table.getOrPut(m.homeTeam.id) { Acc(m.homeTeam) }
        val aAcc = table.getOrPut(m.awayTeam.id) { Acc(m.awayTeam) }

        hAcc.played++; aAcc.played++
        hAcc.gf += hs; hAcc.ga += ascore
        aAcc.gf += ascore; aAcc.ga += hs

        when {
            hs > ascore -> {
                hAcc.won++; hAcc.hw++; hAcc.form.add("W")
                aAcc.lost++; aAcc.al++; aAcc.form.add("L")
            }
            hs < ascore -> {
                aAcc.won++; aAcc.aw++; aAcc.form.add("W")
                hAcc.lost++; hAcc.hl++; hAcc.form.add("L")
            }
            else -> {
                hAcc.drawn++; hAcc.hd++; hAcc.form.add("D")
                aAcc.drawn++; aAcc.ad++; aAcc.form.add("D")
            }
        }
    }

    return table.values
        .sortedWith(
            compareByDescending<Acc> { it.won * 3 + it.drawn }
                .thenByDescending { it.gf - it.ga }
                .thenByDescending { it.gf }
        )
        .mapIndexed { idx, acc ->
            val last5 = acc.form.takeLast(5)
            val trend = when (last5.lastOrNull()) {
                "W" -> RankTrend.UP
                "L" -> RankTrend.DOWN
                else -> RankTrend.FLAT
            }
            StandingRow(
                position = idx + 1,
                trend = trend,
                team = acc.team,
                played = acc.played,
                won = acc.won,
                drawn = acc.drawn,
                lost = acc.lost,
                goalDifference = acc.gf - acc.ga,
                points = acc.won * 3 + acc.drawn,
                homeRecord = "${acc.hw}/${acc.hd}/${acc.hl}",
                awayRecord = "${acc.aw}/${acc.ad}/${acc.al}",
                homePoints = acc.hw * 3 + acc.hd,
                awayPoints = acc.aw * 3 + acc.ad,
                form = last5
            )
        }
}

private fun parsePitchDate(raw: String?): Date? {
    if (raw.isNullOrBlank()) return null
    val trimmed = raw.trim()
    trimmed.toLongOrNull()?.let { numeric ->
        return Date(if (numeric < 10_000_000_000L) numeric * 1000L else numeric)
    }
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss",
        "yyyy-MM-dd'T'HH:mm'Z'",
        "yyyy-MM-dd HH:mm:ss",
        "yyyy-MM-dd HH:mm",
        "yyyy-MM-dd"
    )
    for (pattern in patterns) {
        try {
            val fmt = SimpleDateFormat(pattern, Locale.US)
            fmt.timeZone = TimeZone.getTimeZone("UTC")
            return fmt.parse(trimmed)
        } catch (_: Exception) {
            // Try next pattern
        }
    }
    return null
}
