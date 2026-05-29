package com.example.csmetrics.data

import android.content.Context
import android.util.Log
import androidx.room.Room
import com.example.csmetrics.data.local.AppDatabase
import com.example.csmetrics.data.local.LeetifyDao
import com.example.csmetrics.data.local.LeetifyDetailedMatch
import com.example.csmetrics.data.local.LeetifyOverviewMatch
import com.example.csmetrics.data.local.LocalDataStore
import com.example.csmetrics.data.local.toNetworkModel
import com.example.csmetrics.data.remote.LeetifyUserRepository.fetchLeetifyMatch
import com.example.csmetrics.data.remote.LeetifyUserRepository.fetchLeetifyProfile
import com.example.csmetrics.data.remote.RecentMatchModel
import com.example.csmetrics.data.remote.SteamUserRepository.fetchSteamProfile
import kotlin.coroutines.cancellation.CancellationException
import com.example.csmetrics.data.local.LeetifyProfileRootResponse as LocalLeetifyProfile
import com.example.csmetrics.data.local.SteamPlayer as LocalSteamPlayer

data class UserData(
    val fSteamData: LocalSteamPlayer,
    val fLeetifyData: LocalLeetifyProfile,
    var fMatchHistory: List<RecentMatchModel>
)

sealed interface UserFetchResponse
{
    data class Success(
        val fUserData: UserData,
        val fBackUp: Boolean,
    ) : UserFetchResponse
    data class Failure( val aFailure: FailureType ) : UserFetchResponse
    object Error : UserFetchResponse
}

sealed interface MatchHistoryResponse
{
    data class Success( val fMatchHistory: List<LeetifyOverviewMatch> ) : MatchHistoryResponse
    data class Failure( val aFailure: FailureType ) : MatchHistoryResponse
}

sealed interface MatchFetchResponse
{
    data class Success(
        val fMatchData: LeetifyDetailedMatch,
        val fBackUp: Boolean,
    ) : MatchFetchResponse
    data class Failure( val aFailure: FailureType ) : MatchFetchResponse
    object Error : MatchFetchResponse
}


enum class FailureType {
    USER_NOT_FOUND,
    NO_LEETIFY_RECORD,
    MATCH_NOT_FOUND,
    NO_CACHED_BACKUP,
}

class DataManager( private val aContext: Context )
{
    private val fDatabase = Room.databaseBuilder(
        aContext.applicationContext,
        AppDatabase::class.java,
        "cs_metrics_database"
    )
    .fallbackToDestructiveMigration(dropAllTables = true)
    .build()

    val fDataStoreManager = LocalDataStore( aContext )
    val fDatabaseManager: LeetifyDao = fDatabase.leetifyDao()

    suspend fun fetchUserData( aSteamID: String ) : UserFetchResponse
    {
        var lUserResponse = fetchUserDataFromNetwork( aSteamID )
        if(lUserResponse is UserFetchResponse.Error)
        {
            lUserResponse = fetchUserDataFromDatabase( aSteamID )
        }
        return lUserResponse
    }

    suspend fun fetchUserDataFromNetwork( aSteamID: String ) : UserFetchResponse
    {
        try {
            val lSteamData = fetchSteamProfile( aContext, aSteamID )
            val lLeetifyData = fetchLeetifyProfile( aSteamID )

            if( lSteamData != null && lLeetifyData != null ){
                return UserFetchResponse.Success(
                    fUserData = UserData(
                        LocalSteamPlayer(
                            fSteamId = lSteamData.fSteamId,
                            fPersonaName = lSteamData.fPersonaName,
                            fAvatarFull = lSteamData.fAvatarFull,
                            localAvatarPath = lSteamData.localAvatarPath
                        ),
                        LocalLeetifyProfile(
                          fSteamID = lLeetifyData.fSteamID,
                            fPrivacyMode = lLeetifyData.fPrivacyMode,
                            fWinrate = lLeetifyData.fWinrate,
                            fTotalMatches = lLeetifyData.fTotalMatches,
                            fFirstMatchData = lLeetifyData.fFirstMatchData,
                            fBans = lLeetifyData.fBans,
                            fLeetifyID = lLeetifyData.fLeetifyID,
                            fRanks = lLeetifyData.fRanks,
                            fRating = lLeetifyData.fRating,
                            fStats = lLeetifyData.fStats,
                            fRecentTeammates = lLeetifyData.fRecentTeammates
                        ),
                        fMatchHistory = lLeetifyData.fRecentMatches,
                    ),
                    fBackUp = false,
                )
            }

            else if( lSteamData != null ) return UserFetchResponse.Failure(FailureType.NO_LEETIFY_RECORD)
            return UserFetchResponse.Failure(FailureType.USER_NOT_FOUND)
        }
        catch (e: CancellationException) {
            throw e
        }
        catch (t: Throwable) {
            return UserFetchResponse.Error
        }
    }

