package com.example.data

import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MockSoccerRepository : SoccerRepository {

    object Teams {
        val liverpool = Team("liv", "Liverpool", "Liverpool", "LIV", Color(0xFFC8102E), Color(0xFF00B2A9), Color(0xFFF6EB61), CrestStyle.SHIELD)
        val leicester = Team("lei", "Leicester city", "Leicester", "LEI", Color(0xFF003090), Color(0xFFFDBE11), Color.White, CrestStyle.CIRCLE)
        val manCity = Team("mci", "Man City", "Man City", "MCI", Color(0xFF6CABDD), Color(0xFF1C2C5B), Color(0xFFFFC659), CrestStyle.CIRCLE)
        val chelsea = Team("che", "Chelsea", "Chelsea", "CHE", Color(0xFF034694), Color(0xFFDBA111), Color.White, CrestStyle.CIRCLE)
        val manUtd = Team("mun", "Man Utd", "Man Utd", "MUN", Color(0xFFDA291C), Color(0xFFFBE122), Color(0xFF111111), CrestStyle.SHIELD)
        val wolves = Team("wol", "Wolverhampton", "Wolves", "WOL", Color(0xFFFDB913), Color(0xFF231F20), Color.White, CrestStyle.HEXAGON)
        val tottenham = Team("tot", "Tottenham", "Tottenham", "TOT", Color(0xFF132257), Color(0xFFFFFFFF), Color(0xFF9AA4AE), CrestStyle.MONOGRAM)
        val sheffield = Team("shu", "Sheffield United", "Sheffield Utd", "SHU", Color(0xFFEE2737), Color(0xFF111111), Color.White, CrestStyle.CIRCLE)
        val arsenal = Team("ars", "Arsenal", "Arsenal", "ARS", Color(0xFFEF0107), Color(0xFF063672), Color(0xFF9C824A), CrestStyle.SHIELD)
        val crystalPalace = Team("cry", "Crystal Palace", "C. Palace", "CRY", Color(0xFF1B458F), Color(0xFFC4122E), Color(0xFFA7A5A6), CrestStyle.SHIELD)
        val newcastle = Team("new", "Newcastle", "Newcastle", "NEW", Color(0xFF241F20), Color(0xFFFFFFFF), Color(0xFF41B6E6), CrestStyle.STRIPES)
        val brighton = Team("bha", "Brighton", "Brighton", "BHA", Color(0xFF0057B8), Color(0xFFFFCD00), Color.White, CrestStyle.CIRCLE)
        val burnley = Team("bur", "Burnley", "Burnley", "BUR", Color(0xFF6C1D45), Color(0xFF99D6EA), Color(0xFFEDE939), CrestStyle.SHIELD)
        val westHam = Team("whu", "West Ham", "West Ham", "WHU", Color(0xFF7A263A), Color(0xFF1BB1E7), Color(0xFFF3D459), CrestStyle.SHIELD)
        val astonVilla = Team("avl", "Aston Villa", "Aston Villa", "AVL", Color(0xFF670E36), Color(0xFF95BFE5), Color(0xFFFEE505), CrestStyle.SHIELD)
        val southampton = Team("sou", "Southampton", "Southampton", "SOU", Color(0xFFD71920), Color(0xFF130C0E), Color.White, CrestStyle.SHIELD)
        val norwich = Team("nor", "Norwich City", "Norwich", "NOR", Color(0xFF00A650), Color(0xFFFFF200), Color.White, CrestStyle.SHIELD)
        val everton = Team("eve", "Everton", "Everton", "EVE", Color(0xFF003399), Color(0xFFFFFFFF), Color(0xFFCBD5E1), CrestStyle.SHIELD)
        val watford = Team("wat", "Watford", "Watford", "WAT", Color(0xFFFBEE23), Color(0xFFED2127), Color(0xFF111111), CrestStyle.HEXAGON)

        // Serie A
        val inter = Team("int", "Inter", "Inter", "INT", Color(0xFF010E80), Color(0xFF000000), Color(0xFFD1B464), CrestStyle.CIRCLE)
        val roma = Team("rom", "Roma", "Roma", "ROM", Color(0xFF8E1F2F), Color(0xFFF0BC42), Color.White, CrestStyle.SHIELD)
        val juventus = Team("juv", "Juventus", "Juventus", "JUV", Color(0xFF111111), Color(0xFFFFFFFF), Color(0xFF9AA4AE), CrestStyle.STRIPES)
        val lazio = Team("laz", "Lazio", "Lazio", "LAZ", Color(0xFF87D8F7), Color(0xFF153668), Color.White, CrestStyle.SHIELD)
        val milan = Team("mil", "AC Milan", "AC Milan", "MIL", Color(0xFFFB090B), Color(0xFF111111), Color.White, CrestStyle.STRIPES)
        val napoli = Team("nap", "Napoli", "Napoli", "NAP", Color(0xFF12A0D7), Color(0xFF003C82), Color.White, CrestStyle.CIRCLE)

        // La Liga
        val realMadrid = Team("rma", "Real Madrid", "Real Madrid", "RMA", Color(0xFF00529F), Color(0xFFFEBE10), Color.White, CrestStyle.CIRCLE)
        val barcelona = Team("bar", "Barcelona", "Barcelona", "BAR", Color(0xFFA50044), Color(0xFF004D98), Color(0xFFEDBB00), CrestStyle.SHIELD)
        val atletico = Team("atm", "Atletico", "Atletico", "ATM", Color(0xFFCB3524), Color(0xFF272E61), Color.White, CrestStyle.STRIPES)
        val sevilla = Team("sev", "Sevilla", "Sevilla", "SEV", Color(0xFFD4021D), Color(0xFFFFFFFF), Color(0xFFD1B464), CrestStyle.SHIELD)
    }

    private val initialMatches = listOf(
        // Featured Upcoming Prediction Card matching Screenshot 4
        Match(
            id = "m_liv_wat",
            leagueId = LeagueId.PREMIER_LEAGUE,
            tourLabel = "BPL, 17th tour",
            dateGroupLabel = "14th December, Saturday",
            dateShort = "14th December",
            kickoffTime = "15:30",
            stadium = "Anfield",
            homeTeam = Teams.liverpool,
            awayTeam = Teams.watford,
            status = MatchStatus.UPCOMING,
            predictions = PredictionVotes(
                homeVotes = 1820,
                drawVotes = 140,
                awayVotes = 40,
                modelConfidence = "Very High",
                predictedScore = "3 - 0",
                tipsterSummary = "Liverpool are unbeaten in 16 league matches and average 2.5 goals at Anfield."
            ),
            squadRatings = listOf(
                SquadRating("Attack", 9.1f, 6.8f),
                SquadRating("Midfield", 8.6f, 7.1f),
                SquadRating("Defense", 8.8f, 6.5f)
            )
        ),
        // Finished Feature Match matching Screenshot 2
        Match(
            id = "m_mci_mun",
            leagueId = LeagueId.PREMIER_LEAGUE,
            tourLabel = "BPL, 16th tour",
            dateGroupLabel = "Today",
            dateShort = "7th December",
            kickoffTime = "17:30",
            stadium = "Etihad",
            homeTeam = Teams.manCity,
            awayTeam = Teams.manUtd,
            homeScore = 1,
            awayScore = 2,
            status = MatchStatus.FINISHED,
            events = listOf(
                GoalEvent("e1", 85, "Nicolas Otamendi", isHomeTeam = true),
                GoalEvent("e2", 29, "Anthony Martial", assistBy = "Daniel James", isHomeTeam = false),
                GoalEvent("e3", 23, "Marcus Rashford", isHomeTeam = false, isPenalty = true)
            ),
            stats = MatchStats(
                homePossession = 72,
                awayPossession = 28,
                homeShots = 22,
                awayShots = 11,
                homeShotsOnTarget = 5,
                awayShotsOnTarget = 7,
                homeCorners = 16,
                awayCorners = 3,
                homeFouls = 10,
                awayFouls = 11,
                homeXg = 1.92f,
                awayXg = 1.64f,
                homePasses = 654,
                awayPasses = 262
            ),
            squadRatings = listOf(
                SquadRating("Overall", 7.1f, 7.6f),
                SquadRating("Attack", 7.4f, 8.1f),
                SquadRating("Defense", 6.5f, 7.8f)
            ),
            predictions = PredictionVotes(
                homeVotes = 620,
                drawVotes = 210,
                awayVotes = 370,
                modelConfidence = "Medium",
                predictedScore = "2 - 1",
                tipsterSummary = "Counter-attacking pace gave United decisive transitions in the first half."
            )
        ),
        // Today Group - BPL, 15th tour (Screenshot 1)
        Match(
            id = "m_mun_tot",
            leagueId = LeagueId.PREMIER_LEAGUE,
            tourLabel = "BPL, 15th tour",
            dateGroupLabel = "Today",
            dateShort = "4th December",
            kickoffTime = "20:30",
            stadium = "Old Trafford",
            homeTeam = Teams.manUtd,
            awayTeam = Teams.tottenham,
            homeScore = 2,
            awayScore = 1,
            status = MatchStatus.FINISHED,
            events = listOf(
                GoalEvent("e4", 49, "Marcus Rashford", isHomeTeam = true, isPenalty = true),
                GoalEvent("e5", 39, "Dele Alli", isHomeTeam = false),
                GoalEvent("e6", 6, "Marcus Rashford", assistBy = "Jesse Lingard", isHomeTeam = true)
            ),
            stats = MatchStats(47, 53, 12, 8, 5, 4, 5, 3, 12, 13, 1.85f, 0.92f, 412, 468),
            squadRatings = listOf(
                SquadRating("Overall", 7.5f, 6.8f),
                SquadRating("Attack", 7.9f, 7.1f),
                SquadRating("Defense", 7.2f, 6.6f)
            ),
            predictions = PredictionVotes(480, 300, 320, "Medium", "2 - 1", "Strong home edge in big fixtures.")
        ),
        Match(
            id = "m_wol_whu",
            leagueId = LeagueId.PREMIER_LEAGUE,
            tourLabel = "BPL, 15th tour",
            dateGroupLabel = "Today",
            dateShort = "4th December",
            kickoffTime = "20:30",
            stadium = "Molineux",
            homeTeam = Teams.wolves,
            awayTeam = Teams.westHam,
            homeScore = 2,
            awayScore = 0,
            status = MatchStatus.FINISHED,
            events = listOf(
                GoalEvent("e7", 86, "Patrick Cutrone", assistBy = "Pedro Neto", isHomeTeam = true),
                GoalEvent("e8", 23, "Leander Dendoncker", assistBy = "Joao Moutinho", isHomeTeam = true)
            ),
            stats = MatchStats(54, 46, 15, 7, 6, 2, 7, 3, 9, 10, 1.98f, 0.54f, 488, 404),
            squadRatings = listOf(SquadRating("Overall", 7.4f, 6.4f), SquadRating("Attack", 7.6f, 6.3f)),
            predictions = PredictionVotes(610, 220, 170, "High", "2 - 0", "Wolves unbeaten run at Molineux continues.")
        ),
        Match(
            id = "m_lei_wat",
            leagueId = LeagueId.PREMIER_LEAGUE,
            tourLabel = "BPL, 15th tour",
            dateGroupLabel = "Today",
            dateShort = "4th December",
            kickoffTime = "20:30",
            stadium = "King Power",
            homeTeam = Teams.leicester,
            awayTeam = Teams.watford,
            homeScore = 2,
            awayScore = 0,
            status = MatchStatus.FINISHED,
            events = listOf(
                GoalEvent("e9", 90, "James Maddison", assistBy = "Ayoze Perez", isHomeTeam = true),
                GoalEvent("e10", 55, "Jamie Vardy", isHomeTeam = true, isPenalty = true)
            ),
            stats = MatchStats(63, 37, 17, 5, 7, 1, 9, 2, 7, 11, 2.34f, 0.39f, 598, 344),
            squadRatings = listOf(SquadRating("Overall", 7.8f, 6.2f), SquadRating("Defense", 8.0f, 6.4f)),
            predictions = PredictionVotes(840, 120, 40, "Very High", "2 - 0", "Clinical Leicester control possession throughout.")
        ),
        Match(
            id = "m_che_avl",
            leagueId = LeagueId.PREMIER_LEAGUE,
            tourLabel = "BPL, 15th tour",
            dateGroupLabel = "Today",
            dateShort = "4th December",
            kickoffTime = "20:30",
            stadium = "Stamford Bridge",
            homeTeam = Teams.chelsea,
            awayTeam = Teams.astonVilla,
            homeScore = 2,
            awayScore = 1,
            status = MatchStatus.FINISHED,
            events = listOf(
                GoalEvent("e11", 48, "Mason Mount", assistBy = "Tammy Abraham", isHomeTeam = true),
                GoalEvent("e12", 41, "Trezeguet", assistBy = "Ahmed Elmohamady", isHomeTeam = false),
                GoalEvent("e13", 24, "Tammy Abraham", assistBy = "Reece James", isHomeTeam = true)
            ),
            stats = MatchStats(66, 34, 25, 8, 9, 3, 10, 4, 8, 12, 2.65f, 0.88f, 642, 326),
            squadRatings = listOf(SquadRating("Overall", 7.5f, 6.6f), SquadRating("Attack", 7.8f, 6.8f)),
            predictions = PredictionVotes(790, 130, 80, "High", "2 - 1", "High shot volume at Stamford Bridge pays off.")
        ),
        Match(
            id = "m_sou_nor",
            leagueId = LeagueId.PREMIER_LEAGUE,
            tourLabel = "BPL, 15th tour",
            dateGroupLabel = "Today",
            dateShort = "4th December",
            kickoffTime = "20:45",
            stadium = "St Mary's",
            homeTeam = Teams.southampton,
            awayTeam = Teams.norwich,
            homeScore = 2,
            awayScore = 1,
            status = MatchStatus.FINISHED,
            events = listOf(
                GoalEvent("e14", 65, "Teemu Pukki", assistBy = "Alexander Tettey", isHomeTeam = false),
                GoalEvent("e15", 43, "Ryan Bertrand", assistBy = "Shane Long", isHomeTeam = true),
                GoalEvent("e16", 22, "Danny Ings", assistBy = "James Ward-Prowse", isHomeTeam = true)
            ),
            stats = MatchStats(46, 54, 14, 9, 6, 3, 6, 4, 11, 8, 1.72f, 0.96f, 388, 460),
            squadRatings = listOf(SquadRating("Overall", 7.1f, 6.5f), SquadRating("Attack", 7.4f, 6.7f)),
            predictions = PredictionVotes(540, 260, 200, "Medium", "2 - 1", "Set-piece delivery proves decisive.")
        ),
        Match(
            id = "m_liv_eve",
            leagueId = LeagueId.PREMIER_LEAGUE,
            tourLabel = "BPL, 15th tour",
            dateGroupLabel = "Today",
            dateShort = "4th December",
            kickoffTime = "21:15",
            stadium = "Anfield",
            homeTeam = Teams.liverpool,
            awayTeam = Teams.everton,
            homeScore = 5,
            awayScore = 2,
            status = MatchStatus.LIVE,
            liveMinute = 78,
            events = listOf(
                GoalEvent("e17", 45, "Sadio Mane", assistBy = "Trent Alexander-Arnold", isHomeTeam = true),
                GoalEvent("e18", 45, "Richarlison", assistBy = "Bernard", isHomeTeam = false),
                GoalEvent("e19", 31, "Divock Origi", assistBy = "Dejan Lovren", isHomeTeam = true),
                GoalEvent("e20", 21, "Michael Keane", isHomeTeam = false),
                GoalEvent("e21", 17, "Xherdan Shaqiri", assistBy = "Sadio Mane", isHomeTeam = true),
                GoalEvent("e22", 6, "Divock Origi", assistBy = "Sadio Mane", isHomeTeam = true)
            ),
            stats = MatchStats(59, 41, 14, 10, 8, 4, 6, 5, 8, 11, 3.12f, 1.41f, 514, 349),
            squadRatings = listOf(
                SquadRating("Overall", 8.6f, 6.7f),
                SquadRating("Attack", 9.3f, 7.1f),
                SquadRating("Midfield", 8.2f, 6.6f)
            ),
            predictions = PredictionVotes(880, 75, 45, "Very High", "3 - 1", "Relentless Merseyside derby attacking tempo.")
        ),
        // 5th December, Thursday (Screenshot 1)
        Match(
            id = "m_shu_new",
            leagueId = LeagueId.PREMIER_LEAGUE,
            tourLabel = "BPL, 15th tour",
            dateGroupLabel = "5th December, Thursday",
            dateShort = "5th December",
            kickoffTime = "22:30",
            stadium = "Bramall Lane",
            homeTeam = Teams.sheffield,
            awayTeam = Teams.newcastle,
            status = MatchStatus.UPCOMING,
            showDateHeader = true,
            predictions = PredictionVotes(560, 290, 150, "Medium", "1 - 0", "Tight defensive clash expected under the lights."),
            squadRatings = listOf(SquadRating("Overall", 7.1f, 6.8f), SquadRating("Defense", 7.6f, 7.0f))
        ),
        Match(
            id = "m_ars_bha",
            leagueId = LeagueId.PREMIER_LEAGUE,
            tourLabel = "BPL, 15th tour",
            dateGroupLabel = "5th December, Thursday",
            dateShort = "5th December",
            kickoffTime = "23:15",
            stadium = "Emirates Stadium",
            homeTeam = Teams.arsenal,
            awayTeam = Teams.brighton,
            status = MatchStatus.UPCOMING,
            predictions = PredictionVotes(640, 210, 150, "Medium", "2 - 1", "Arsenal create volume at home but remain open on transitions."),
            squadRatings = listOf(SquadRating("Overall", 7.3f, 6.9f), SquadRating("Attack", 7.8f, 6.8f))
        ),
        // 6th December, Friday - Serie A (Screenshot 1)
        Match(
            id = "m_int_rom",
            leagueId = LeagueId.SERIE_A,
            tourLabel = "Serie A, 15th tour",
            dateGroupLabel = "6th December, Friday",
            dateShort = "6th December",
            kickoffTime = "20:45",
            stadium = "San Siro",
            homeTeam = Teams.inter,
            awayTeam = Teams.roma,
            status = MatchStatus.UPCOMING,
            showDateHeader = true,
            predictions = PredictionVotes(590, 240, 170, "High", "2 - 1", "Inter's wing-backs and front two dominate Serie A home games."),
            squadRatings = listOf(SquadRating("Overall", 7.9f, 7.4f), SquadRating("Attack", 8.2f, 7.6f))
        ),
        Match(
            id = "m_juv_laz",
            leagueId = LeagueId.SERIE_A,
            tourLabel = "Serie A, 15th tour",
            dateGroupLabel = "6th December, Friday",
            dateShort = "6th December",
            kickoffTime = "22:45",
            stadium = "Allianz Stadium",
            homeTeam = Teams.juventus,
            awayTeam = Teams.lazio,
            status = MatchStatus.UPCOMING,
            predictions = PredictionVotes(520, 270, 210, "Medium", "1 - 1", "Two in-form Italian contenders meet in Turin."),
            squadRatings = listOf(SquadRating("Overall", 8.0f, 7.7f), SquadRating("Defense", 8.1f, 7.3f))
        ),
        // La Liga Upcoming
        Match(
            id = "m_rma_bar",
            leagueId = LeagueId.LA_LIGA,
            tourLabel = "La Liga, 17th tour",
            dateGroupLabel = "7th December, Saturday",
            dateShort = "7th December",
            kickoffTime = "21:00",
            stadium = "Santiago Bernabeu",
            homeTeam = Teams.realMadrid,
            awayTeam = Teams.barcelona,
            status = MatchStatus.UPCOMING,
            showDateHeader = true,
            predictions = PredictionVotes(470, 260, 270, "Medium", "2 - 2", "Balanced El Clasico matchup with high expected goals."),
            squadRatings = listOf(SquadRating("Overall", 8.5f, 8.4f), SquadRating("Attack", 8.6f, 8.8f))
        ),
        Match(
            id = "m_atm_sev",
            leagueId = LeagueId.LA_LIGA,
            tourLabel = "La Liga, 17th tour",
            dateGroupLabel = "7th December, Saturday",
            dateShort = "7th December",
            kickoffTime = "18:30",
            stadium = "Metropolitano",
            homeTeam = Teams.atletico,
            awayTeam = Teams.sevilla,
            status = MatchStatus.UPCOMING,
            predictions = PredictionVotes(510, 310, 180, "High", "1 - 0", "Classic low-scoring tactical battle expected."),
            squadRatings = listOf(SquadRating("Overall", 7.8f, 7.4f), SquadRating("Defense", 8.4f, 7.5f))
        ),
        // 21 Additional Global Football Leagues (Preview until live API sync)
        previewMatch("m_bl_bay_bvb", LeagueId.BUNDESLIGA, "Bundesliga, 15th tour", "Today", "18:30", "Allianz Arena",
            Team("fcb", "Bayern Munich", "Bayern", "FCB", Color(0xFFDC052D), Color(0xFF0066B2), crestStyle = CrestStyle.CIRCLE),
            Team("bvb", "Borussia Dortmund", "Dortmund", "BVB", Color(0xFFFDE100), Color(0xFF111111), crestStyle = CrestStyle.CIRCLE), 62, 18, 20),
        previewMatch("m_l1_psg_om", LeagueId.LIGUE_1, "Ligue 1, 16th tour", "Today", "20:45", "Parc des Princes",
            Team("psg", "Paris SG", "PSG", "PSG", Color(0xFF004170), Color(0xFFDA291C), crestStyle = CrestStyle.CIRCLE),
            Team("om", "Marseille", "Marseille", "OM", Color(0xFF2FAEE0), Color(0xFFFFFFFF), crestStyle = CrestStyle.SHIELD), 68, 18, 14),
        previewMatch("m_ucl_rma_bay", LeagueId.CHAMPIONS_LEAGUE, "UCL, Group Stage", "Today", "21:00", "Santiago Bernabeu",
            Teams.realMadrid,
            Team("bay_ucl", "Bayern Munich", "Bayern", "FCB", Color(0xFFDC052D), Color(0xFF0066B2), crestStyle = CrestStyle.CIRCLE), 48, 26, 26),
        previewMatch("m_uel_rom_sev", LeagueId.EUROPA_LEAGUE, "UEL, Matchday 6", "Today", "20:00", "Olimpico",
            Teams.roma, Teams.sevilla, 44, 29, 27),
        previewMatch("m_uecl_che_fio", LeagueId.CONFERENCE_LEAGUE, "UECL, Matchday 6", "Today", "18:45", "Stamford Bridge",
            Teams.chelsea,
            Team("fio", "Fiorentina", "Fiorentina", "FIO", Color(0xFF482E92), Color(0xFFD1B464), crestStyle = CrestStyle.DIAMOND), 61, 22, 17),
        previewMatch("m_ere_aja_psv", LeagueId.EREDIVISIE, "Eredivisie, 16th tour", "Today", "16:45", "Johan Cruyff Arena",
            Team("aja", "Ajax", "Ajax", "AJA", Color(0xFFD2122E), Color(0xFFFFFFFF), crestStyle = CrestStyle.CIRCLE),
            Team("psv", "PSV Eindhoven", "PSV", "PSV", Color(0xFFED1C24), Color(0xFF111111), crestStyle = CrestStyle.STRIPES), 49, 25, 26),
        previewMatch("m_pt_ben_por", LeagueId.PRIMEIRA_LIGA, "Liga Portugal, 14th tour", "Today", "21:30", "Estadio da Luz",
            Team("ben", "Benfica", "Benfica", "SLB", Color(0xFFE30613), Color(0xFFFFFFFF), crestStyle = CrestStyle.SHIELD),
            Team("por", "FC Porto", "Porto", "FCP", Color(0xFF00428C), Color(0xFFFFFFFF), crestStyle = CrestStyle.STRIPES), 46, 27, 27),
        previewMatch("m_ch_lee_sun", LeagueId.CHAMPIONSHIP, "Championship, 20th tour", "Today", "19:45", "Elland Road",
            Team("lee", "Leeds United", "Leeds", "LEE", Color(0xFF1D428A), Color(0xFFFFCD00), crestStyle = CrestStyle.SHIELD),
            Team("sun", "Sunderland", "Sunderland", "SUN", Color(0xFFEB172B), Color(0xFFFFFFFF), crestStyle = CrestStyle.STRIPES), 54, 24, 22),
        previewMatch("m_mls_mia_laf", LeagueId.MLS, "MLS, Regular Season", "Today", "23:00", "Chase Stadium",
            Team("mia", "Inter Miami", "Inter Miami", "MIA", Color(0xFFF7B5CD), Color(0xFF231F20), crestStyle = CrestStyle.CIRCLE),
            Team("laf", "LAFC", "LAFC", "LAF", Color(0xFF000000), Color(0xFFC39E6D), crestStyle = CrestStyle.SHIELD), 56, 22, 22),
        previewMatch("m_br_fla_pal", LeagueId.BRASILEIRAO, "Brasileirao, Round 35", "Today", "22:00", "Maracana",
            Team("fla", "Flamengo", "Flamengo", "FLA", Color(0xFFC52613), Color(0xFF111111), crestStyle = CrestStyle.STRIPES),
            Team("pal", "Palmeiras", "Palmeiras", "PAL", Color(0xFF006437), Color(0xFFFFFFFF), crestStyle = CrestStyle.CIRCLE), 45, 29, 26),
        previewMatch("m_ar_boc_riv", LeagueId.ARGENTINA_PRIMERA, "Liga Profesional, Round 25", "Today", "23:30", "La Bombonera",
            Team("boc", "Boca Juniors", "Boca", "BOC", Color(0xFF0038A8), Color(0xFFF3B229), crestStyle = CrestStyle.SHIELD),
            Team("riv", "River Plate", "River", "RIV", Color(0xFFE4002B), Color(0xFFFFFFFF), crestStyle = CrestStyle.SHIELD), 43, 30, 27),
        previewMatch("m_sc_cel_ran", LeagueId.SCOTTISH_PREM, "Premiership, Round 18", "Today", "15:00", "Celtic Park",
            Team("cel", "Celtic", "Celtic", "CEL", Color(0xFF018749), Color(0xFFFFFFFF), crestStyle = CrestStyle.CIRCLE),
            Team("ran", "Rangers", "Rangers", "RAN", Color(0xFF1B458F), Color(0xFFFFFFFF), crestStyle = CrestStyle.SHIELD), 53, 24, 23),
        previewMatch("m_tr_gal_fen", LeagueId.SUPER_LIG, "Super Lig, Round 16", "Today", "17:00", "RAMS Park",
            Team("gal", "Galatasaray", "Galatasaray", "GAL", Color(0xFFA90432), Color(0xFFFDB912), crestStyle = CrestStyle.SHIELD),
            Team("fen", "Fenerbahce", "Fenerbahce", "FEN", Color(0xFF002D72), Color(0xFFFFED00), crestStyle = CrestStyle.CIRCLE), 47, 26, 27),
        previewMatch("m_be_bru_and", LeagueId.BELGIAN_PRO, "Pro League, Round 18", "Today", "17:30", "Jan Breydel",
            Team("bru", "Club Brugge", "Brugge", "BRU", Color(0xFF005CA9), Color(0xFF111111), crestStyle = CrestStyle.STRIPES),
            Team("and", "Anderlecht", "Anderlecht", "AND", Color(0xFF4F2D7F), Color(0xFFFFFFFF), crestStyle = CrestStyle.SHIELD), 52, 25, 23),
        previewMatch("m_mx_ame_chv", LeagueId.LIGA_MX, "Liga MX, Apertura", "Today", "23:10", "Estadio Azteca",
            Team("ame", "Club America", "America", "AME", Color(0xFFFEE500), Color(0xFF002855), crestStyle = CrestStyle.CIRCLE),
            Team("chv", "Chivas", "Chivas", "CHV", Color(0xFFCD142B), Color(0xFF002855), crestStyle = CrestStyle.STRIPES), 51, 26, 23),
        previewMatch("m_sa_hil_nas", LeagueId.SAUDI_PRO, "Saudi Pro, Round 14", "Today", "18:00", "Kingdom Arena",
            Team("hil", "Al Hilal", "Al Hilal", "HIL", Color(0xFF0054A6), Color(0xFFFFFFFF), crestStyle = CrestStyle.SHIELD),
            Team("nas", "Al Nassr", "Al Nassr", "NAS", Color(0xFFFEE000), Color(0xFF0033A0), crestStyle = CrestStyle.CIRCLE), 55, 22, 23),
        previewMatch("m_j1_vis_mar", LeagueId.J_LEAGUE, "J1 League, Round 33", "Today", "11:00", "Noevir Stadium",
            Team("vis", "Vissel Kobe", "Vissel Kobe", "VIS", Color(0xFF9C001F), Color(0xFFFFFFFF), crestStyle = CrestStyle.SHIELD),
            Team("mar", "Yokohama FM", "Yokohama", "YFM", Color(0xFF003C82), Color(0xFFE30613), crestStyle = CrestStyle.SHIELD), 50, 26, 24),
        previewMatch("m_k1_uls_jnb", LeagueId.K_LEAGUE, "K League 1, Round 34", "Today", "10:30", "Munsu Stadium",
            Team("uls", "Ulsan HD", "Ulsan", "ULS", Color(0xFF004EA2), Color(0xFFFDB913), crestStyle = CrestStyle.SHIELD),
            Team("jnb", "Jeonbuk Motors", "Jeonbuk", "JNB", Color(0xFF00843D), Color(0xFFFFFFFF), crestStyle = CrestStyle.SHIELD), 48, 28, 24),
        previewMatch("m_sl_ybo_bas", LeagueId.SWISS_SUPER, "Swiss SL, Round 17", "Today", "16:30", "Wankdorf",
            Team("ybo", "Young Boys", "Young Boys", "YB", Color(0xFFFFE600), Color(0xFF111111), crestStyle = CrestStyle.CIRCLE),
            Team("bas", "FC Basel", "Basel", "FCB", Color(0xFFD21034), Color(0xFF003DA5), crestStyle = CrestStyle.STRIPES), 47, 25, 28),
        previewMatch("m_at_sal_stu", LeagueId.AUSTRIAN_BUNDES, "Austrian BL, Round 16", "Today", "16:00", "Red Bull Arena",
            Team("sal", "RB Salzburg", "Salzburg", "RBS", Color(0xFFE30613), Color(0xFFFFFFFF), crestStyle = CrestStyle.SHIELD),
            Team("stu", "Sturm Graz", "Sturm Graz", "STU", Color(0xFF111111), Color(0xFFFFFFFF), crestStyle = CrestStyle.CIRCLE), 51, 25, 24),
        previewMatch("m_fa_ars_liv", LeagueId.FA_CUP, "FA Cup, 3rd Round", "Today", "19:30", "Emirates Stadium",
            Teams.arsenal, Teams.liverpool, 39, 24, 37)
    )

    private fun previewMatch(
        id: String,
        league: LeagueId,
        tour: String,
        dateGroup: String,
        kickoff: String,
        stadium: String,
        home: Team,
        away: Team,
        hPct: Int,
        dPct: Int,
        aPct: Int
    ): Match = Match(
        id = id,
        leagueId = league,
        tourLabel = tour,
        dateGroupLabel = dateGroup,
        dateShort = dateGroup,
        kickoffTime = kickoff,
        stadium = stadium,
        homeTeam = home,
        awayTeam = away,
        status = MatchStatus.UPCOMING,
        predictions = PredictionVotes(hPct * 10, dPct * 10, aPct * 10, "Medium", "2 - 1", "${home.shortName} vs ${away.shortName} in ${league.displayName}."),
        squadRatings = listOf(SquadRating("Overall", 7.8f, 7.5f), SquadRating("Attack", 8.0f, 7.6f))
    )

    private val datedInitialMatches: List<Match> = run {
        val fmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        fun offsetDate(days: Int): String {
            val cal = java.util.Calendar.getInstance()
            cal.add(java.util.Calendar.DAY_OF_YEAR, days)
            return fmt.format(cal.time)
        }
        val todayIso = offsetDate(0)
        val tomorrowIso = offsetDate(1)
        val plus2Iso = offsetDate(2)
        val plus3Iso = offsetDate(3)
        initialMatches.map { m ->
            val iso = when {
                m.dateGroupLabel == "Today" -> todayIso
                m.dateGroupLabel.startsWith("5th") -> tomorrowIso
                m.dateGroupLabel.startsWith("6th") -> plus2Iso
                else -> plus3Iso
            }
            m.copy(matchDateIso = iso)
        }
    }

    private val todayDateIso: String = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())

    private val _matches = MutableStateFlow(datedInitialMatches)
    override val matches: Flow<List<Match>> = _matches.asStateFlow()

    private val _dayMatches = MutableStateFlow(datedInitialMatches.filter { it.matchDateIso == todayDateIso })
    override val dayMatches: Flow<List<Match>> = _dayMatches.asStateFlow()

    override val remoteLeagues: Flow<List<LeagueSummary>> = MutableStateFlow(
        LeagueId.entries.filter { it != LeagueId.OTHER }.map { LeagueSummary(leagueId = it) }
    )

    private val _userPredictions = MutableStateFlow(
        mapOf("m_liv_wat" to PredictionChoice.HOME)
    )
    override val userPredictions: Flow<Map<String, PredictionChoice>> = _userPredictions.asStateFlow()

    private val _favoriteMatchIds = MutableStateFlow(
        setOf("m_liv_wat", "m_liv_eve", "m_mci_mun")
    )
    override val favoriteMatchIds: Flow<Set<String>> = _favoriteMatchIds.asStateFlow()

    private val _favoriteTeamIds = MutableStateFlow(
        setOf("liv", "mun")
    )
    override val favoriteTeamIds: Flow<Set<String>> = _favoriteTeamIds.asStateFlow()

    // Exact BPL standings matching Screenshot 3
    private val bplStandings = listOf(
        StandingRow(1, RankTrend.FLAT, Teams.liverpool, 16, 15, 1, 0, 26, 46, "8/0/0", "7/1/0", 24, 22, listOf("W", "W", "W", "W", "W")),
        StandingRow(2, RankTrend.FLAT, Teams.leicester, 16, 12, 2, 2, 29, 38, "7/1/0", "5/1/2", 22, 16, listOf("W", "W", "W", "W", "W")),
        StandingRow(3, RankTrend.FLAT, Teams.manCity, 16, 10, 2, 4, 25, 32, "5/1/2", "5/1/2", 16, 16, listOf("L", "W", "D", "W", "L")),
        StandingRow(4, RankTrend.FLAT, Teams.chelsea, 16, 9, 2, 5, 7, 29, "4/1/3", "5/1/2", 13, 16, listOf("L", "W", "L", "L", "W")),
        StandingRow(5, RankTrend.UP, Teams.manUtd, 16, 6, 6, 4, 6, 24, "4/3/1", "2/3/3", 15, 9, listOf("W", "W", "D", "D", "W")),
        StandingRow(6, RankTrend.DOWN, Teams.wolves, 16, 5, 9, 2, 4, 24, "3/4/1", "2/5/1", 13, 11, listOf("D", "W", "D", "W", "W")),
        StandingRow(7, RankTrend.UP, Teams.tottenham, 16, 6, 5, 5, 7, 23, "5/2/1", "1/3/4", 17, 6, listOf("W", "L", "W", "W", "D")),
        StandingRow(8, RankTrend.UP, Teams.sheffield, 16, 5, 7, 4, 3, 22, "3/2/3", "2/5/1", 11, 11, listOf("W", "L", "D", "D", "W")),
        StandingRow(9, RankTrend.UP, Teams.arsenal, 16, 5, 7, 4, 0, 22, "3/4/1", "2/3/3", 13, 9, listOf("W", "L", "D", "D", "L")),
        StandingRow(10, RankTrend.DOWN, Teams.crystalPalace, 16, 6, 4, 6, -4, 22, "3/3/2", "3/1/4", 12, 10, listOf("D", "W", "W", "L", "L")),
        StandingRow(11, RankTrend.FLAT, Teams.newcastle, 16, 6, 4, 6, -6, 22, "4/3/1", "2/1/5", 15, 7, listOf("W", "W", "D", "L", "W")),
        StandingRow(12, RankTrend.UP, Teams.brighton, 16, 5, 4, 7, -4, 19, "3/3/2", "2/1/5", 12, 7, listOf("D", "W", "L", "L", "L")),
        StandingRow(13, RankTrend.DOWN, Teams.burnley, 16, 5, 3, 8, -8, 18, "4/0/4", "1/3/4", 12, 6, listOf("L", "L", "L", "W", "W")),
        StandingRow(14, RankTrend.FLAT, Teams.everton, 16, 5, 2, 9, -10, 17, "4/1/3", "1/1/6", 13, 4, listOf("W", "L", "L", "L", "W")),
        StandingRow(15, RankTrend.DOWN, Teams.westHam, 16, 4, 4, 8, -10, 16, "2/2/4", "2/2/4", 8, 8, listOf("L", "L", "W", "L", "L")),
        StandingRow(16, RankTrend.UP, Teams.southampton, 16, 4, 3, 9, -17, 15, "2/1/5", "2/2/4", 7, 8, listOf("L", "W", "W", "D", "L"))
    )

    private val serieAStandings = listOf(
        StandingRow(1, RankTrend.FLAT, Teams.inter, 15, 12, 2, 1, 18, 38, "6/2/0", "6/0/1", 20, 18, listOf("D", "W", "W", "W", "W")),
        StandingRow(2, RankTrend.FLAT, Teams.juventus, 15, 11, 3, 1, 11, 36, "6/1/0", "5/2/1", 19, 17, listOf("L", "D", "W", "W", "W")),
        StandingRow(3, RankTrend.UP, Teams.lazio, 15, 10, 3, 2, 21, 33, "6/2/0", "4/1/2", 20, 13, listOf("W", "W", "W", "W", "W")),
        StandingRow(4, RankTrend.FLAT, Teams.roma, 15, 8, 5, 2, 11, 29, "4/2/1", "4/3/1", 14, 15, listOf("D", "W", "W", "L", "W")),
        StandingRow(5, RankTrend.UP, Teams.napoli, 15, 5, 6, 4, 5, 21, "3/2/2", "2/4/2", 11, 10, listOf("D", "L", "D", "D", "L")),
        StandingRow(6, RankTrend.DOWN, Teams.milan, 15, 6, 2, 7, -3, 20, "2/2/3", "4/0/4", 8, 12, listOf("W", "W", "D", "L", "L"))
    )

    private val laLigaStandings = listOf(
        StandingRow(1, RankTrend.FLAT, Teams.barcelona, 16, 11, 1, 3, 23, 34, "7/0/0", "4/1/3", 21, 13, listOf("W", "W", "W", "W", "L")),
        StandingRow(2, RankTrend.FLAT, Teams.realMadrid, 16, 10, 4, 1, 21, 34, "6/2/0", "4/2/1", 20, 14, listOf("W", "W", "W", "D", "W")),
        StandingRow(3, RankTrend.UP, Teams.sevilla, 16, 9, 4, 3, 6, 31, "4/2/1", "5/2/2", 14, 17, listOf("D", "W", "W", "W", "D")),
        StandingRow(4, RankTrend.DOWN, Teams.atletico, 16, 6, 8, 2, 6, 26, "4/3/1", "2/5/1", 15, 11, listOf("D", "L", "D", "W", "D"))
    )

    override fun getStandings(leagueId: LeagueId): List<StandingRow> = when (leagueId) {
        LeagueId.PREMIER_LEAGUE -> bplStandings
        LeagueId.SERIE_A -> serieAStandings
        LeagueId.LA_LIGA -> laLigaStandings
        else -> bplStandings
    }

    override fun getTransfers(): List<TransferNews> = listOf(
        TransferNews("t1", "Jadon Sancho", "RW", 19, Teams.wolves, Teams.manUtd, "£95M", "Rumored", 72, "Today"),
        TransferNews("t2", "Takumi Minamino", "AM", 24, Teams.leicester, Teams.liverpool, "£7.2M", "Advanced", 94, "Yesterday"),
        TransferNews("t3", "Erling Haaland", "ST", 19, Teams.napoli, Teams.manCity, "£60M", "Linked", 61, "2d ago"),
        TransferNews("t4", "Christian Eriksen", "CM", 27, Teams.tottenham, Teams.inter, "£24M", "Talks", 83, "3d ago"),
        TransferNews("t5", "Bruno Fernandes", "AM", 25, Teams.sevilla, Teams.manUtd, "£55M", "Rumored", 78, "4d ago"),
        TransferNews("t6", "Ben Chilwell", "LB", 22, Teams.leicester, Teams.chelsea, "£50M", "Linked", 49, "5d ago")
    )

    override fun getPredictionHistory(): List<UserPredictionRecord> = listOf(
        UserPredictionRecord("m_mci_mun", "Man City", "Man Utd", PredictionChoice.AWAY, "Man Utd", true, 40),
        UserPredictionRecord("m_mun_tot", "Man Utd", "Tottenham", PredictionChoice.HOME, "Man Utd", true, 25),
        UserPredictionRecord("m_lei_wat", "Leicester", "Watford", PredictionChoice.HOME, "Leicester", true, 20),
        UserPredictionRecord("m_che_avl", "Chelsea", "Aston Villa", PredictionChoice.DRAW, "Draw", false, 0),
        UserPredictionRecord("m_sou_nor", "Southampton", "Norwich", PredictionChoice.HOME, "Southampton", true, 25),
        UserPredictionRecord("m_liv_wat", "Liverpool", "Watford", PredictionChoice.HOME, "Liverpool", null, 0)
    )

    override suspend fun submitPrediction(matchId: String, choice: PredictionChoice) {
        val previous = _userPredictions.value[matchId]
        if (previous == choice) return

        _userPredictions.update { it + (matchId to choice) }
        _matches.update { list ->
            list.map { match ->
                if (match.id != matchId) return@map match
                val p = match.predictions
                var h = p.homeVotes
                var d = p.drawVotes
                var a = p.awayVotes
                // Revert previous vote if user is switching
                when (previous) {
                    PredictionChoice.HOME -> h = (h - 15).coerceAtLeast(0)
                    PredictionChoice.DRAW -> d = (d - 15).coerceAtLeast(0)
                    PredictionChoice.AWAY -> a = (a - 15).coerceAtLeast(0)
                    null -> {}
                }
                // Amplify slightly so single tap visibly updates mock community distribution
                when (choice) {
                    PredictionChoice.HOME -> h += 15
                    PredictionChoice.DRAW -> d += 15
                    PredictionChoice.AWAY -> a += 15
                }
                match.copy(predictions = p.copy(homeVotes = h, drawVotes = d, awayVotes = a))
            }
        }
    }

    override suspend fun toggleFavoriteMatch(matchId: String) {
        _favoriteMatchIds.update { set ->
            if (matchId in set) set - matchId else set + matchId
        }
    }

    override suspend fun toggleFavoriteTeam(teamId: String) {
        _favoriteTeamIds.update { set ->
            if (teamId in set) set - teamId else set + teamId
        }
    }

    override suspend fun loadMatchesForDate(dateStr: String, forceRefresh: Boolean) {
        _dayMatches.value = _matches.value.filter { it.matchDateIso == dateStr }
    }
}
