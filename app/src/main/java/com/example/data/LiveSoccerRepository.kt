package com.example.data

import android.util.Log
import com.example.data.remote.PitchApiClient
import com.example.data.remote.PitchApiService
import com.example.data.remote.PitchLeagueDto
import com.example.data.remote.buildSquadRatingsFromLineups
import com.example.data.remote.buildStandingsFromMatches
import com.example.data.remote.computeH2hFromMatches
import com.example.data.remote.computeTeamFormFromMatches
import com.example.data.remote.resolveLeagueId
import com.example.data.remote.toDomainMatch
import com.example.data.remote.toGoalEvents
import com.example.data.remote.toMatchH2hSummary
import com.example.data.remote.toMatchLineups
import com.example.data.remote.toMatchStats
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Live SoccerRepository backed by https://api.pitchapi.dev/v1/.
 * Authenticates via X-API-KEY header (BuildConfig.PITCHAPI_API_KEY).
 * Falls back gracefully to MockSoccerRepository if the key is missing or unreachable.
 */
class LiveSoccerRepository(
    private val api: PitchApiService = PitchApiClient.api,
    private val fallback: MockSoccerRepository = MockSoccerRepository()
) : SoccerRepository {

    private val _matches = MutableStateFlow<List<Match>>(emptyList())
    override val matches: Flow<List<Match>> = _matches.asStateFlow()

    private val _dayMatches = MutableStateFlow<List<Match>>(emptyList())
    override val dayMatches: Flow<List<Match>> = _dayMatches.asStateFlow()

    private val _leagueLogos = MutableStateFlow<Map<LeagueId, String>>(emptyMap())
    override val leagueLogos: Flow<Map<LeagueId, String>> = _leagueLogos.asStateFlow()

    private val _remoteLeagues = MutableStateFlow<List<LeagueSummary>>(emptyList())
    override val remoteLeagues: Flow<List<LeagueSummary>> = _remoteLeagues.asStateFlow()

    override val userPredictions: Flow<Map<String, PredictionChoice>> = fallback.userPredictions
    override val favoriteMatchIds: Flow<Set<String>> = fallback.favoriteMatchIds
    override val favoriteTeamIds: Flow<Set<String>> = fallback.favoriteTeamIds

    private val _dataSourceStatus = MutableStateFlow<DataSourceStatus>(DataSourceStatus.Loading)
    override val dataSourceStatus: StateFlow<DataSourceStatus> = _dataSourceStatus.asStateFlow()

    private val liveStandings = mutableMapOf<LeagueId, List<StandingRow>>()
    private val dateMatchesCache = mutableMapOf<String, List<Match>>()
    private val remoteLeagueByEnum = mutableMapOf<LeagueId, LeagueSummary>()
    private val remoteLeagueById = mutableMapOf<String, LeagueSummary>()
    private var usingFallback = true

    @Volatile
    private var currentSelectedDate: String = todayIsoDate()

    private fun todayIsoDate(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    override suspend fun refresh() {
        if (!PitchApiClient.hasValidApiKey()) {
            seedFromFallback(DataSourceStatus.MissingApiKey)
            return
        }

        val targetDate = currentSelectedDate.ifBlank { todayIsoDate() }
        _dataSourceStatus.value = DataSourceStatus.Loading

        try {
            var firstError: String? = null

            withContext(Dispatchers.IO) {
                coroutineScope {
                    // 1) Fetch selected date matches + full leagues catalog in parallel for instant startup
                    val dateDeferred = async {
                        runCatching { api.getMatchesByDate(date = targetDate, status = "all") }.getOrNull()
                    }
                    val leaguesDeferred = async {
                        runCatching { api.getLeagues() }.getOrNull()
                    }

                    val dateResp = dateDeferred.await()
                    val leaguesResp = leaguesDeferred.await()

                    if (dateResp?.error?.message != null && firstError == null) {
                        firstError = dateResp.error.message
                    }

                    val remoteDtos = leaguesResp?.data?.leagues.orEmpty()
                    processLeagueCatalog(remoteDtos)

                    val logosSnapshot = _leagueLogos.value
                    val dayList = dateResp?.data?.matches.orEmpty().mapNotNull { dto ->
                        val dtoRemoteId = dto.league?.id?.takeIf { it.isNotBlank() }
                            ?: dto.leagueId?.takeIf { it.isNotBlank() }
                        val catalog = dtoRemoteId?.let { remoteLeagueById[it] }
                        val mappedLeague = catalog?.leagueId ?: resolveLeagueId(
                            rawLeague = dto.league?.name ?: dto.leagueName ?: dtoRemoteId,
                            fallback = LeagueId.OTHER,
                            countryCode = dto.league?.countryCode
                        )
                        dto.toDomainMatch(
                            fallbackLeague = mappedLeague,
                            leagueLogoOverride = catalog?.logoUrl ?: logosSnapshot[mappedLeague],
                            dateIsoOverride = targetDate,
                            remoteLeagueIdOverride = dtoRemoteId,
                            leagueNameOverride = catalog?.name
                        )
                    }

                    // Merge any league logos found directly on match DTOs
                    collectLogosFromMatches(dayList)

                    if (dayList.isNotEmpty()) {
                        usingFallback = false
                        val enrichedInitialDay = sortDayMatches(enrichMatchesWithPool(dayList, _matches.value + dayList))
                        dateMatchesCache[targetDate] = enrichedInitialDay
                        mergeIntoAllMatches(enrichedInitialDay)

                        if (currentSelectedDate == targetDate) {
                            _dayMatches.value = enrichedInitialDay
                        }
                        _dataSourceStatus.value = DataSourceStatus.Live(
                            lastUpdatedLabel = SimpleDateFormat("HH:mm", Locale.ENGLISH).format(Date()),
                            matchCount = enrichedInitialDay.size
                        )
                    }

                    // 2) Background sync of top leagues for real last-5 form, standings, and Filters
                    val prioritized = remoteDtos
                        .mapNotNull { dto ->
                            val id = dto.id?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                            val mapped = resolveLeagueId(dto.name, LeagueId.OTHER, dto.countryCode)
                            Triple(id, mapped, dto)
                        }
                        .sortedWith(
                            compareBy<Triple<String, LeagueId, PitchLeagueDto>>(
                                { if (it.second == LeagueId.PREMIER_LEAGUE) 0 else 1 },
                                { if (it.second == LeagueId.OTHER) 1 else 0 },
                                { it.second.ordinal }
                            )
                        )
                        .take(8)

                    val leagueMatchDeferreds = prioritized.map { (remoteId, mappedLeague, leagueDto) ->
                        async {
                            try {
                                val resp = api.getLeagueMatches(leagueId = remoteId, season = null, status = "all")
                                val envLeague = resolveLeagueId(
                                    rawLeague = resp.data?.league?.name ?: leagueDto.name,
                                    fallback = mappedLeague,
                                    countryCode = resp.data?.league?.countryCode ?: leagueDto.countryCode
                                )
                                val envName = resp.data?.league?.name?.takeIf { it.isNotBlank() } ?: leagueDto.name
                                val resolvedLogo = resp.data?.league?.imageUrl?.takeIf { it.isNotBlank() }
                                    ?: leagueDto.imageUrl?.takeIf { it.isNotBlank() }
                                    ?: _leagueLogos.value[envLeague]
                                resp.data?.matches.orEmpty().mapNotNull { dto ->
                                    dto.toDomainMatch(
                                        fallbackLeague = envLeague,
                                        leagueLogoOverride = resolvedLogo,
                                        remoteLeagueIdOverride = remoteId,
                                        leagueNameOverride = envName
                                    )
                                }
                            } catch (_: Exception) {
                                emptyList()
                            }
                        }
                    }

                    val leagueMatches = leagueMatchDeferreds.flatMap { it.await() }
                    val combinedPool = (_matches.value + dayList + leagueMatches).distinctBy { it.id }

                    if (combinedPool.isEmpty()) {
                        val reason = firstError?.take(90)
                            ?: "PitchAPI returned no matches — showing sample fixtures."
                        seedFromFallback(DataSourceStatus.FallbackMock(reason))
                        return@coroutineScope
                    }

                    usingFallback = false
                    collectLogosFromMatches(combinedPool)

                    val enrichedPool = enrichMatchesWithPool(combinedPool, combinedPool)
                    _matches.value = sortGlobalMatches(enrichedPool)

                    // Build real league tables scoped cleanly by canonical remoteId when available
                    val standingsMap = mutableMapOf<LeagueId, List<StandingRow>>()
                    LeagueId.entries.filter { it != LeagueId.OTHER }.forEach { league ->
                        val canonicalRemoteId = remoteLeagueByEnum[league]?.remoteId
                        val matchesForLeague = enrichedPool.filter { m ->
                            if (!canonicalRemoteId.isNullOrBlank() && !m.remoteLeagueId.isNullOrBlank()) {
                                m.remoteLeagueId == canonicalRemoteId
                            } else {
                                m.leagueId == league
                            }
                        }
                        if (matchesForLeague.isNotEmpty()) {
                            val built = buildStandingsFromMatches(matchesForLeague)
                            if (built.isNotEmpty()) {
                                standingsMap[league] = built
                            }
                        }
                    }
                    liveStandings.clear()
                    liveStandings.putAll(standingsMap)

                    // Keep the selected day view strictly scoped to targetDate games!
                    val dateScopedFromPool = enrichedPool.filter { it.matchDateIso == targetDate }
                    val finalDayRaw = (dayList + dateScopedFromPool).distinctBy { it.id }
                    val enrichedDay = sortDayMatches(enrichMatchesWithPool(finalDayRaw, enrichedPool))
                    dateMatchesCache[targetDate] = enrichedDay

                    if (currentSelectedDate == targetDate) {
                        _dayMatches.value = enrichedDay
                    }

                    val timeLabel = SimpleDateFormat("HH:mm", Locale.ENGLISH).format(Date())
                    _dataSourceStatus.value = DataSourceStatus.Live(
                        lastUpdatedLabel = timeLabel,
                        matchCount = enrichedDay.size
                    )
                }
            }
        } catch (e: Exception) {
            if (_matches.value.isEmpty() || usingFallback) {
                seedFromFallback(
                    DataSourceStatus.FallbackMock(
                        e.message?.take(90) ?: "Unable to reach PitchAPI."
                    )
                )
            } else {
                _dataSourceStatus.value = DataSourceStatus.Live(
                    lastUpdatedLabel = SimpleDateFormat("HH:mm", Locale.ENGLISH).format(Date()),
                    matchCount = _dayMatches.value.size
                )
            }
        }
    }

    override suspend fun loadMatchesForDate(dateStr: String, forceRefresh: Boolean) {
        currentSelectedDate = dateStr

        if (usingFallback || !PitchApiClient.hasValidApiKey()) {
            fallback.loadMatchesForDate(dateStr, forceRefresh)
            _dayMatches.value = fallback.dayMatches.first()
            return
        }

        val cached = dateMatchesCache[dateStr]
        if (!forceRefresh && cached != null) {
            val reEnriched = sortDayMatches(enrichMatchesWithPool(cached, _matches.value + cached))
            _dayMatches.value = reEnriched
            _dataSourceStatus.value = DataSourceStatus.Live(
                lastUpdatedLabel = SimpleDateFormat("HH:mm", Locale.ENGLISH).format(Date()),
                matchCount = reEnriched.size
            )
            return
        }

        // Only clear the current list when switching to an uncached day so returning to a screen updates in place
        if (cached == null) {
            _dayMatches.value = emptyList()
        } else {
            _dayMatches.value = sortDayMatches(enrichMatchesWithPool(cached, _matches.value + cached))
        }
        _dataSourceStatus.value = DataSourceStatus.Loading

        try {
            val fetched = withContext(Dispatchers.IO) {
                val resp = runCatching { api.getMatchesByDate(date = dateStr, status = "all") }.getOrNull()
                val logosSnapshot = _leagueLogos.value
                val list = resp?.data?.matches.orEmpty().mapNotNull { dto ->
                    val dtoRemoteId = dto.league?.id?.takeIf { it.isNotBlank() }
                        ?: dto.leagueId?.takeIf { it.isNotBlank() }
                    val catalog = dtoRemoteId?.let { remoteLeagueById[it] }
                    val mappedLeague = catalog?.leagueId ?: resolveLeagueId(
                        rawLeague = dto.league?.name ?: dto.leagueName ?: dtoRemoteId,
                        fallback = LeagueId.OTHER,
                        countryCode = dto.league?.countryCode
                    )
                    dto.toDomainMatch(
                        fallbackLeague = mappedLeague,
                        leagueLogoOverride = catalog?.logoUrl ?: logosSnapshot[mappedLeague],
                        dateIsoOverride = dateStr,
                        remoteLeagueIdOverride = dtoRemoteId,
                        leagueNameOverride = catalog?.name
                    )
                }
                collectLogosFromMatches(list)
                val pool = (_matches.value + list).distinctBy { it.id }
                val enriched = sortDayMatches(enrichMatchesWithPool(list, pool))
                dateMatchesCache[dateStr] = enriched
                mergeIntoAllMatches(enriched)
                enriched
            }

            if (currentSelectedDate == dateStr) {
                _dayMatches.value = fetched
            }
            _dataSourceStatus.value = DataSourceStatus.Live(
                lastUpdatedLabel = SimpleDateFormat("HH:mm", Locale.ENGLISH).format(Date()),
                matchCount = fetched.size
            )
        } catch (e: Exception) {
            _dataSourceStatus.value = DataSourceStatus.FallbackMock(
                e.message?.take(90) ?: "Unable to load matches for $dateStr."
            )
        }
    }

    override suspend fun ensureDateMatchesLoaded(dateStr: String, forceRefresh: Boolean) {
        if (usingFallback || !PitchApiClient.hasValidApiKey()) return
        if (!forceRefresh && dateMatchesCache.containsKey(dateStr)) {
            val cached = dateMatchesCache[dateStr].orEmpty()
            if (cached.isNotEmpty()) {
                mergeIntoAllMatches(cached)
            }
            return
        }

        runCatching {
            withContext(Dispatchers.IO) {
                val resp = runCatching { api.getMatchesByDate(date = dateStr, status = "all") }.getOrNull()
                val logosSnapshot = _leagueLogos.value
                val list = resp?.data?.matches.orEmpty().mapNotNull { dto ->
                    val dtoRemoteId = dto.league?.id?.takeIf { it.isNotBlank() }
                        ?: dto.leagueId?.takeIf { it.isNotBlank() }
                    val catalog = dtoRemoteId?.let { remoteLeagueById[it] }
                    val mappedLeague = catalog?.leagueId ?: resolveLeagueId(
                        rawLeague = dto.league?.name ?: dto.leagueName ?: dtoRemoteId,
                        fallback = LeagueId.OTHER,
                        countryCode = dto.league?.countryCode
                    )
                    dto.toDomainMatch(
                        fallbackLeague = mappedLeague,
                        leagueLogoOverride = catalog?.logoUrl ?: logosSnapshot[mappedLeague],
                        dateIsoOverride = dateStr,
                        remoteLeagueIdOverride = dtoRemoteId,
                        leagueNameOverride = catalog?.name
                    )
                }
                if (list.isNotEmpty()) {
                    collectLogosFromMatches(list)
                    val pool = (_matches.value + list).distinctBy { it.id }
                    val enriched = sortDayMatches(enrichMatchesWithPool(list, pool))
                    dateMatchesCache[dateStr] = enriched
                    mergeIntoAllMatches(enriched)
                } else {
                    dateMatchesCache[dateStr] = emptyList()
                }
            }
        }
    }

    override suspend fun loadLeagueMatches(leagueId: LeagueId, remoteLeagueId: String?) {
        if (usingFallback || !PitchApiClient.hasValidApiKey()) return

        runCatching {
            withContext(Dispatchers.IO) {
                if (remoteLeagueByEnum.isEmpty() && remoteLeagueId.isNullOrBlank()) {
                    val leaguesResp = runCatching { api.getLeagues() }.getOrNull()
                    processLeagueCatalog(leaguesResp?.data?.leagues.orEmpty())
                }

                val targetRemoteId = remoteLeagueId?.takeIf { it.isNotBlank() }
                    ?: remoteLeagueByEnum[leagueId]?.remoteId
                    ?: return@withContext

                val catalog = remoteLeagueById[targetRemoteId]
                val resp = api.getLeagueMatches(leagueId = targetRemoteId, season = null, status = "all")
                val envLeague = catalog?.leagueId ?: resolveLeagueId(
                    rawLeague = resp.data?.league?.name ?: catalog?.name,
                    fallback = leagueId,
                    countryCode = resp.data?.league?.countryCode
                )
                val envName = resp.data?.league?.name?.takeIf { it.isNotBlank() } ?: catalog?.name
                val logoUrl = resp.data?.league?.imageUrl?.takeIf { it.isNotBlank() }
                    ?: catalog?.logoUrl
                    ?: _leagueLogos.value[envLeague]

                val fetched = resp.data?.matches.orEmpty().mapNotNull { dto ->
                    dto.toDomainMatch(
                        fallbackLeague = envLeague,
                        leagueLogoOverride = logoUrl,
                        remoteLeagueIdOverride = targetRemoteId,
                        leagueNameOverride = envName
                    )
                }
                if (fetched.isEmpty()) return@withContext

                collectLogosFromMatches(fetched)
                val pool = (_matches.value + fetched).distinctBy { it.id }
                val enrichedFetched = enrichMatchesWithPool(fetched, pool)
                mergeIntoAllMatches(enrichedFetched)

                if (envLeague != LeagueId.OTHER) {
                    val canonicalRemoteId = remoteLeagueByEnum[envLeague]?.remoteId
                    if (canonicalRemoteId == null || canonicalRemoteId == targetRemoteId) {
                        val leagueAll = _matches.value.filter { m ->
                            if (!m.remoteLeagueId.isNullOrBlank()) m.remoteLeagueId == targetRemoteId
                            else m.leagueId == envLeague
                        }
                        val built = buildStandingsFromMatches(leagueAll)
                        if (built.isNotEmpty()) {
                            liveStandings[envLeague] = built
                        }
                    }
                }
            }
        }
    }

    override suspend fun loadMatchDetail(matchId: String) {
        val existing = _matches.value.firstOrNull { it.id == matchId }
            ?: _dayMatches.value.firstOrNull { it.id == matchId }
            ?: return

        if (usingFallback || !PitchApiClient.hasValidApiKey()) {
            val poolH2h = computeH2hFromMatches(existing, _matches.value)
            if (poolH2h != null && existing.h2h == null) {
                val updater: (Match) -> Match = { m ->
                    if (m.id == matchId) m.copy(h2h = m.h2h ?: poolH2h) else m
                }
                _matches.update { it.map(updater) }
                _dayMatches.update { it.map(updater) }
            }
            return
        }

        runCatching {
            withContext(Dispatchers.IO) {
                coroutineScope {
                    val detailDeferred = async {
                        runCatching { api.getMatchDetail(matchId).data }
                            .onFailure { Log.w("LiveSoccerRepo", "Detail fetch failed for $matchId: ${it.message}") }
                            .getOrNull()
                    }
                    val eventsDeferred = async {
                        runCatching { api.getMatchEvents(matchId).data }.getOrNull()
                    }
                    val statsDeferred = async {
                        runCatching { api.getMatchStats(matchId).data }.getOrNull()
                    }
                    val h2hDeferred = async {
                        val firstAttempt = runCatching { api.getMatchH2h(matchId) }
                            .onFailure { Log.w("LiveSoccerRepo", "H2H fetch attempt 1 failed for $matchId: ${it.message}") }
                            .getOrNull()
                        if (firstAttempt?.data != null) {
                            firstAttempt.data
                        } else {
                            delay(250)
                            runCatching { api.getMatchH2h(matchId).data }
                                .onFailure { Log.w("LiveSoccerRepo", "H2H fetch retry failed for $matchId: ${it.message}") }
                                .getOrNull()
                        }
                    }
                    val lineupsDeferred = async {
                        runCatching { api.getMatchLineups(matchId).data }.getOrNull()
                    }

                    val mappedDetail = detailDeferred.await()?.toDomainMatch(
                        fallbackLeague = existing.leagueId,
                        leagueLogoOverride = existing.leagueLogoUrl ?: _leagueLogos.value[existing.leagueId],
                        dateIsoOverride = existing.matchDateIso.takeIf { it.isNotBlank() }
                    )
                    val targetMatch = mappedDetail ?: existing
                    val mappedEvents = eventsDeferred.await()?.toGoalEvents(matchId, existing.homeTeam.id).orEmpty()
                    val mappedStats = statsDeferred.await()?.toMatchStats()
                    val apiH2h = h2hDeferred.await()?.toMatchH2hSummary(targetMatch)
                    val snapshot = _matches.value
                    val poolH2h = computeH2hFromMatches(targetMatch, snapshot)
                    val resolvedH2h = when {
                        apiH2h != null && apiH2h.meetings.isNotEmpty() -> apiH2h
                        apiH2h != null && poolH2h != null -> apiH2h.copy(
                            meetings = poolH2h.meetings,
                            totalGoalsHome = if (apiH2h.totalGoalsHome == 0) poolH2h.totalGoalsHome else apiH2h.totalGoalsHome,
                            totalGoalsAway = if (apiH2h.totalGoalsAway == 0) poolH2h.totalGoalsAway else apiH2h.totalGoalsAway
                        )
                        else -> apiH2h ?: poolH2h
                    }

                    val mappedLineups = lineupsDeferred.await()?.toMatchLineups()
                    val mappedRatings = buildSquadRatingsFromLineups(mappedLineups)
                    val liveHomeForm = computeTeamFormFromMatches(existing.homeTeam, snapshot)
                    val liveAwayForm = computeTeamFormFromMatches(existing.awayTeam, snapshot)

                    val updater: (Match) -> Match = { m ->
                        if (m.id == matchId) {
                            val base = mappedDetail ?: m
                            base.copy(
                                tourLabel = base.tourLabel.ifBlank { m.tourLabel },
                                dateGroupLabel = base.dateGroupLabel.ifBlank { m.dateGroupLabel },
                                kickoffTime = if (base.kickoffTime == "--:--") m.kickoffTime else base.kickoffTime,
                                stadium = if (base.stadium == "Stadium TBD") m.stadium else base.stadium,
                                kickoffEpochMillis = if (base.kickoffEpochMillis == 0L) m.kickoffEpochMillis else base.kickoffEpochMillis,
                                events = mappedEvents.ifEmpty { m.events },
                                stats = mappedStats ?: m.stats,
                                squadRatings = mappedRatings.ifEmpty { m.squadRatings },
                                predictions = m.predictions,
                                h2h = resolvedH2h ?: m.h2h,
                                lineups = mappedLineups ?: m.lineups,
                                homeForm = liveHomeForm ?: m.homeForm,
                                awayForm = liveAwayForm ?: m.awayForm,
                                referee = base.referee ?: m.referee,
                                attendance = base.attendance ?: m.attendance,
                                weather = base.weather ?: m.weather,
                                remoteLeagueId = base.remoteLeagueId ?: m.remoteLeagueId,
                                leagueName = base.leagueName.ifBlank { m.leagueName },
                                leagueLogoUrl = base.leagueLogoUrl ?: m.leagueLogoUrl,
                                matchDateIso = base.matchDateIso.ifBlank { m.matchDateIso }
                            )
                        } else m
                    }

                    _matches.update { it.map(updater) }
                    _dayMatches.update { it.map(updater) }
                }
            }
        }
    }

    private fun processLeagueCatalog(dtos: List<PitchLeagueDto>) {
        if (dtos.isEmpty()) return
        val logos = _leagueLogos.value.toMutableMap()
        val summaries = mutableListOf<LeagueSummary>()

        dtos.forEach { dto ->
            val remoteId = dto.id?.takeIf { it.isNotBlank() } ?: return@forEach
            val name = dto.name?.takeIf { it.isNotBlank() } ?: return@forEach
            val mapped = resolveLeagueId(name, LeagueId.OTHER, dto.countryCode)
            val logo = dto.imageUrl?.takeIf { it.isNotBlank() }
            if (mapped != LeagueId.OTHER && logo != null && !logos.containsKey(mapped)) {
                logos[mapped] = logo
            }
            val summary = LeagueSummary(
                leagueId = mapped,
                remoteId = remoteId,
                name = name,
                shortName = if (mapped != LeagueId.OTHER) mapped.shortName else name,
                country = dto.countryCode?.uppercase(Locale.US) ?: mapped.country,
                logoUrl = logo
            )
            summaries.add(summary)
            remoteLeagueById[remoteId] = summary
            if (mapped != LeagueId.OTHER && !remoteLeagueByEnum.containsKey(mapped)) {
                remoteLeagueByEnum[mapped] = summary
            }
        }

        // Fill in any known LeagueId entries not directly returned with their fallback metadata
        val representedEnums = summaries.map { it.leagueId }.toSet()
        val extras = LeagueId.entries
            .filter { it != LeagueId.OTHER && it !in representedEnums }
            .map { LeagueSummary(leagueId = it, logoUrl = logos[it]) }

        _leagueLogos.value = logos
        _remoteLeagues.value = (summaries + extras).sortedWith(
            compareBy<LeagueSummary>(
                { if (it.leagueId == LeagueId.OTHER) 1 else 0 },
                { it.leagueId.ordinal },
                { it.name }
            )
        )
    }

    private fun collectLogosFromMatches(list: List<Match>) {
        val logos = _leagueLogos.value.toMutableMap()
        var changed = false
        list.forEach { m ->
            val url = m.leagueLogoUrl?.takeIf { it.isNotBlank() }
            if (m.leagueId != LeagueId.OTHER && url != null && !logos.containsKey(m.leagueId)) {
                logos[m.leagueId] = url
                changed = true
            }
        }
        if (changed) {
            _leagueLogos.value = logos
        }
    }

    private fun enrichMatchesWithPool(targets: List<Match>, pool: List<Match>): List<Match> {
        val logos = _leagueLogos.value
        return targets.map { m ->
            val hForm = computeTeamFormFromMatches(m.homeTeam, pool) ?: m.homeForm
            val aForm = computeTeamFormFromMatches(m.awayTeam, pool) ?: m.awayForm
            val poolH2h = m.h2h ?: computeH2hFromMatches(m, pool)
            val logo = m.leagueLogoUrl ?: logos[m.leagueId]
            m.copy(
                homeForm = hForm,
                awayForm = aForm,
                h2h = poolH2h,
                leagueLogoUrl = logo
            )
        }
    }

    private fun mergeIntoAllMatches(incoming: List<Match>) {
        _matches.update { current ->
            val byId = LinkedHashMap<String, Match>(current.size + incoming.size)
            current.forEach { byId[it.id] = it }
            incoming.forEach { m ->
                val prev = byId[m.id]
                byId[m.id] = if (prev != null) {
                    m.copy(
                        events = m.events.ifEmpty { prev.events },
                        stats = m.stats ?: prev.stats,
                        squadRatings = m.squadRatings.ifEmpty { prev.squadRatings },
                        h2h = m.h2h ?: prev.h2h,
                        lineups = m.lineups ?: prev.lineups,
                        homeForm = m.homeForm ?: prev.homeForm,
                        awayForm = m.awayForm ?: prev.awayForm,
                        leagueLogoUrl = m.leagueLogoUrl ?: prev.leagueLogoUrl
                    )
                } else m
            }
            sortGlobalMatches(byId.values.toList())
        }
    }

    private fun sortDayMatches(list: List<Match>): List<Match> =
        list.sortedWith(
            compareBy<Match>(
                {
                    when (it.status) {
                        MatchStatus.LIVE -> 0
                        MatchStatus.UPCOMING -> 1
                        MatchStatus.FINISHED -> 2
                    }
                },
                { it.leagueId.ordinal },
                { it.kickoffEpochMillis }
            )
        )

    private fun sortGlobalMatches(list: List<Match>): List<Match> {
        val nowMillis = System.currentTimeMillis()
        return list.sortedWith(
            compareBy<Match>(
                { if (it.isToday) 0 else if (it.kickoffEpochMillis >= nowMillis) 1 else 2 },
                {
                    if (it.isToday) {
                        when (it.status) {
                            MatchStatus.LIVE -> 0
                            MatchStatus.UPCOMING -> 1
                            MatchStatus.FINISHED -> 2
                        }
                    } else 0
                },
                {
                    if (it.kickoffEpochMillis >= nowMillis || it.isToday) it.kickoffEpochMillis
                    else -it.kickoffEpochMillis
                }
            )
        )
    }

    private suspend fun seedFromFallback(status: DataSourceStatus) {
        usingFallback = true
        if (_matches.value.isEmpty()) {
            _matches.value = fallback.matches.first()
        }
        fallback.loadMatchesForDate(currentSelectedDate)
        _dayMatches.value = fallback.dayMatches.first()
        if (_remoteLeagues.value.isEmpty()) {
            _remoteLeagues.value = fallback.remoteLeagues.first()
        }
        _dataSourceStatus.value = status
    }

    override fun getStandings(leagueId: LeagueId): List<StandingRow> {
        if (!usingFallback) return liveStandings[leagueId].orEmpty()
        return fallback.getStandings(leagueId)
    }

    override fun getTransfers(): List<TransferNews> = fallback.getTransfers()

    override fun getPredictionHistory(): List<UserPredictionRecord> = fallback.getPredictionHistory()

    override suspend fun submitPrediction(matchId: String, choice: PredictionChoice) {
        val prev = (fallback.userPredictions as StateFlow<Map<String, PredictionChoice>>).value[matchId]
        fallback.submitPrediction(matchId, choice)
        if (prev == choice) return
        val updater: (Match) -> Match = { match ->
            if (match.id != matchId) match
            else {
                val p = match.predictions
                var h = p.homeVotes
                var d = p.drawVotes
                var a = p.awayVotes
                when (prev) {
                    PredictionChoice.HOME -> h = (h - 15).coerceAtLeast(0)
                    PredictionChoice.DRAW -> d = (d - 15).coerceAtLeast(0)
                    PredictionChoice.AWAY -> a = (a - 15).coerceAtLeast(0)
                    null -> {}
                }
                when (choice) {
                    PredictionChoice.HOME -> h += 15
                    PredictionChoice.DRAW -> d += 15
                    PredictionChoice.AWAY -> a += 15
                }
                match.copy(predictions = p.copy(homeVotes = h, drawVotes = d, awayVotes = a))
            }
        }
        _matches.update { it.map(updater) }
        _dayMatches.update { it.map(updater) }
    }

    override suspend fun toggleFavoriteMatch(matchId: String) = fallback.toggleFavoriteMatch(matchId)

    override suspend fun toggleFavoriteTeam(teamId: String) = fallback.toggleFavoriteTeam(teamId)
}