    suspend fun fetchMatchHistoryFromDatabase(aSteamID: String): MatchHistoryResponse {
        return try {
            val lCachedMatches  = fDatabaseManager.getAllCachedMatchesForPlayer(aSteamID)
            MatchHistoryResponse.Success( lCachedMatches )
        }
        catch (e: CancellationException) {
            throw e
        }
        catch (t: Throwable) {
            MatchHistoryResponse.Failure(FailureType.MATCH_NOT_FOUND)
        }
    }

    suspend fun fetchUserDataFromDatabase( aSteamID: String ) : UserFetchResponse
    {
        try {
            val lSteamData = fDatabaseManager.getSteamPlayer(aSteamID)
            val lLeetifyData= fDatabaseManager.getLeetifyProfile(aSteamID)
            val lLeetifyMatchHistory= fDatabaseManager.getAllCachedMatchesForPlayer(aSteamID)

            if (lSteamData != null && lLeetifyData != null) {
                val mappedHistory =
                try
                {
                    lLeetifyMatchHistory.map { it.toNetworkModel() }
                }
                catch (t: Throwable) {
                    emptyList()
                }
                return UserFetchResponse.Success(
                    fUserData = UserData(
                        lSteamData,
                        lLeetifyData,
                        fMatchHistory = mappedHistory,
                    ),
                    fBackUp = true,
                )
            }
            return UserFetchResponse.Failure(FailureType.NO_CACHED_BACKUP)
        }
        catch (e: CancellationException) {
            throw e
        }
        catch (t: Throwable) {
            return UserFetchResponse.Error
        }
    }

    suspend fun fetchMatchData( aMatchID : String ) : MatchFetchResponse
    {
        var lMatchResponse = fetchMatchDataFromDatabase( aMatchID )
        if (lMatchResponse is MatchFetchResponse.Failure && lMatchResponse.aFailure == FailureType.NO_CACHED_BACKUP) {
            lMatchResponse = fetchMatchDataFromNetwork(aMatchID)

            if (lMatchResponse is MatchFetchResponse.Error || lMatchResponse is MatchFetchResponse.Failure) {
                return MatchFetchResponse.Failure(FailureType.NO_CACHED_BACKUP)
            }
            return lMatchResponse
        }
        return lMatchResponse
    }

    suspend fun fetchMatchDataFromNetwork( aMatchID : String ) : MatchFetchResponse
    {
        try {
            val lLeetifyMatchData = fetchLeetifyMatch(aMatchID)
            return if( lLeetifyMatchData != null ) {
                MatchFetchResponse.Success(
                    fMatchData = LeetifyDetailedMatch(
                        fMatchID = lLeetifyMatchData.fMatchId,
                        fFinishedAt = lLeetifyMatchData.fFinishedAt,
                        fDataSource = lLeetifyMatchData.fDataSource,
                        fDataSourceMatchId = lLeetifyMatchData.fDataSourceMatchId,
                        fMapName = lLeetifyMatchData.fMapName,
                        fHasBannedPlayer = lLeetifyMatchData.fHasBannedPlayer,
                        fTeamScores = lLeetifyMatchData.fTeamScores,
                        fPlayerStats = lLeetifyMatchData.fPlayerStats,
                        fSaved = false
                    ),
                    fBackUp = false
                )
            }
            else MatchFetchResponse.Failure(FailureType.MATCH_NOT_FOUND)
        }
        catch (e: CancellationException) {
            throw e
        }
        catch (t: Throwable) {
            return MatchFetchResponse.Error
        }
    }

    suspend fun fetchMatchDataFromDatabase( aMatchID : String ) : MatchFetchResponse
    {
        try {
            val lLeetifyMatchData = fDatabaseManager.getDetailedMatch(aMatchID)
            return if( lLeetifyMatchData != null )
            {
                MatchFetchResponse.Success(
                    fMatchData = lLeetifyMatchData,
                    fBackUp = true
                )
            }
            else MatchFetchResponse.Failure( FailureType.NO_CACHED_BACKUP )
        }
        catch (e: CancellationException) {
            throw e
        }
        catch (t: Throwable) {
            return MatchFetchResponse.Error
        }
    }

}

