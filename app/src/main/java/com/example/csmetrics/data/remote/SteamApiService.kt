package com.example.csmetrics.data.remote

import android.content.Context
import android.util.Log
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.io.File
import java.net.URL
import kotlin.coroutines.cancellation.CancellationException

data class SteamPlayerRootResponse(
    @SerializedName("response")
    val fResponse: SteamPlayerContainer
)

data class SteamPlayerContainer(
    @SerializedName("players")
    val fPlayers: List<SteamPlayerModel>
)

data class SteamPlayerModel(
    @SerializedName("steamid")
    val fSteamId: String,
    @SerializedName("communityvisibilitystate")
    val fCommunityVisibilityState: Int,
    @SerializedName("profilestate")
    val fProfileState: Int,
    @SerializedName("personaname")
    val fPersonaName: String,
    @SerializedName("commentpermission")
    val fCommentPermission: Int,
    @SerializedName("profileurl")
    val fProfileUrl: String,
    @SerializedName("avatar")
    val fAvatar: String,
    @SerializedName("avatarmedium")
    val fAvatarMedium: String,
    @SerializedName("avatarfull")
    val fAvatarFull: String,
    @SerializedName("avatarhash")
    val fAvatarHash: String,
    @SerializedName("lastlogoff")
    val fLastLogOff: Int,
    @SerializedName("personastate")
    val fPersonaState: Int,
    @SerializedName("primaryclanid")
    val fPrimaryClanId: String?,
    @SerializedName("timecreated")
    val fTimeCreated: Int,
    @SerializedName("personastateflags")
    val fPersonaStateFlags: Int,
    @SerializedName("loccountrycode")
    val fLocCountryCode: String?,
    @SerializedName("locstatecode")
    val fLocStateCode: String?,
    @SerializedName("loccityid")
    val fLocCityId: Int?
)


data class SteamPlayer(
    val fSteamId: String,
    val fPersonaName: String,
    val fAvatarFull: String,
    var localAvatarPath: String
)

interface SteamApiService {
    @GET("ISteamUser/GetPlayerSummaries/v0002/")
    suspend fun getPlayerSummaries(
        @Query("key") aApiKey: String,
        @Query("steamids") aSteamIds: String
    ): Response<SteamPlayerRootResponse>
}

object SteamRetrofitClient {
    private const val BASE_URL = "https://api.steampowered.com/"

    val instance: SteamApiService by lazy {
        val lRetrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        lRetrofit.create(SteamApiService::class.java)
    }
}

object SteamUserRepository {
    suspend fun fetchSteamProfile( context: Context, aSteamID: String ): SteamPlayer? {
        return try
        {
            val aKey = "34E527E4FA6F6A869B3E1BDFCCC4804D"
            val  lResponse = SteamRetrofitClient.instance.getPlayerSummaries(aKey, aSteamID)

            if ( lResponse.isSuccessful && lResponse.body() != null) {
                val lPlayersList = lResponse.body()?.fResponse?.fPlayers
                if (!lPlayersList.isNullOrEmpty())
                {

                    val lAvatarURL = lPlayersList[0].fAvatarFull
                    val localPath = fetchSteamAvatar(
                        context,
                        lAvatarURL,
                        aSteamID
                    )
                    return SteamPlayer(
                        fSteamId = lPlayersList[0].fSteamId,
                        fPersonaName = lPlayersList[0].fPersonaName,
                        fAvatarFull = lPlayersList[0].fAvatarFull,
                        localAvatarPath = localPath ?: ""
                    )
                }
                else null
            }
            else null
        }
        catch (e: Exception)
        {
            if (e is CancellationException) throw e
            throw e
        }
    }
    private suspend fun fetchSteamAvatar( aContext: Context, aURL: String, aSteamID: String ): String? {
        return withContext(Dispatchers.IO) {
            try {
                val appContext = aContext.applicationContext
                val localFile = File(appContext.filesDir, "avatar_$aSteamID.jpg")

                URL( aURL ).openStream().use { input ->
                    localFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                localFile.absolutePath
            }
            catch (e: Exception) {
                null
            }
        }
    }
}