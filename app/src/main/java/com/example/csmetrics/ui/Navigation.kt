package com.example.csmetrics.ui

import android.util.Log
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.csmetrics.data.local.LeetifyOverviewMatch
import com.example.csmetrics.data.local.SteamPlayer
import com.example.csmetrics.ui.screens.CsAlertDialog
import com.example.csmetrics.ui.screens.CsLoadingScreen
import com.example.csmetrics.ui.screens.CsMatchHeaderScreen
import com.example.csmetrics.ui.screens.CsProfileHeaderScreen
import com.example.csmetrics.ui.screens.CsScaffold
import com.example.csmetrics.ui.screens.DashboardViewScreen
import com.example.csmetrics.ui.screens.DetailedMatchViewScreen
import com.example.csmetrics.ui.screens.LoginViewScreen
import com.example.csmetrics.ui.screens.MatchListViewScreen
import com.example.csmetrics.ui.screens.SettingViewScreen
import com.example.csmetrics.ui.viewmodels.CsHeaderViewModel
import com.example.csmetrics.ui.viewmodels.CsMatchHeaderViewModel
import com.example.csmetrics.ui.viewmodels.DashboardViewModel
import com.example.csmetrics.ui.viewmodels.DetailedMatchViewModel
import com.example.csmetrics.ui.viewmodels.GlobalViewState
import com.example.csmetrics.ui.viewmodels.LoginViewModel
import com.example.csmetrics.ui.viewmodels.MatchListViewModel
import com.example.csmetrics.ui.viewmodels.SettingsViewModel
import com.example.csmetrics.ui.viewmodels.UserSessionViewModel

object Routes {
    const val LOGIN = "login"
    const val DASHBOARD = "dashboard"
    const val MATCHLIST = "matchlist"
    const val MATCHVIEW = "matchview"
    const val SETTINGS = "settings"
    const val SWITCHUSER = "switchuser"
}

