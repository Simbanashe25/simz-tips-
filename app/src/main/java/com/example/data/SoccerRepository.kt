package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

sealed interface DataSourceStatus {
    data object Loading : DataSourceStatus
    data class Live(val lastUpdatedLabel: String, val matchCount: Int) : DataSourceStatus
    data object MissingApiKey : DataSourceStatus
    data class FallbackMock(val reason: String) : DataSourceStatus
}

/**
 * Clean repository contract backed by LiveSoccerRepository (Big Balls Sports Data API)
 * with seamless fallback to MockSoccerRepository when offline or awaiting an API key.
 */
interface SoccerRepository {
    val matches: Flow<List<Match>>
    val dayMatches: Flow<List<Match>>
        get() = matches
    val leagueLogos: Flow<Map<LeagueId, String>>
        get() = MutableStateFlow(emptyMap())
    val remoteLeagues: Flow<List<LeagueSummary>>
        get() = MutableStateFlow(emptyList())
    val userPredictions: Flow<Map<String, PredictionChoice>>
    val favoriteMatchIds: Flow<Set<String>>
    val favoriteTeamIds: Flow<Set<String>>
    val dataSourceStatus: StateFlow<DataSourceStatus>
        get() = MutableStateFlow(DataSourceStatus.FallbackMock("Mock preview data"))

    fun getStandings(leagueId: LeagueId): List<StandingRow>
    fun getTransfers(): List<TransferNews>
    fun getPredictionHistory(): List<UserPredictionRecord>

    suspend fun refresh() {}
    suspend fun loadMatchDetail(matchId: String) {}
    suspend fun loadMatchesForDate(dateStr: String, forceRefresh: Boolean = false) {}
    suspend fun ensureDateMatchesLoaded(dateStr: String, forceRefresh: Boolean = false) {}
    suspend fun loadLeagueMatches(leagueId: LeagueId, remoteLeagueId: String? = null) {}
    suspend fun submitPrediction(matchId: String, choice: PredictionChoice)
    suspend fun toggleFavoriteMatch(matchId: String)
    suspend fun toggleFavoriteTeam(teamId: String)
}
