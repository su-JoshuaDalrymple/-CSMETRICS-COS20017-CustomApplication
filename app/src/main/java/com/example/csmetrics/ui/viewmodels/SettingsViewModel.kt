package com.example.csmetrics.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.csmetrics.data.local.SteamPlayer
import java.util.Locale


class SettingsViewModel(
    private val aUserData : SteamPlayer,
    private val aDatabaseSize : Long,
    private val aSteamID : String,
    private val aNotificationToggle : (Boolean) -> Unit,
    private val aNotificationState : Boolean,
    val aClearCache : () -> Unit,
    val aDeleteUser : (String) -> Unit,
) : ViewModel()
{
    val fUserPersonaName = aUserData.fPersonaName
    var fNotifications by mutableStateOf(aNotificationState)
    val fSteamID = aSteamID

    val fDatabaseSize: String = run {
        if (aDatabaseSize <= 0) return@run "0 MB"
        val megabytes = aDatabaseSize.toDouble() / (1024 * 1024)
        return@run String.format(Locale.US, "%.2f MB", megabytes)
    }

    fun onNotificationToggled(aNewState: Boolean) {
        fNotifications = aNewState
        aNotificationToggle(fNotifications)
    }
}