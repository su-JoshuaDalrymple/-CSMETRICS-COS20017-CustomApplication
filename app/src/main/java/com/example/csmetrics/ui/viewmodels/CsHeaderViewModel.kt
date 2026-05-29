package com.example.csmetrics.ui.viewmodels

import android.graphics.BitmapFactory
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.ViewModel
import com.example.csmetrics.R
import com.example.csmetrics.data.UserData
import com.example.csmetrics.data.local.LeetifyDetailedMatch
import com.example.csmetrics.ui.theme.*
import com.example.csmetrics.ui.theme.getMapBadge
import com.example.csmetrics.ui.theme.getMapBanner
import java.io.File
import java.util.Locale

class CsHeaderViewModel(private val aUserData: UserData?) : ViewModel() {

    private val fCompetitiveBadges = listOf(
        R.drawable.rnk_0, R.drawable.rnk_1, R.drawable.rnk_2, R.drawable.rnk_3,
        R.drawable.rnk_4, R.drawable.rnk_5, R.drawable.rnk_6, R.drawable.rnk_7,
        R.drawable.rnk_8, R.drawable.rnk_9, R.drawable.rnk_10, R.drawable.rnk_11,
        R.drawable.rnk_12, R.drawable.rnk_13, R.drawable.rnk_14, R.drawable.rnk_15,
        R.drawable.rnk_16, R.drawable.rnk_17, R.drawable.rnk_18
    )

    private val fPremierBackgrounds = listOf(
        R.drawable.prem_0, R.drawable.prem_1, R.drawable.prem_2,
        R.drawable.prem_3, R.drawable.prem_4, R.drawable.prem_5, R.drawable.prem_6
    )

    private val fPremierColors = listOf(
        CsPrem_Gray, CsPrem_LtBlue, CsPrem_Blue, CsPrem_Purple,
        CsPrem_Pink, CsPrem_Red, CsPrem_Gold
    )

    val fPersonaName: String = aUserData?.fSteamData?.fPersonaName ?: "Username"

    val fAvatarBitmap: ImageBitmap? = run {
        val lImagePath = aUserData?.fSteamData?.localAvatarPath
        if (!lImagePath.isNullOrEmpty()) {
            val lFile = File(lImagePath)
            if (lFile.exists()) {
                BitmapFactory.decodeFile(lFile.absolutePath)?.asImageBitmap()
            } else null
        } else null
    }

    val fPremierRating: String = run {
        val rating = aUserData?.fLeetifyData?.fRanks?.fPremierRating ?: 0
        String.format(Locale.US, "%,d", rating)
    }

    val fPremierTier: Int = run {
        val rating = aUserData?.fLeetifyData?.fRanks?.fPremierRating ?: 0
        (rating / 5000).coerceAtMost(6)
    }

    val fPremierBadgeRes: Int = fPremierBackgrounds[fPremierTier]

    val fPremierRatingColor: Color = fPremierColors[fPremierTier]

    val fCompetitiveBadgeRank: Int = run {
        val ranksList = aUserData?.fLeetifyData?.fRanks?.fCompetitiveRanks
        if (!ranksList.isNullOrEmpty())
        {
            val maxRankVal = ranksList.maxOf { it.fRank }.coerceAtMost(18)
            fCompetitiveBadges[maxRankVal]
        }
        else
        {
            fCompetitiveBadges[0]
        }
    }
}

class CsMatchHeaderViewModel(
    private val aMatchData: LeetifyDetailedMatch,
    private val aSaveMatch : (LeetifyDetailedMatch) -> Unit,
    private val aDeleteMatch : (String) -> Unit,
    private val aPlayerID : String
) : ViewModel() {
    var isSaved by mutableStateOf(aMatchData.fSaved)
        private set

    private val fMap: String = aMatchData.fMapName

    val fMapName: String = run {
        val rawName = fMap.substringAfter("_")
        rawName.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.US) else it.toString() }
    }

    val fMapBanner: Int = run {
        val lStandardizedName = fMap.lowercase().trim()
        getMapBanner( lStandardizedName )
    }
    val fMapBadge: Int = run {
        val lStandardizedName = fMap.lowercase().trim()
        getMapBadge( lStandardizedName )
    }

    val fMatchScore : String = run {
        "${aMatchData.fTeamScores[0].fScore} : ${aMatchData.fTeamScores[1].fScore}"
    }

    val fPlayerTeam: Int = when (aMatchData.fPlayerStats.find { it.fSteam64Id == aPlayerID }?.fInitialTeamNumber) {
        2 -> 2
        3 -> 3
        else -> 0
    }

    val fMatchScoreColour : Color = run {
        val playerTeamNumber = if (fPlayerTeam == 2) 2 else 3
        val opponentTeamNumber = if (fPlayerTeam == 2) 3 else 2

        val playerTeamScore = aMatchData.fTeamScores.find { it.fTeamNumber == playerTeamNumber }?.fScore ?: 0
        val opponentTeamScore = aMatchData.fTeamScores.find { it.fTeamNumber == opponentTeamNumber }?.fScore ?: 0

        if (playerTeamScore > opponentTeamScore) CsSuccess
        else if (playerTeamScore < opponentTeamScore) CsFailure
        else CsTextSecondary
    }

    val fMatchDate : String = run {
        aMatchData.fFinishedAt.split("T", ignoreCase = true)[0]
    }

    fun saveMatch()
    {
        isSaved = !isSaved
        if(isSaved) aSaveMatch( aMatchData )
        else aDeleteMatch( aMatchData.fMatchID )
    }
}