package com.example.csmetrics.ui.viewmodels

import android.graphics.BitmapFactory
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.csmetrics.data.local.SteamPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File


sealed interface LoginViewState {

    sealed interface LoginUser : LoginViewState {
        object Login : LoginUser
        object Switch : LoginUser
    }
    object SwitchUser : LoginViewState
}


class LoginViewModel(
    private val fLoginNewAccount: (String) -> Unit,
    private val fLoginSavedAccount: (String) -> Unit,
    private val fUserProfiles: List<SteamPlayer>? = null
) : ViewModel()
{
    private val _LoginViewState = MutableStateFlow<LoginViewState>(LoginViewState.LoginUser.Login)

    val fLoginViewState: StateFlow<LoginViewState> = _LoginViewState.asStateFlow()

    var fSteamID by mutableStateOf("")

    init {
        if( !fUserProfiles.isNullOrEmpty() ) _LoginViewState.value = LoginViewState.SwitchUser
    }
    fun onSteamIDChanged(aValue: String) {
        fSteamID = aValue
    }

    fun submitSteamID()
    {
        if(fSteamID.isBlank()) return
        fLoginNewAccount(fSteamID)
    }

    companion object {
        fun provideFactory(
            aUserProfiles: List<SteamPlayer>? = null,
            aLoginNewAccount: (String) -> Unit,
            aLoginSavedAccount: (String) -> Unit
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return LoginViewModel(
                        fLoginNewAccount = aLoginNewAccount,
                        fLoginSavedAccount = aLoginSavedAccount,
                        fUserProfiles = aUserProfiles
                    ) as T
                }
            }
    }
    fun fAttemptLoginFromSavedUser( aSteamID : String )
    {
        fLoginSavedAccount(aSteamID)
    }

    fun fReturnFromLogin()
    {
        _LoginViewState.value = LoginViewState.SwitchUser
    }

    fun fAddNewUser()
    {
        _LoginViewState.value = LoginViewState.LoginUser.Switch
    }

    val fUserCount = fUserProfiles?.count() ?: 0

    fun getSteamID(n: Int): String {
        return fUserProfiles?.getOrNull(n)?.fSteamId ?: ""
    }
    fun getPersonaName(n: Int): String {
        return fUserProfiles?.getOrNull(n)?.fPersonaName ?: "Unknown User"
    }
    fun getUserBitmap( aUserNumber : Int ) : ImageBitmap?
    {
        val lFile = File(fUserProfiles!![aUserNumber].localAvatarPath)
        return if (lFile.exists()) {
            BitmapFactory.decodeFile(lFile.absolutePath)?.asImageBitmap()
        }
        else null
    }
}