package com.example.csmetrics.ui.viewmodels

import androidx.lifecycle.ViewModel
import com.example.csmetrics.data.local.LeetifyDetailedMatch
import com.example.csmetrics.data.remote.MatchPlayerStatsModel

sealed interface Placement
{
    object FIRST : Placement
    object SECOND : Placement
    object THIRD : Placement
}

data class PlayerCardData (
    val fPlayerName: String,
    val fPlacement : Placement,
    val fTeam : Int,
    val fLeetifyRating : Float
)

class DetailedMatchViewModel( private val aMatchData: LeetifyDetailedMatch, private val aSteamUserId : String ) : ViewModel()
{

    val fPlayerNamesNormalised:LeetifyDetailedMatch = aMatchData.copy(
        fPlayerStats = aMatchData.fPlayerStats.map { player ->
            val maxChars = 8

            val cleanedName =
                if (player.fPlayerName.length > maxChars)
                    "${player.fPlayerName.take(maxChars)}..."

                else
                    player.fPlayerName

            player.copy(fPlayerName = cleanedName)
        }
    )
    private val fSortedPlayersDescending = fPlayerNamesNormalised.fPlayerStats.sortedByDescending { it.fLeetifyRating }

    private val fTeamMap: Map< Int, List<MatchPlayerStatsModel>> = fSortedPlayersDescending.groupBy { it.fInitialTeamNumber }

    val fTeamOne: List<MatchPlayerStatsModel> = fTeamMap[2].orEmpty()
    val fTeamTwo: List<MatchPlayerStatsModel> = fTeamMap[3].orEmpty()
    val fTopThreePlayers: List<PlayerCardData> = fSortedPlayersDescending.take(3).mapIndexed { index, player ->
        val placement = when (index) {
            0 -> Placement.FIRST
            1 -> Placement.SECOND
            else -> Placement.THIRD
        }
        PlayerCardData(
            fPlayerName = player.fPlayerName,
            fPlacement = placement,
            fTeam = if (player.fInitialTeamNumber == 3) 1 else 0,
            fLeetifyRating = player.fLeetifyRating.toFloat() * 100
        )
    }
}