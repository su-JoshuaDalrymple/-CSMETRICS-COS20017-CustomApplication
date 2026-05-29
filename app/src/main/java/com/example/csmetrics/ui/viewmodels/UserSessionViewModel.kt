package com.example.csmetrics.ui.viewmodels

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.csmetrics.R
import com.example.csmetrics.data.DataManager
import com.example.csmetrics.data.FailureType
import com.example.csmetrics.data.MatchFetchResponse
import com.example.csmetrics.data.MatchHistoryResponse
import com.example.csmetrics.data.UserData
import com.example.csmetrics.data.UserFetchResponse
import com.example.csmetrics.data.local.LeetifyDetailedMatch
import com.example.csmetrics.data.local.LeetifyOverviewMatch
import com.example.csmetrics.data.local.toLocalEntity
import com.example.csmetrics.data.remote.RecentMatchModel
import com.example.csmetrics.ui.theme.CsFailure
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface GlobalViewState {
    object Idle : GlobalViewState
    object Loading : GlobalViewState
    data class Error(
        val aTitle: String,
        val aContent: String,
        val aConfirm: () -> Unit,
        val modifier: Modifier = Modifier,
        val aTitleColor: Color = Color.Unspecified,
        val aIconResId: Int? = null,
        val aIconContentDescription: String? = null,
        val aConfirmButtonText: String = "OK",
        val aDismissButtonText: String? = null,
        val aDismissRequest: (() -> Unit)? = null
    ) : GlobalViewState
}

data class UserFrame(
    var fActivePlayer: UserData? = null,
    var fMatchHistory: List<LeetifyOverviewMatch>? = null,
    var fHistoricalActivePlayer: UserData? = null,
    var fCurrentMatchView : LeetifyDetailedMatch? = null
)
class UserSessionViewModel(application: Application ) : AndroidViewModel(application) {
    private val _globalViewState = MutableStateFlow<GlobalViewState>(GlobalViewState.Idle)
    val fGlobalViewState: StateFlow<GlobalViewState> = _globalViewState.asStateFlow()
    val fDataManager = DataManager(getApplication())
    var fActiveFrame by mutableStateOf<UserFrame?>(UserFrame())

    var fNotificationState by mutableStateOf(false)

    init
    {
        Log.d("SESSION_VIEWMODEL", "INITALISING")
        viewModelScope.launch {
            val lLastLoggedInSteamID = fDataManager.fDataStoreManager.getLastUser()
            if( lLastLoggedInSteamID.isNotBlank() ) attemptFetchUserLogin(lLastLoggedInSteamID)
        }
    }

    fun updateNotificationState( aNewState : Boolean )
    {
        fNotificationState = aNewState
    }

    fun clearActivePlayer()
    {
        fActiveFrame = fActiveFrame?.copy(
            fActivePlayer = null
        )
        Log.d("SESSION_VIEWMODEL", "Active player cleared out for re-selection.")
    }

    fun deleteUserFromDatabase(aSteamID : String)
    {
        viewModelScope.launch {
            fDataManager.fDatabaseManager.deletePlayer(aSteamID)
        }
    }

    fun dropDatabase()
    {
        viewModelScope.launch {
            fDataManager.fDatabaseManager.deleteAllUnsavedMatches()
        }
    }

    fun cacheSafeUser()
    {
        viewModelScope.launch {
            val lSaveUser = fDataManager.fDatabaseManager.getAllSavedPlayers()[0]
            fDataManager.fDataStoreManager.setLastUser(lSaveUser.fSteamId)
        }
    }

    fun clearCurrentMatchView() {
        fActiveFrame = fActiveFrame?.copy(
            fCurrentMatchView = null
        )
        viewModelScope.launch {
            val lSteamID = fActiveFrame?.fActivePlayer?.fSteamData?.fSteamId
            if( lSteamID != null ) retrieveMatchHistory( lSteamID )
        }
    }

