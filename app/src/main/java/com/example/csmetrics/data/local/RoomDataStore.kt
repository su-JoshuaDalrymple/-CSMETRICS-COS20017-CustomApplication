package com.example.csmetrics.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.csmetrics.data.remote.MatchPlayerStatsModel
import com.example.csmetrics.data.remote.MatchTeamScoreModel
import com.example.csmetrics.data.remote.PlayerBanModel
import com.example.csmetrics.data.remote.PlayerRanksModel
import com.example.csmetrics.data.remote.PlayerRatingModel
import com.example.csmetrics.data.remote.PlayerStatsModel
import com.example.csmetrics.data.remote.RecentMatchModel
import com.example.csmetrics.data.remote.RecentTeammateModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken


fun RecentMatchModel.toLocalEntity(steamId: String): LeetifyOverviewMatch {
    return LeetifyOverviewMatch(
        fMatchID = this.fMatchID,
        fSteamID = steamId,
        fMatchDateTime = this.fMatchDateTime,
        fMatchSource = this.fMatchSource,
        fMatchOutcome = this.fMatchOutcome,
        fMatchRank = this.fMatchRank,
        fRankType = this.fRankType,
        fMapName = this.fMapName,
        fLeetifyRating = this.fLeetifyRating,
        fMatchScore = this.fMatchScore,
        fPreAim = this.fPreAim,
        fReactionTime = this.fReactionTime,
        fAccuracyEnemySpotted = this.fAccuracyEnemySpotted,
        fHeadshotAccuracy = this.fHeadshotAccuracy,
        fSprayAccuracy = this.fSprayAccuracy,
        fOverviewSaved = false
    )
}

fun LeetifyOverviewMatch.toNetworkModel(): RecentMatchModel {
    return RecentMatchModel(
        fMatchID = this.fMatchID,
        fMatchDateTime = this.fMatchDateTime,
        fMatchSource = this.fMatchSource,
        fMatchOutcome = this.fMatchOutcome,
        fMatchRank = this.fMatchRank,
        fRankType = this.fRankType,
        fMapName = this.fMapName,
        fLeetifyRating = this.fLeetifyRating,
        fMatchScore = this.fMatchScore,
        fPreAim = this.fPreAim,
        fReactionTime = this.fReactionTime,
        fAccuracyEnemySpotted = this.fAccuracyEnemySpotted,
        fHeadshotAccuracy = this.fHeadshotAccuracy,
        fSprayAccuracy = this.fSprayAccuracy
    )
}

@Entity(tableName = "steam_players")
data class SteamPlayer(
    @PrimaryKey
    val fSteamId: String,
    val fPersonaName: String,
    val fAvatarFull: String,
    var localAvatarPath: String
)

