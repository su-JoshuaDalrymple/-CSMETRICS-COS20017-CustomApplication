package com.example.csmetrics.data.remote

import android.util.Log
import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import kotlin.coroutines.cancellation.CancellationException

data class LeetifyProfileRootResponse(
    @SerializedName("privacy_mode")
    val fPrivacyMode: String,
    @SerializedName("winrate")
    val fWinrate: Double,
    @SerializedName("total_matches")
    val fTotalMatches: Int,
    @SerializedName("first_match_date")
    val fFirstMatchData: String,
    @SerializedName("bans")
    val fBans: List<PlayerBanModel>,
    @SerializedName("steam64_id")
    val fSteamID: String,
    @SerializedName("id")
    val fLeetifyID: String,
    @SerializedName("ranks")
    val fRanks: PlayerRanksModel,
    @SerializedName("rating")
    val fRating: PlayerRatingModel,
    @SerializedName("stats")
    val fStats: PlayerStatsModel,
    @SerializedName("recent_matches")
    val fRecentMatches: List<RecentMatchModel>,
    @SerializedName("recent_teammates")
    val fRecentTeammates: List<RecentTeammateModel>
)

data class PlayerBanModel(
    @SerializedName("platform")
    val fPlatform: String,
    @SerializedName("platform_nickname")
    val fPlatformName: String,
    @SerializedName("banned_since")
    val fBannedSince: String,
)

data class PlayerRanksModel(
    @SerializedName("leetify")
    val fLeetifyRating: Double,
    @SerializedName("premier")
    val fPremierRating: Int,
    @SerializedName("faceit")
    val fFaceitRank: Int,
    @SerializedName("faceit_elo")
    val ffFaceitElo: Int,
    @SerializedName("wingman")
    val fWingmanRank: Int,
    @SerializedName("renown")
    val fRenown: Int,
    @SerializedName("competitive")
    val fCompetitiveRanks: List<CompetitiveRanksModel>,
)

data class CompetitiveRanksModel(
    @SerializedName("map_name")
    val fMapName: String,
    @SerializedName("rank")
    val fRank: Int,
)

data class PlayerRatingModel(
    @SerializedName("aim")
    val fAimStat: Double,
    @SerializedName("positioning")
    val fPositioningStat: Double,
    @SerializedName("utility")
    val fUtilityStat: Double,
    @SerializedName("clutch")
    val fClutchStat: Double,
    @SerializedName("opening")
    val fOpeningStat: Double,
    @SerializedName("ct_leetify")
    val fctRating: Double,
    @SerializedName("t_leetify")
    val ftRating: Double,
)

data class PlayerStatsModel(
    @SerializedName("accuracy_enemy_spotted")
    val fAccuracyEnemySpotted: Double,
    @SerializedName("accuracy_head")
    val fHeadshotAccuracy: Double,
    @SerializedName("counter_strafing_good_shots_ratio")
    val fCounterStrafe: Double,
    @SerializedName("ct_opening_aggression_success_rate")
    val fctOpenAggressionSuccess: Double,
    @SerializedName("ct_opening_duel_success_percentage")
    val fctOpenDuelSuccess: Double,
    @SerializedName("flashbang_hit_foe_avg_duration")
    val fFlashHitFoeDuration: Double,
    @SerializedName("flashbang_hit_foe_per_flashbang")
    val fFlashHitFoePerFlashbang: Double,
    @SerializedName("flashbang_hit_friend_per_flashbang")
    val fFlashHitFriendPerFlashbang: Double,
    @SerializedName("flashbang_leading_to_kill")
    val fFlashLeadingToKill: Double,
    @SerializedName("flashbang_thrown")
    val fFlashbangThrown: Double,
    @SerializedName("he_foes_damage_avg")
    val fheFoeDamage: Double,
    @SerializedName("he_friends_damage_avg")
    val fheFriendDamage: Double,
    @SerializedName("preaim")
    val fPreAim: Double,
    @SerializedName("reaction_time_ms")
    val fReactionTime: Double,
    @SerializedName("spray_accuracy")
    val fSprayAccuracy: Double,
    @SerializedName("t_opening_aggression_success_rate")
    val ftOpenAggressionSuccess: Double,
    @SerializedName("t_opening_duel_success_percentage")
    val ftOpenDuelSuccess: Double,
    @SerializedName("traded_deaths_success_percentage")
    val fTradedDeathsSuccess: Double,
    @SerializedName("trade_kill_opportunities_per_round")
    val fTradedKillOpportunities: Double,
    @SerializedName("trade_kills_success_percentage")
    val fTradeKillSuccess: Double,
    @SerializedName("utility_on_death_avg")
    val fUtilityOnDeath: Double,
)