    fun saveDetailedMatch( aMatch : LeetifyDetailedMatch)
    {
        val lMatchData = aMatch.copy(
            fSaved = true
        )
        viewModelScope.launch {
            fDataManager.fDatabaseManager.insertDetailedMatch(lMatchData)
            fDataManager.fDatabaseManager.markMatchAsSaved(lMatchData.fMatchID)
        }
    }
    fun deleteDetailedMatch( aMatchID : String )
    {
        viewModelScope.launch {
            fDataManager.fDatabaseManager.markMatchAsUnsaved( aMatchID )
            fDataManager.fDatabaseManager.deleteDetailedMatch( aMatchID )
        }
    }

    fun updateCurrentMatch( aMatchID : String, onSuccess : () -> Unit )
    {
        viewModelScope.launch {
            Log.d("SESSION_VIEWMODEL", "Starting Fetch for Match: $aMatchID")
            _globalViewState.value = GlobalViewState.Loading
            val lMatchDataResponse = fDataManager.fetchMatchData( aMatchID )
            if ( lMatchDataResponse is MatchFetchResponse.Success )
            {
                Log.d("SESSION_VIEWMODEL", "FOUND MATCH ON ${lMatchDataResponse.fMatchData.fMapName} ON DATE: ${lMatchDataResponse.fMatchData.fFinishedAt}")
                fActiveFrame = fActiveFrame?.copy(
                    fCurrentMatchView = lMatchDataResponse.fMatchData
                )
                _globalViewState.value = GlobalViewState.Idle
                onSuccess()
            }
            if( lMatchDataResponse is MatchFetchResponse.Failure && lMatchDataResponse.aFailure == FailureType.MATCH_NOT_FOUND)
            {
                _globalViewState.value = GlobalViewState.Error(
                    aTitle = "Unable to Find Match!",
                    aContent = "This Match Doesn't Exist :0 How did you find it!",
                    aConfirm = { _globalViewState.value = GlobalViewState.Idle },
                    aTitleColor = CsFailure,
                    aIconResId = R.drawable.icon_unabletodownload,
                    aIconContentDescription = "DataBase Fail",
                    aConfirmButtonText = "Ok",
                )
            }
            if( lMatchDataResponse is MatchFetchResponse.Failure && lMatchDataResponse.aFailure == FailureType.NO_CACHED_BACKUP)
            {
                _globalViewState.value = GlobalViewState.Error(
                    aTitle = "Unable to Retrieve Match",
                    aContent = "Please Reconnect to the Internet and try again!",
                    aConfirm = { _globalViewState.value = GlobalViewState.Idle },
                    aTitleColor = CsFailure,
                    aIconResId = R.drawable.icon_database_off,
                    aIconContentDescription = "DataBase Fail",
                    aConfirmButtonText = "Ok",
                )
            }
            if( lMatchDataResponse is MatchFetchResponse.Error )
            {
                val lTitle = getApplication<Application>().getString(R.string.err_database_title)
                val lContent = getApplication<Application>().getString(R.string.err_database_content)
                _globalViewState.value = GlobalViewState.Error(
                    aTitle = lTitle,
                    aContent = lContent,
                    aConfirm = { _globalViewState.value = GlobalViewState.Idle },
                    aTitleColor = CsFailure,
                    aIconResId = R.drawable.icon_database_off,
                    aIconContentDescription = "DataBase Fail",
                    aConfirmButtonText = "Ok",
                )
            }
        }
    }

