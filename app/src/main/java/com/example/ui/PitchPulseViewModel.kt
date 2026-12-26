package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DataSourceStatus
import com.example.data.LeagueId
import com.example.data.LeagueSummary
import com.example.data.LiveSoccerRepository
import com.example.data.Match
import com.example.data.MatchFilterCriteria
import com.example.data.MatchStatus
import com.example.data.PredictionChoice
import com.example.data.SoccerRepository
import com.example.data.StandingRow
import com.example.data.TableFilter
import com.example.data.TransferNews
import com.example.data.UserPredictionRecord
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PitchPulseUiState(
    val matches: List<Match> = emptyList(),
    val dayMatches: List<Match> = emptyList(),
    val leagueLogos: Map<LeagueId, String> = emptyMap(),
    val remoteLeagues: List<LeagueSummary> = emptyList(),
    val userPredictions: Map<String, PredictionChoice> = emptyMap(),
    val favoriteMatchIds: Set<String> = emptySet(),
    val favoriteTeamIds: Set<String> = emptySet(),
    val transfers: List<TransferNews> = emptyList(),
    val predictionHistory: List<UserPredictionRecord> = emptyList(),
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
    val selectedLeagueFilter: LeagueId? = null,
    val selectedDate: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()),
    val activeTableLeague: LeagueId = LeagueId.PREMIER_LEAGUE,
    val activeTableFilter: TableFilter = TableFilter.FULL,
    val activeLeagueTarget: LeagueSummary = LeagueSummary(LeagueId.PREMIER_LEAGUE),
    val dataSourceStatus: DataSourceStatus = DataSourceStatus.Loading,
    val isLoadingDetail: Boolean = false,
    val isLoadingLeagueMatches: Boolean = false,
    val filterCriteria: MatchFilterCriteria = MatchFilterCriteria(),
    val isLoadingFilterDate: Boolean = false,
    val bttsPicks: Map<String, Boolean> = emptyMap(),
    val over25Picks: Map<String, Boolean> = emptyMap()
) {
    val isLoading: Boolean get() = dataSourceStatus is DataSourceStatus.Loading

    val filteredDayMatches: List<Match>
        get() = dayMatches.filter { match ->
            searchQuery.isBlank() ||
                match.homeTeam.name.contains(searchQuery, ignoreCase = true) ||
                match.awayTeam.name.contains(searchQuery, ignoreCase = true) ||
                match.leagueName.contains(searchQuery, ignoreCase = true) ||
                match.leagueId.displayName.contains(searchQuery, ignoreCase = true) ||
                match.tourLabel.contains(searchQuery, ignoreCase = true)
        }

    val filteredMatches: List<Match>
        get() = matches.filter { match ->
            val leagueOk = selectedLeagueFilter == null || match.leagueId == selectedLeagueFilter
            val queryOk = searchQuery.isBlank() ||
                match.homeTeam.name.contains(searchQuery, ignoreCase = true) ||
                match.awayTeam.name.contains(searchQuery, ignoreCase = true) ||
                match.leagueName.contains(searchQuery, ignoreCase = true) ||
                match.leagueId.displayName.contains(searchQuery, ignoreCase = true) ||
                match.tourLabel.contains(searchQuery, ignoreCase = true)
            leagueOk && queryOk
        }

    val activeLeagueMatches: List<Match>
        get() = matches.filter { match ->
            val target = activeLeagueTarget
            when {
                !target.remoteId.isNullOrBlank() ->
                    match.remoteLeagueId == target.remoteId ||
                        (match.remoteLeagueId.isNullOrBlank() && match.leagueName.equals(target.name, ignoreCase = true))
                target.leagueId != LeagueId.OTHER ->
                    match.leagueId == target.leagueId
                else ->
                    match.leagueName.equals(target.name, ignoreCase = true)
            }
        }

    val liveMatches: List<Match> get() = matches.filter { it.status == MatchStatus.LIVE }
    val featuredPredictionMatch: Match?
        get() = matches.firstOrNull { it.id == "m_liv_wat" }
            ?: matches.firstOrNull { it.status == MatchStatus.UPCOMING }
            ?: matches.firstOrNull()

    val accuracyPercent: Int
        get() {
            val settled = predictionHistory.filter { it.isCorrect != null }
            if (settled.isEmpty()) return 0
            val correct = settled.count { it.isCorrect == true }
            return ((correct.toFloat() / settled.size) * 100f).toInt()
        }
    val totalPoints: Int get() = predictionHistory.sumOf { it.pointsEarned }
}