data class RecentTeammateModel(
    @SerializedName("steam64_id")
    val fTeammateSteamID: String,
    @SerializedName("recent_matches_count")
    val fRecentMatchesTogether: Int,
)

data class RecentMatchModel(
    @SerializedName("id")
    val fMatchID: String,
    @SerializedName("finished_at")
    val fMatchDateTime: String,
    @SerializedName("data_source")
    val fMatchSource: String,
    @SerializedName("outcome")
    val fMatchOutcome: String,
    @SerializedName("rank")
    val fMatchRank: Int,
    @SerializedName("rank_type")
    val fRankType: Int,
    @SerializedName("map_name")
    val fMapName: String,
    @SerializedName("leetify_rating")
    val fLeetifyRating: Double,
    @SerializedName("score")
    val fMatchScore: List<Int>,
    @SerializedName("preaim")
    val fPreAim: Double,
    @SerializedName("reaction_time_ms")
    val fReactionTime: Int,
    @SerializedName("accuracy_enemy_spotted")
    val fAccuracyEnemySpotted: Double,
    @SerializedName("accuracy_head")
    val fHeadshotAccuracy: Double,
    @SerializedName("spray_accuracy")
    val fSprayAccuracy: Double,
)

data class LeetifyMatchDetailsRootResponse(
    @SerializedName("id")
    val fMatchId: String,

    @SerializedName("finished_at")
    val fFinishedAt: String,

    @SerializedName("data_source")
    val fDataSource: String,

    @SerializedName("data_source_match_id")
    val fDataSourceMatchId: String,

    @SerializedName("map_name")
    val fMapName: String,

    @SerializedName("has_banned_player")
    val fHasBannedPlayer: Boolean,

    @SerializedName("team_scores")
    val fTeamScores: List<MatchTeamScoreModel>,

    @SerializedName("stats")
    val fPlayerStats: List<MatchPlayerStatsModel>
)

data class MatchTeamScoreModel(
    @SerializedName("team_number")
    val fTeamNumber: Int,

    @SerializedName("score")
    val fScore: Int
)