    fun attemptFetchUserLogin( aSteamID : String )
    {
        viewModelScope.launch {
            Log.d("SESSION_VIEWMODEL", "Starting Fetch for: $aSteamID")
            _globalViewState.value = GlobalViewState.Loading
            val lUserDataResponse = fDataManager.fetchUserData(aSteamID)
            if (lUserDataResponse is UserFetchResponse.Success) {
                fActiveFrame = fActiveFrame?.copy(
                    fActivePlayer = lUserDataResponse.fUserData
                )
                if (lUserDataResponse.fBackUp) {
                    Log.d("SESSION_VIEWMODEL", "FOUND BACKUP USER: $aSteamID")
                    val lTitle = getApplication<Application>().getString(R.string.bkup_database_title)
                    val lContent = getApplication<Application>().getString(R.string.bkup_database_content)
                    _globalViewState.value = GlobalViewState.Error(
                        aTitle = lTitle,
                        aContent = lContent,
                        aConfirm = { _globalViewState.value = GlobalViewState.Idle },
                        aTitleColor = CsFailure,
                        aIconResId = R.drawable.icon_database,
                        aIconContentDescription = "Offline Backup",
                        aConfirmButtonText = "Ok",
                    )
                }
                else
                {
                    Log.d("SESSION_VIEWMODEL", "FOUND NETWORK USER: $aSteamID")
                    _globalViewState.value = GlobalViewState.Idle
                    val lDatabaseResponse = fDataManager.fetchUserDataFromDatabase(aSteamID)
                    fActiveFrame = fActiveFrame?.copy(
                        fActivePlayer = lUserDataResponse.fUserData
                    )
                    if (lDatabaseResponse is UserFetchResponse.Success) {
                        fActiveFrame = fActiveFrame?.copy(
                            fHistoricalActivePlayer = lDatabaseResponse.fUserData
                        )
                    }
                    fDataManager.fDatabaseManager.insertSteamPlayer(lUserDataResponse.fUserData.fSteamData)
                    fDataManager.fDatabaseManager.insertLeetifyProfile(lUserDataResponse.fUserData.fLeetifyData)
                    fDataManager.fDatabaseManager.insertMatchesIgnoreConflict(
                        lUserDataResponse.fUserData.fMatchHistory.map { it.toLocalEntity(aSteamID) }
                    )
                    fActiveFrame?.fActivePlayer?.fMatchHistory = emptyList<RecentMatchModel>()
                    retrieveMatchHistory( aSteamID )
                }
            }
            if (lUserDataResponse is UserFetchResponse.Failure && lUserDataResponse.aFailure == FailureType.NO_LEETIFY_RECORD) {
                fDataManager.fDatabaseManager.deletePlayer(aSteamID)
                fDataManager.fDataStoreManager.deleteLastUser()
                _globalViewState.value = GlobalViewState.Idle
            }
            if (lUserDataResponse is UserFetchResponse.Failure && lUserDataResponse.aFailure == FailureType.USER_NOT_FOUND) {
                fDataManager.fDataStoreManager.deleteLastUser()
                _globalViewState.value = GlobalViewState.Idle
            }
            if (lUserDataResponse is UserFetchResponse.Failure && lUserDataResponse.aFailure == FailureType.NO_CACHED_BACKUP) {
                fDataManager.fDataStoreManager.deleteLastUser()
                _globalViewState.value = GlobalViewState.Idle
            }
            if (lUserDataResponse is UserFetchResponse.Error) {
                val lTitle = getApplication<Application>().getString(R.string.err_database_title)
                val lContent = getApplication<Application>().getString(R.string.err_database_content)
                _globalViewState.value = GlobalViewState.Error(
                    aTitle = lTitle,
                    aContent = lContent,
                    aConfirm = { _globalViewState.value = GlobalViewState.Idle },
                    aTitleColor = CsFailure,
                    aIconResId = R.drawable.icon_database_off,
                    aIconContentDescription = "DataBase Fail",
                    aConfirmButtonText = "Ok",
                )
            }
            Log.d("SESSION_VIEWMODEL", "FOUND NOTHING FROM: $aSteamID? SHOULDN'T BE HERE")
        }
    }

    suspend fun retrieveMatchHistory( aSteamID: String )
    {
        val lMatchHistory = fDataManager.fetchMatchHistoryFromDatabase( aSteamID )
        if (lMatchHistory is MatchHistoryResponse.Success)
        {
            fActiveFrame = fActiveFrame?.copy(
                fMatchHistory = lMatchHistory.fMatchHistory
            )
        }
        else if (lMatchHistory is MatchHistoryResponse.Failure && lMatchHistory.aFailure == FailureType.MATCH_NOT_FOUND)
        {
            _globalViewState.value = GlobalViewState.Error(
                aTitle = "Unable to Retrieve Matches!",
                aContent = "We Can't seem to find your available matches!",
                aConfirm = { _globalViewState.value = GlobalViewState.Idle },
                aTitleColor = CsFailure,
                aIconResId = R.drawable.icon_database,
                aIconContentDescription = "Failure To Find SteamID",
                aConfirmButtonText = "Ok",
            )
        }
        else
        {
            _globalViewState.value = GlobalViewState.Error(
                aTitle = "Unable to Retrieve Matches!",
                aContent = "We Can't seem to find your available matches!",
                aConfirm = { _globalViewState.value = GlobalViewState.Idle },
                aTitleColor = CsFailure,
                aIconResId = R.drawable.icon_database_off,
                aIconContentDescription = "Failure To Find SteamID",
                aConfirmButtonText = "Ok",
            )
        }
    }

