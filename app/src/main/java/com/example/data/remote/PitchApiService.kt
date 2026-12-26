package com.example.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit contract for https://api.pitchapi.dev/v1/
 * Authentication is attached via OkHttp interceptor using the X-API-KEY header
 * and BuildConfig.PITCHAPI_API_KEY.
 */
interface PitchApiService {

    @GET("leagues")
    suspend fun getLeagues(): PitchApiEnvelope<PitchLeaguesData>

    @GET("leagues/{id}/matches")
    suspend fun getLeagueMatches(
        @Path("id") leagueId: String,
        @Query("season") season: String? = null,
        @Query("status") status: String = "all"
    ): PitchApiEnvelope<PitchMatchesData>

    @GET("date/{date}")
    suspend fun getMatchesByDate(
        @Path("date") date: String,
        @Query("status") status: String = "all"
    ): PitchApiEnvelope<PitchMatchesData>

    @GET("matches/{id}")
    suspend fun getMatchDetail(
        @Path("id") matchId: String
    ): PitchApiEnvelope<PitchMatchDto>

    @GET("matches/{id}/events")
    suspend fun getMatchEvents(
        @Path("id") matchId: String
    ): PitchApiEnvelope<PitchEventsData>

    @GET("matches/{id}/stats")
    suspend fun getMatchStats(
        @Path("id") matchId: String
    ): PitchApiEnvelope<PitchStatsData>

    @GET("matches/{id}/h2h")
    suspend fun getMatchH2h(
        @Path("id") matchId: String
    ): PitchApiEnvelope<PitchH2hData>

    @GET("matches/{id}/lineups")
    suspend fun getMatchLineups(
        @Path("id") matchId: String
    ): PitchApiEnvelope<PitchLineupsData>
}