data class MatchPlayerStatsModel(
    @SerializedName("steam64_id")
    val fSteam64Id: String,

    @SerializedName("name")
    val fPlayerName: String,

    @SerializedName("mvps")
    val fMvps: Int,

    @SerializedName("preaim")
    val fPreaim: Double,

    @SerializedName("reaction_time")
    val fReactionTime: Double,

    @SerializedName("accuracy")
    val fAccuracy: Double,

    @SerializedName("accuracy_enemy_spotted")
    val fAccuracyEnemySpotted: Double,

    @SerializedName("accuracy_head")
    val fAccuracyHead: Double,

    @SerializedName("shots_fired_enemy_spotted")
    val fShotsFiredEnemySpotted: Int,

    @SerializedName("shots_fired")
    val fShotsFired: Int,

    @SerializedName("shots_hit_enemy_spotted")
    val fShotsHitEnemySpotted: Int,

    @SerializedName("shots_hit_friend")
    val fShotsHitFriend: Int,

    @SerializedName("shots_hit_friend_head")
    val fShotsHitFriendHead: Int,

    @SerializedName("shots_hit_foe")
    val fShotsHitFoe: Int,

    @SerializedName("shots_hit_foe_head")
    val fShotsHitFoeHead: Int,

    @SerializedName("utility_on_death_avg")
    val fUtilityOnDeathAvg: Double,

    @SerializedName("he_foes_damage_avg")
    val fHeFoesDamageAvg: Double,

    @SerializedName("he_friends_damage_avg")
    val fHeFriendsDamageAvg: Double,

    @SerializedName("he_thrown")
    val fHeThrown: Int,

    @SerializedName("molotov_thrown")
    val fMolotovThrown: Int,

    @SerializedName("smoke_thrown")
    val fSmokeThrown: Int,

    @SerializedName("counter_strafing_shots_all")
    val fCounterStrafingShotsAll: Int,

    @SerializedName("counter_strafing_shots_bad")
    val fCounterStrafingShotsBad: Int,

    @SerializedName("counter_strafing_shots_good")
    val fCounterStrafingShotsGood: Int,

    @SerializedName("counter_strafing_shots_good_ratio")
    val fCounterStrafingShotsGoodRatio: Double,

    @SerializedName("flashbang_hit_foe")
    val fFlashbangHitFoe: Int,

    @SerializedName("flashbang_leading_to_kill")
    val fFlashbangLeadingToKill: Int,

    @SerializedName("flashbang_hit_foe_avg_duration")
    val fFlashbangHitFoeAvgDuration: Double,

    @SerializedName("flashbang_hit_friend")
    val fFlashbangHitFriend: Int,

    @SerializedName("flashbang_thrown")
    val fFlashbangThrown: Int,

    @SerializedName("flash_assist")
    val fFlashAssist: Int,

    @SerializedName("score")
    val fPersonalScore: Int,

    @SerializedName("initial_team_number")
    val fInitialTeamNumber: Int,

    @SerializedName("spray_accuracy")
    val fSprayAccuracy: Double,

    @SerializedName("total_kills")
    val fTotalKills: Int,

    @SerializedName("total_deaths")
    val fTotalDeaths: Int,

    @SerializedName("kd_ratio")
    val fKdRatio: Double,

    @SerializedName("rounds_survived")
    val fRoundsSurvived: Int,

    @SerializedName("rounds_survived_percentage")
    val fRoundsSurvivedPercentage: Double,

    @SerializedName("dpr")
    val fDpr: Double,

    @SerializedName("total_assists")
    val fTotalAssists: Int,

    @SerializedName("total_damage")
    val fTotalDamage: Int,

    @SerializedName("leetify_rating")
    val fLeetifyRating: Double,

    @SerializedName("ct_leetify_rating")
    val fCtLeetifyRating: Double,

    @SerializedName("t_leetify_rating")
    val fTLeetifyRating: Double,

    @SerializedName("multi1k")
    val fMulti1k: Int,

    @SerializedName("multi2k")
    val fMulti2k: Int,

    @SerializedName("multi3k")
    val fMulti3k: Int,

    @SerializedName("multi4k")
    val fMulti4k: Int,

    @SerializedName("multi5k")
    val fMulti5k: Int,

    @SerializedName("rounds_count")
    val fRoundsCount: Int,

    @SerializedName("rounds_won")
    val fRoundsWon: Int,

    @SerializedName("rounds_lost")
    val fRoundsLost: Int,

    @SerializedName("total_hs_kills")
    val fTotalHsKills: Int,

    @SerializedName("trade_kill_opportunities")
    val fTradeKillOpportunities: Int,

    @SerializedName("trade_kill_attempts")
    val fTradeKillAttempts: Int,

    @SerializedName("trade_kills_succeed")
    val fTradeKillsSucceed: Int,

    @SerializedName("trade_kill_attempts_percentage")
    val fTradeKillAttemptsPercentage: Double,

    @SerializedName("trade_kills_success_percentage")
    val fTradeKillsSuccessPercentage: Double,

    @SerializedName("trade_kill_opportunities_per_round")
    val fTradeKillOpportunitiesPerRound: Double,

    @SerializedName("traded_death_opportunities")
    val fTradedDeathOpportunities: Int,

    @SerializedName("traded_death_attempts")
    val fTradedDeathAttempts: Int,

    @SerializedName("traded_deaths_succeed")
    val fTradedDeathsSucceed: Int,

    @SerializedName("traded_death_attempts_percentage")
    val fTradedDeathAttemptsPercentage: Double,

    @SerializedName("traded_deaths_success_percentage")
    val fTradedDeathsSuccessPercentage: Double,

    @SerializedName("traded_deaths_opportunities_per_round")
    val fTradedDeathsOpportunitiesPerRound: Double
)

interface LeetifyApiService {
    @GET("v3/profile")
    suspend fun getPlayerData( @Query("steam64_id") aSteamId: String ): Response<LeetifyProfileRootResponse>

    @GET("v2/matches/{matchId}")
    suspend fun getMatchData( @Path("matchId") aMatchId: String ): Response<LeetifyMatchDetailsRootResponse>
}

object LeetifyRetroClient {
    private const val BASE_URL = "https://api-public.cs-prod.leetify.com/"

    val instance: LeetifyApiService by lazy {
        val lRetrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        lRetrofit.create(LeetifyApiService::class.java)
    }
}

object LeetifyUserRepository {
    suspend fun fetchLeetifyProfile( aSteamID: String ): LeetifyProfileRootResponse?
    {
        return try
        {
            val lResponse = LeetifyRetroClient.instance.getPlayerData( aSteamID)

            if ( lResponse.isSuccessful && lResponse.body() != null ) {
                val lLeetifyData = lResponse.body()
                return lLeetifyData
            }
            null
        }
        catch (e: Exception)
        {
            if (e is CancellationException) throw e
            throw e
        }
    }
    suspend fun fetchLeetifyMatch( aMatchID: String ): LeetifyMatchDetailsRootResponse?
    {
        return try
        {
            val aResponse = LeetifyRetroClient.instance.getMatchData( aMatchID )
            if ( aResponse.isSuccessful && aResponse.body() != null ) {
                val lLeetifyMatchData = aResponse.body()
                return lLeetifyMatchData
            }
            null
        }
        catch (e: Exception)
        {
            if (e is CancellationException) throw e
            throw e
        }
    }
}