class PitchPulseViewModel(
    private val repository: SoccerRepository = LiveSoccerRepository()
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _isSearchActive = MutableStateFlow(false)
    private val _selectedLeagueFilter = MutableStateFlow<LeagueId?>(null)
    private val _selectedDate = MutableStateFlow(
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    )
    private val _activeTableLeague = MutableStateFlow(LeagueId.PREMIER_LEAGUE)
    private val _activeTableFilter = MutableStateFlow(TableFilter.FULL)
    private val _activeLeagueTarget = MutableStateFlow(LeagueSummary(LeagueId.PREMIER_LEAGUE))
    private val _isLoadingDetail = MutableStateFlow(false)
    private val _isLoadingLeagueMatches = MutableStateFlow(false)
    private val _filterCriteria = MutableStateFlow(MatchFilterCriteria())
    private val _isLoadingFilterDate = MutableStateFlow(false)
    private val _bttsPicks = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    private val _over25Picks = MutableStateFlow<Map<String, Boolean>>(emptyMap())

    private val repoFlow = combine(
        repository.matches,
        repository.dayMatches,
        repository.leagueLogos,
        repository.remoteLeagues,
        repository.dataSourceStatus
    ) { matches, dayMatches, logos, leagues, status ->
        RepoSnapshot(matches, dayMatches, logos, leagues, status)
    }

    private val marketPicksFlow = combine(_bttsPicks, _over25Picks) { btts, over25 ->
        btts to over25
    }

    private val userFlow = combine(
        repository.userPredictions,
        repository.favoriteMatchIds,
        repository.favoriteTeamIds,
        _filterCriteria,
        marketPicksFlow
    ) { preds, favMatches, favTeams, filterCriteria, marketPicks ->
        UserSnapshot(preds, favMatches, favTeams, filterCriteria, marketPicks.first, marketPicks.second)
    }

    private val uiFiltersFlow = combine(
        _searchQuery,
        _isSearchActive,
        _selectedLeagueFilter,
        _selectedDate,
        _activeTableLeague
    ) { query, searchActive, leagueFilter, dateStr, tableLeague ->
        UiFiltersSnapshot(query, searchActive, leagueFilter, dateStr, tableLeague)
    }

    private val screenStateFlow = combine(
        _activeTableFilter,
        _activeLeagueTarget,
        _isLoadingDetail,
        _isLoadingLeagueMatches,
        _isLoadingFilterDate
    ) { tableFilter, leagueTarget, loadingDetail, loadingLeague, loadingFilterDate ->
        ScreenSnapshot(tableFilter, leagueTarget, loadingDetail, loadingLeague, loadingFilterDate)
    }

    val uiState: StateFlow<PitchPulseUiState> = combine(
        repoFlow,
        userFlow,
        uiFiltersFlow,
        screenStateFlow
    ) { repo, user, filters, screen ->
        PitchPulseUiState(
            matches = repo.matches,
            dayMatches = repo.dayMatches,
            leagueLogos = repo.logos,
            remoteLeagues = repo.leagues,
            userPredictions = user.predictions,
            favoriteMatchIds = user.favoriteMatchIds,
            favoriteTeamIds = user.favoriteTeamIds,
            transfers = repository.getTransfers(),
            predictionHistory = repository.getPredictionHistory(),
            searchQuery = filters.searchQuery,
            isSearchActive = filters.isSearchActive,
            selectedLeagueFilter = filters.selectedLeagueFilter,
            selectedDate = filters.selectedDate,
            activeTableLeague = filters.activeTableLeague,
            activeTableFilter = screen.tableFilter,
            activeLeagueTarget = screen.leagueTarget,
            dataSourceStatus = repo.status,
            isLoadingDetail = screen.isLoadingDetail,
            isLoadingLeagueMatches = screen.isLoadingLeagueMatches,
            filterCriteria = user.filterCriteria,
            isLoadingFilterDate = screen.isLoadingFilterDate,
            bttsPicks = user.bttsPicks,
            over25Picks = user.over25Picks
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PitchPulseUiState()
    )

    private var refreshJob: Job? = null
    private var detailJob: Job? = null
    private var activeDetailMatchId: String? = null
    private var leagueRefreshJob: Job? = null
    private var filterDateJob: Job? = null

    init {
        refreshData()
    }

    fun refreshData() {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            repository.refresh()
        }
    }

    fun loadMatchDetail(matchId: String) {
        if (detailJob?.isActive == true && activeDetailMatchId == matchId) return
        detailJob?.cancel()
        activeDetailMatchId = matchId
        detailJob = viewModelScope.launch {
            _isLoadingDetail.value = true
            try {
                repository.loadMatchDetail(matchId)
            } finally {
                _isLoadingDetail.value = false
            }
        }
    }

    fun openLeagueMatches(
        leagueId: LeagueId,
        remoteLeagueId: String? = null,
        leagueName: String? = null,
        logoUrl: String? = null
    ) {
        val currentState = uiState.value
        val catalogMatch = currentState.remoteLeagues.firstOrNull {
            !remoteLeagueId.isNullOrBlank() && it.remoteId == remoteLeagueId
        } ?: currentState.remoteLeagues.firstOrNull {
            !leagueName.isNullOrBlank() && it.name.equals(leagueName, ignoreCase = true)
        } ?: currentState.remoteLeagues.firstOrNull {
            leagueId != LeagueId.OTHER && it.leagueId == leagueId
        }
        val target = LeagueSummary(
            leagueId = catalogMatch?.leagueId ?: leagueId,
            remoteId = remoteLeagueId ?: catalogMatch?.remoteId,
            name = leagueName?.takeIf { it.isNotBlank() } ?: catalogMatch?.name ?: leagueId.displayName,
            shortName = if (leagueId != LeagueId.OTHER) leagueId.shortName else (leagueName ?: catalogMatch?.shortName ?: leagueId.shortName),
            country = catalogMatch?.country ?: leagueId.country,
            logoUrl = logoUrl ?: catalogMatch?.logoUrl ?: currentState.leagueLogos[leagueId]
        )
        _activeLeagueTarget.value = target
        leagueRefreshJob?.cancel()
        leagueRefreshJob = viewModelScope.launch {
            _isLoadingLeagueMatches.value = true
            try {
                repository.loadLeagueMatches(leagueId, target.remoteId)
            } finally {
                _isLoadingLeagueMatches.value = false
            }
        }
    }

    fun refreshActiveLeagueMatches() {
        val target = _activeLeagueTarget.value
        if (leagueRefreshJob?.isActive == true) return
        leagueRefreshJob = viewModelScope.launch {
            _isLoadingLeagueMatches.value = true
            try {
                repository.loadLeagueMatches(target.leagueId, target.remoteId)
            } finally {
                _isLoadingLeagueMatches.value = false
            }
        }
    }

    fun getStandingsFor(leagueId: LeagueId): List<StandingRow> {
        val raw = repository.getStandings(leagueId)
        return when (_activeTableFilter.value) {
            TableFilter.FULL -> raw
            TableFilter.HOME -> raw.sortedByDescending { it.homePoints }
            TableFilter.AWAY -> raw.sortedByDescending { it.awayPoints }
            TableFilter.FORM -> raw.sortedByDescending { row ->
                row.form.sumOf { if (it == "W") 3 else if (it == "D") 1 else 0 }
            }
        }
    }

    fun submitPrediction(matchId: String, choice: PredictionChoice) {
        viewModelScope.launch {
            repository.submitPrediction(matchId, choice)
        }
    }

    fun selectBttsPick(matchId: String, bttsYes: Boolean) {
        val current = _bttsPicks.value
        _bttsPicks.value = if (current[matchId] == bttsYes) {
            current - matchId
        } else {
            current + (matchId to bttsYes)
        }
    }

    fun selectOver25Pick(matchId: String, over25: Boolean) {
        val current = _over25Picks.value
        _over25Picks.value = if (current[matchId] == over25) {
            current - matchId
        } else {
            current + (matchId to over25)
        }
    }

    fun toggleFavoriteMatch(matchId: String) {
        viewModelScope.launch {
            repository.toggleFavoriteMatch(matchId)
        }
    }

    fun toggleFavoriteTeam(teamId: String) {
        viewModelScope.launch {
            repository.toggleFavoriteTeam(teamId)
        }
    }

    fun setSearchActive(active: Boolean) {
        _isSearchActive.value = active
        if (!active) _searchQuery.value = ""
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun selectLeagueFilter(leagueId: LeagueId?) {
        _selectedLeagueFilter.value = leagueId
    }

    fun selectDate(dateStr: String) {
        _selectedDate.value = dateStr
        viewModelScope.launch {
            repository.loadMatchesForDate(dateStr)
        }
    }

    fun selectTableLeague(leagueId: LeagueId) {
        _activeTableLeague.value = leagueId
    }

    fun selectTableFilter(filter: TableFilter) {
        _activeTableFilter.value = filter
    }

    fun updateFilterCriteria(criteria: MatchFilterCriteria) {
        _filterCriteria.value = criteria
    }

    fun selectFilterDate(dateStr: String?) {
        _filterCriteria.value = _filterCriteria.value.copy(selectedDate = dateStr)
        if (dateStr == null) return
        filterDateJob?.cancel()
        filterDateJob = viewModelScope.launch {
            _isLoadingFilterDate.value = true
            try {
                repository.ensureDateMatchesLoaded(dateStr)
            } finally {
                _isLoadingFilterDate.value = false
            }
        }
    }

    fun refreshFiltersScreen() {
        refreshData()
        val selectedFilterDate = _filterCriteria.value.selectedDate ?: return
        filterDateJob?.cancel()
        filterDateJob = viewModelScope.launch {
            _isLoadingFilterDate.value = true
            try {
                repository.ensureDateMatchesLoaded(selectedFilterDate, forceRefresh = true)
            } finally {
                _isLoadingFilterDate.value = false
            }
        }
    }

    private data class RepoSnapshot(
        val matches: List<Match>,
        val dayMatches: List<Match>,
        val logos: Map<LeagueId, String>,
        val leagues: List<LeagueSummary>,
        val status: DataSourceStatus
    )

    private data class UserSnapshot(
        val predictions: Map<String, PredictionChoice>,
        val favoriteMatchIds: Set<String>,
        val favoriteTeamIds: Set<String>,
        val filterCriteria: MatchFilterCriteria,
        val bttsPicks: Map<String, Boolean>,
        val over25Picks: Map<String, Boolean>
    )

    private data class UiFiltersSnapshot(
        val searchQuery: String,
        val isSearchActive: Boolean,
        val selectedLeagueFilter: LeagueId?,
        val selectedDate: String,
        val activeTableLeague: LeagueId
    )

    private data class ScreenSnapshot(
        val tableFilter: TableFilter,
        val leagueTarget: LeagueSummary,
        val isLoadingDetail: Boolean,
        val isLoadingLeagueMatches: Boolean,
        val isLoadingFilterDate: Boolean
    )
}