@Entity(
    tableName = "leetify_profiles",
    foreignKeys = [
        ForeignKey(
            entity = SteamPlayer::class,
            parentColumns = ["fSteamId"],
            childColumns = ["fSteamID"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["fSteamID"])]
)
data class LeetifyProfileRootResponse(
    @PrimaryKey val fSteamID: String,
    val fPrivacyMode: String,
    val fWinrate: Double,
    val fTotalMatches: Int,
    val fFirstMatchData: String,
    val fBans: List<PlayerBanModel>,
    val fLeetifyID: String,
    val fRanks: PlayerRanksModel,
    val fRating: PlayerRatingModel,
    val fStats: PlayerStatsModel,
    val fRecentTeammates: List<RecentTeammateModel>
)

@Entity(
    tableName = "leetify_match_history",
    foreignKeys = [
        ForeignKey(
            entity = SteamPlayer::class,
            parentColumns = ["fSteamId"],
            childColumns = ["fSteamID"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["fSteamID"])]
)
data class LeetifyOverviewMatch(
    @PrimaryKey val fMatchID: String,
    val fSteamID: String,
    val fMatchDateTime: String,
    val fMatchSource: String,
    val fMatchOutcome: String,
    val fMatchRank: Int,
    val fRankType: Int,
    val fMapName: String,
    val fLeetifyRating: Double,
    val fMatchScore: List<Int>,
    val fPreAim: Double,
    val fReactionTime: Int,
    val fAccuracyEnemySpotted: Double,
    val fHeadshotAccuracy: Double,
    val fSprayAccuracy: Double,
    val fOverviewSaved: Boolean = false
)

@Entity(
    tableName = "leetify_detailed_match",
    foreignKeys = [
        ForeignKey(
            entity = LeetifyOverviewMatch::class,
            parentColumns = ["fMatchID"],
            childColumns = ["fMatchID"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["fMatchID"])]
)
data class LeetifyDetailedMatch(
    @PrimaryKey val fMatchID: String,
    val fFinishedAt: String,
    val fDataSource: String,
    val fDataSourceMatchId: String,
    val fMapName: String,
    val fHasBannedPlayer: Boolean,
    val fTeamScores: List<MatchTeamScoreModel>,
    val fPlayerStats: List<MatchPlayerStatsModel>,
    val fSaved : Boolean
)

class LeetifyConverters {
    private val gson = Gson()

    @TypeConverter
    fun fromIntList(value: List<Int>?): String? = gson.toJson(value)

    @TypeConverter
    fun toIntList(value: String?): List<Int>? {
        val type = object : TypeToken<List<Int>>() {}.type
        return gson.fromJson(value, type)
    }

    @TypeConverter
    fun fromPlayerBanList(value: List<PlayerBanModel>?): String? = gson.toJson(value)

    @TypeConverter
    fun toPlayerBanList(value: String?): List<PlayerBanModel>? {
        val type = object : TypeToken<List<PlayerBanModel>>() {}.type
        return gson.fromJson(value, type)
    }

    @TypeConverter
    fun fromPlayerRanks(value: PlayerRanksModel?): String? = gson.toJson(value)

    @TypeConverter
    fun toPlayerRanks(value: String?): PlayerRanksModel? = gson.fromJson(value, PlayerRanksModel::class.java)

    @TypeConverter
    fun fromPlayerRating(value: PlayerRatingModel?): String? = gson.toJson(value)

    @TypeConverter
    fun toPlayerRating(value: String?): PlayerRatingModel? = gson.fromJson(value, PlayerRatingModel::class.java)

    @TypeConverter
    fun fromPlayerStats(value: PlayerStatsModel?): String? = gson.toJson(value)

    @TypeConverter
    fun toPlayerStats(value: String?): PlayerStatsModel? = gson.fromJson(value, PlayerStatsModel::class.java)

    @TypeConverter
    fun fromRecentTeammateList(value: List<RecentTeammateModel>?): String? = gson.toJson(value)

    @TypeConverter
    fun toRecentTeammateList(value: String?): List<RecentTeammateModel>? {
        val type = object : TypeToken<List<RecentTeammateModel>>() {}.type
        return gson.fromJson(value, type)
    }

    @TypeConverter
    fun fromMatchTeamScoreList(value: List<MatchTeamScoreModel>?): String? = gson.toJson(value)

    @TypeConverter
    fun toMatchTeamScoreList(value: String?): List<MatchTeamScoreModel>? {
        val type = object : TypeToken<List<MatchTeamScoreModel>>() {}.type
        return gson.fromJson(value, type)
    }

    @TypeConverter
    fun fromMatchPlayerStatsList(value: List<MatchPlayerStatsModel>?): String? = gson.toJson(value)

    @TypeConverter
    fun toMatchPlayerStatsList(value: String?): List<MatchPlayerStatsModel>? {
        val type = object : TypeToken<List<MatchPlayerStatsModel>>() {}.type
        return gson.fromJson(value, type)
    }
}

@Dao
interface LeetifyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDetailedMatch(detailedMatch: LeetifyDetailedMatch)

    @Query("UPDATE leetify_match_history SET fOverviewSaved = 1 WHERE fMatchID = :matchId")
    suspend fun markMatchAsSaved(matchId: String): Int

    @Query("DELETE FROM leetify_detailed_match WHERE fMatchID = :matchId")
    suspend fun deleteDetailedMatch(matchId: String): Int

    @Query("UPDATE leetify_match_history SET fOverviewSaved = 0 WHERE fMatchID = :matchId")
    suspend fun markMatchAsUnsaved(matchId: String): Int

    @Transaction
    open suspend fun insertMatch(matchId: String, detailedMatch: LeetifyDetailedMatch) {
        markMatchAsSaved(matchId)
        insertDetailedMatch(detailedMatch)
    }

    @Transaction
    open suspend fun deleteMatch(matchId: String) {
        markMatchAsUnsaved(matchId)
        deleteDetailedMatch(matchId)
    }

    @Query("DELETE FROM steam_players WHERE fSteamId = :steamId")
    suspend fun deletePlayer(steamId: String): Int

    @Query("SELECT * FROM steam_players WHERE fSteamId = :steamId")
    suspend fun getSteamPlayer(steamId: String): SteamPlayer?

    @Query("SELECT * FROM leetify_profiles WHERE fSteamID = :steamId")
    suspend fun getLeetifyProfile(steamId: String): LeetifyProfileRootResponse?

    @Query("DELETE FROM leetify_match_history")
    suspend fun nukeAllMatchHistory()

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSteamPlayer(player: SteamPlayer)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLeetifyProfile(profile: LeetifyProfileRootResponse)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMatchesIgnoreConflict(matches: List<LeetifyOverviewMatch>)

    @Query("SELECT * FROM leetify_match_history WHERE fSteamID = :steamId ORDER BY fMatchDateTime DESC")
    suspend fun getAllCachedMatchesForPlayer(steamId: String): List<LeetifyOverviewMatch>

    @Query("SELECT * FROM leetify_match_history WHERE fSteamID = :steamId AND fOverviewSaved = 1 ORDER BY fMatchDateTime DESC")
    suspend fun getSavedMatchHistoryOffline(steamId: String): List<LeetifyOverviewMatch>

    @Query("SELECT * FROM leetify_detailed_match WHERE fMatchID = :matchId")
    suspend fun getDetailedMatch(matchId: String): LeetifyDetailedMatch?

    @Query("SELECT fMatchID FROM leetify_match_history WHERE fSteamID = :steamId ORDER BY strftime('%s', fMatchDateTime) DESC LIMIT 100")
    abstract suspend fun getTop100MatchIds(steamId: String): List<String>

    @Query("DELETE FROM leetify_match_history WHERE fSteamID = :steamId AND fOverviewSaved = 0 AND fMatchID NOT IN (:keepIds)")
    abstract suspend fun deleteUnsavedMatchesExcept(steamId: String, keepIds: List<String>): Int

    @Query("DELETE FROM leetify_match_history WHERE fOverviewSaved = 0")
    suspend fun deleteAllUnsavedMatches(): Int

    @Query("SELECT * FROM steam_players")
    suspend fun getAllSavedPlayers(): List<SteamPlayer>

    @Transaction
    open suspend fun trimUnsavedMatchesCacheSafely(steamId: String) {
        val idsToKeep = getTop100MatchIds(steamId)
        if (idsToKeep.isNotEmpty()) {
            deleteUnsavedMatchesExcept(steamId, idsToKeep)
        }
    }
}

@Database(
    entities = [
        SteamPlayer::class,
        LeetifyProfileRootResponse::class,
        LeetifyOverviewMatch::class,
        LeetifyDetailedMatch::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(LeetifyConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun leetifyDao(): LeetifyDao
}