    fun attemptUserLogin( aSteamID : String )
    {
        viewModelScope.launch {
            _globalViewState.value = GlobalViewState.Loading
            val lUserDataResponse = fDataManager.fetchUserDataFromNetwork( aSteamID )
            if(lUserDataResponse is UserFetchResponse.Error ) {
                val lTitle = getApplication<Application>().getString(R.string.err_network_title)
                val lContent = getApplication<Application>().getString(R.string.err_network_content)
                _globalViewState.value = GlobalViewState.Error(
                    aTitle = lTitle,
                    aContent = lContent,
                    aConfirm = { _globalViewState.value = GlobalViewState.Idle },
                    aTitleColor = CsFailure,
                    aIconResId = R.drawable.icon_networkdown,
                    aIconContentDescription = "Unable To Connect to the Internet",
                    aConfirmButtonText = "Ok",
                )
            }
            if(lUserDataResponse is UserFetchResponse.Failure )
            {

                if( lUserDataResponse.aFailure == FailureType.USER_NOT_FOUND )
                {
                    val lTitle = getApplication<Application>().getString(R.string.fail_login_title)
                    val lContent = getApplication<Application>().getString(R.string.fail_login_content)
                    _globalViewState.value = GlobalViewState.Error(
                        aTitle = lTitle,
                        aContent = lContent,
                        aConfirm = { _globalViewState.value = GlobalViewState.Idle },
                        aTitleColor = CsFailure,
                        aIconResId = R.drawable.icon_networkinaccessible,
                        aIconContentDescription = "Failure To Find SteamID",
                        aConfirmButtonText = "Ok",
                    )
                }
                else if( lUserDataResponse.aFailure == FailureType.NO_LEETIFY_RECORD )
                {
                    val lTitle = getApplication<Application>().getString(R.string.fail_leetify_title)
                    val lContent = getApplication<Application>().getString(R.string.fail_leetify_content)
                    _globalViewState.value = GlobalViewState.Error(
                        aTitle = lTitle,
                        aContent = lContent,
                        aConfirm = { _globalViewState.value = GlobalViewState.Idle },
                        aTitleColor = CsFailure,
                        aIconResId = R.drawable.icon_unabletodownload,
                        aIconContentDescription = "Failure To Reach Leetify Profile",
                        aConfirmButtonText = "Ok",
                    )
                }
                else
                {
                    val lTitle = getApplication<Application>().getString(R.string.err_generic_title)
                    val lContent = getApplication<Application>().getString(R.string.err_generic_content)
                    _globalViewState.value = GlobalViewState.Error(
                        aTitle = lTitle,
                        aContent = lContent,
                        aConfirm = { _globalViewState.value = GlobalViewState.Idle },
                        aTitleColor = CsFailure,
                        aIconResId = R.drawable.icon_unabletodownload,
                        aIconContentDescription = "Failure To Reach Leetify Profile",
                        aConfirmButtonText = "Ok",
                    )
                }
            }
            if(lUserDataResponse is UserFetchResponse.Success )
            {
                _globalViewState.value = GlobalViewState.Idle
                fActiveFrame = fActiveFrame?.copy(
                    fActivePlayer = lUserDataResponse.fUserData
                )


                Log.i("SESSION_VIEWMODEL", "SAVING USERDATA TO DATABASE!")
                fDataManager.fDatabaseManager.insertSteamPlayer(lUserDataResponse.fUserData.fSteamData)
                fDataManager.fDatabaseManager.insertLeetifyProfile(lUserDataResponse.fUserData.fLeetifyData)

                fDataManager.fDataStoreManager.setLastUser( aSteamID )
            }
        }
    }
}