@Composable
fun AppNavigation(
    aUserSessionViewModel: UserSessionViewModel,
) {
    val fNavigationController = rememberNavController()
    val lGlobalViewState by aUserSessionViewModel.fGlobalViewState.collectAsState()
    val fActiveFrame = aUserSessionViewModel.fActiveFrame

    val navBackStackEntry by fNavigationController.currentBackStackEntryAsState()
    val lCurrentRoute = navBackStackEntry?.destination?.route

    LaunchedEffect(fActiveFrame?.fActivePlayer, lCurrentRoute) {
        val activePlayer = fActiveFrame?.fActivePlayer

        if (activePlayer != null) {
            if (lCurrentRoute == Routes.LOGIN || lCurrentRoute == Routes.SWITCHUSER) {
                fNavigationController.navigate(Routes.DASHBOARD) {
                    popUpTo(Routes.LOGIN) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
        else {
            if (lCurrentRoute != Routes.LOGIN &&
                lCurrentRoute != Routes.SWITCHUSER &&
                lCurrentRoute != null
            ) {
                fNavigationController.navigate(Routes.LOGIN) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }
    NavHost(
        navController = fNavigationController,
        startDestination = Routes.LOGIN,
    )
    {
        composable(Routes.LOGIN) {
            val lLoginViewModel: LoginViewModel = viewModel(
                key = "switch_user_0",
                factory = LoginViewModel.provideFactory(
                    aUserProfiles = emptyList(),
                    aLoginNewAccount = { lSteamID ->
                        aUserSessionViewModel.attemptUserLogin(aSteamID = lSteamID)
                    },
                    aLoginSavedAccount = {},
                )
            )
            LoginViewScreen(lLoginViewModel)
        }

        composable(Routes.DASHBOARD) {
            CsScaffold(
                aCurrentRoute = lCurrentRoute ?: "",
                aNavigationController = fNavigationController,
                aOnSwitchUserClick = {
                    aUserSessionViewModel.clearActivePlayer()
                },
                aTopBar = {
                    val lActivePlayer = fActiveFrame?.fActivePlayer
                    if (lActivePlayer != null) {
                        val headerViewModel: CsHeaderViewModel = viewModel(
                            key = lActivePlayer.fSteamData.fSteamId,
                            factory = viewModelFactory {
                                initializer {
                                    CsHeaderViewModel(aUserData = lActivePlayer)
                                }
                            }
                        )
                        CsProfileHeaderScreen(viewModel = headerViewModel)
                    }
                }
            ) { innerPadding ->
                val lUserStats = fActiveFrame?.fActivePlayer?.fLeetifyData
                if(lUserStats != null){
                    val lDashboardViewmodel: DashboardViewModel = viewModel(
                        key = "Dashboard_${lUserStats.fSteamID}",
                        factory = DashboardViewModel.provideFactory(
                            userData = lUserStats
                        )
                    )
                    DashboardViewScreen(
                        aModifier = Modifier.padding(innerPadding),
                        aViewModel = lDashboardViewmodel,
                    )
                }
            }
        }

        composable(Routes.MATCHLIST) {
            CsScaffold(
                aCurrentRoute = lCurrentRoute ?: "",
                aNavigationController = fNavigationController,
                aOnSwitchUserClick = {
                    aUserSessionViewModel.clearActivePlayer()
                },
                aTopBar = {
                    val lActivePlayer = fActiveFrame?.fActivePlayer
                    if (lActivePlayer != null) {
                        val headerViewModel: CsHeaderViewModel = viewModel(
                            key = lActivePlayer.fSteamData.fSteamId,
                            factory = viewModelFactory {
                                initializer {
                                    CsHeaderViewModel(aUserData = lActivePlayer)
                                }
                            }
                        )
                        CsProfileHeaderScreen(viewModel = headerViewModel)
                    }
                }
            ) { innerPadding ->
                val lMatchHistory: List<LeetifyOverviewMatch>? = fActiveFrame?.fMatchHistory
                if (lMatchHistory != null) {
                    val listViewModel: MatchListViewModel = viewModel(
                        key = fActiveFrame.fActivePlayer?.fSteamData?.fSteamId,
                        factory = viewModelFactory {
                            initializer {
                                MatchListViewModel(
                                    aRecentMatches = lMatchHistory,
                                    aCallback = { lMatchID ->
                                        aUserSessionViewModel.updateCurrentMatch(
                                            lMatchID,
                                            onSuccess = {
                                                fNavigationController.navigate(Routes.MATCHVIEW) {
                                                    launchSingleTop = true
                                                }
                                            }
                                        )
                                    }
                                )
                            }
                        }
                    )

                    MatchListViewScreen(
                        viewModel = listViewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }

        composable(Routes.MATCHVIEW) {

            DisposableEffect(Unit) {
                onDispose {
                    aUserSessionViewModel.clearCurrentMatchView()
                }
            }

            CsScaffold(
                aCurrentRoute = lCurrentRoute ?: "",
                aNavigationController = fNavigationController,
                aOnSwitchUserClick = {
                    aUserSessionViewModel.clearActivePlayer()
                },
                aTopBar = {
                    val currentMatch = aUserSessionViewModel.fActiveFrame?.fCurrentMatchView
                    val lCurrentPlayer = fActiveFrame?.fActivePlayer?.fSteamData?.fSteamId
                    if (currentMatch != null && lCurrentPlayer != null) {
                        val headerViewModel: CsMatchHeaderViewModel = viewModel(
                            key = currentMatch.fMatchID,
                            factory = viewModelFactory {
                                initializer {
                                    CsMatchHeaderViewModel(
                                        aMatchData = currentMatch,
                                        aSaveMatch = { lDetailedMatch ->
                                            aUserSessionViewModel.saveDetailedMatch(lDetailedMatch)
                                        },
                                        aDeleteMatch = { lDetailedMatchID ->
                                            aUserSessionViewModel.deleteDetailedMatch(
                                                lDetailedMatchID
                                            )
                                        },
                                        aPlayerID = lCurrentPlayer,
                                    )
                                }
                            }
                        )
                        CsMatchHeaderScreen(
                            viewModel = headerViewModel,
                        )
                    }
                }
            ) { innerPadding ->
                val lCurrentMatch = fActiveFrame?.fCurrentMatchView
                val lCurrentPlayer: String? = fActiveFrame?.fActivePlayer?.fSteamData?.fSteamId
                if (lCurrentMatch != null && lCurrentPlayer != null ) {
                    val detailedMatchModel: DetailedMatchViewModel = viewModel(
                        key = fActiveFrame.fActivePlayer?.fSteamData?.fSteamId,
                        factory = viewModelFactory {
                            initializer {
                                DetailedMatchViewModel(
                                    aMatchData = lCurrentMatch,
                                    aSteamUserId = lCurrentPlayer
                                )
                            }
                        }
                    )

                    DetailedMatchViewScreen(
                        aModifier = Modifier.padding(innerPadding),
                        aViewModel = detailedMatchModel
                    )
                }
            }
        }

        composable(Routes.SETTINGS) {
            val activePlayer = aUserSessionViewModel.fActiveFrame?.fActivePlayer

            if (activePlayer != null) {
                val dbFile = LocalContext.current.getDatabasePath("cs_metrics_database")
                val currentDbSize = if (dbFile.exists()) dbFile.length() else 0L

                val lSettingsViewModel: SettingsViewModel = viewModel(
                    key = activePlayer.fSteamData.fSteamId,
                    factory = viewModelFactory {
                        initializer {
                            SettingsViewModel(
                                aUserData = activePlayer.fSteamData,
                                aDatabaseSize = currentDbSize,
                                aSteamID = activePlayer.fSteamData.fSteamId,
                                aClearCache = {
                                    aUserSessionViewModel.dropDatabase()
                                },
                                aDeleteUser = { lSteamID: String ->
                                    aUserSessionViewModel.cacheSafeUser()
                                    aUserSessionViewModel.deleteUserFromDatabase(lSteamID)
                                    fNavigationController.navigate(Routes.SWITCHUSER) {
                                        aUserSessionViewModel.clearActivePlayer()
                                        popUpTo(Routes.DASHBOARD) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                },
                                aNotificationState = aUserSessionViewModel.fNotificationState,
                                aNotificationToggle = { newState ->
                                    aUserSessionViewModel.updateNotificationState(newState)
                                }
                            )
                        }
                    }
                )
                CsScaffold(
                    aCurrentRoute = lCurrentRoute ?: "",
                    aNavigationController = fNavigationController,
                    aOnSwitchUserClick = {
                        aUserSessionViewModel.clearActivePlayer()
                    },
                ) { innerPadding ->
                    SettingViewScreen(
                        viewModel = lSettingsViewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }

        composable(Routes.SWITCHUSER) {
            val lSavedPlayers by produceState<List<SteamPlayer>?>(initialValue = null) {
                value = aUserSessionViewModel.fDataManager.fDatabaseManager.getAllSavedPlayers()
            }
            val lLoginViewModel: LoginViewModel = viewModel(
                key = "switch_user_${lSavedPlayers?.size ?: 0}",
                factory = LoginViewModel.provideFactory(
                    aUserProfiles = lSavedPlayers ?: emptyList(),
                    aLoginNewAccount = { lSteamID ->
                        aUserSessionViewModel.attemptUserLogin(aSteamID = lSteamID)
                    },
                    aLoginSavedAccount = { lSteamID ->
                        Log.d("NAVIGATION", "ATTEMPTING LOGIN FOR: $lSteamID")
                        aUserSessionViewModel.attemptFetchUserLogin(aSteamID = lSteamID)
                    },
                )
            )
            LoginViewScreen(lLoginViewModel)
        }
    }

    when (val lCurrentViewState = lGlobalViewState) {
        is GlobalViewState.Loading -> {
            CsLoadingScreen()
        }
        is GlobalViewState.Error -> {
            CsAlertDialog(
                modifier = lCurrentViewState.modifier,
                aTitle = lCurrentViewState.aTitle,
                aContent = lCurrentViewState.aContent,
                aConfirm = lCurrentViewState.aConfirm,
                aTitleColor = lCurrentViewState.aTitleColor,
                aIconResId = lCurrentViewState.aIconResId,
                aIconContentDescription = lCurrentViewState.aIconContentDescription,
                aConfirmButtonText = lCurrentViewState.aConfirmButtonText,
                aDismissRequest = lCurrentViewState.aDismissRequest,
                aDismissButtonText = lCurrentViewState.aDismissButtonText
            )
        }
        else -> {}
    }
}