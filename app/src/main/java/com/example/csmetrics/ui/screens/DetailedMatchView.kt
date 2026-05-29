package com.example.csmetrics.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.csmetrics.R
import com.example.csmetrics.data.remote.MatchPlayerStatsModel
import com.example.csmetrics.ui.theme.CsBackgroundSecondary
import com.example.csmetrics.ui.theme.CsBackgroundTertiary
import com.example.csmetrics.ui.theme.CsFailure
import com.example.csmetrics.ui.theme.CsSuccess
import com.example.csmetrics.ui.theme.CsTextPrimary
import com.example.csmetrics.ui.theme.CsTextSecondary
import com.example.csmetrics.ui.theme.CsTrophy_Bronze
import com.example.csmetrics.ui.theme.CsTrophy_Gold
import com.example.csmetrics.ui.theme.CsTrophy_Silver
import com.example.csmetrics.ui.viewmodels.DetailedMatchViewModel
import com.example.csmetrics.ui.viewmodels.Placement
import com.example.csmetrics.ui.viewmodels.PlayerCardData
import java.util.Locale

@Composable
fun DetailedMatchViewScreen(
        aViewModel: DetailedMatchViewModel,
        aModifier: Modifier = Modifier,
    ) {
    DetailedMatchView(
        modifier = aModifier,
        aTopThreePlayers = aViewModel.fTopThreePlayers,
        aTeamOne = aViewModel.fTeamOne,
        aTeamTwo = aViewModel.fTeamTwo,
    )
}

@Composable
fun DetailedMatchView(
    modifier: Modifier = Modifier,
    aTopThreePlayers : List<PlayerCardData>,
    aTeamOne : List<MatchPlayerStatsModel>,
    aTeamTwo : List<MatchPlayerStatsModel>
)
{
    var fPlayerSheetInspect by remember { mutableStateOf<MatchPlayerStatsModel?>(null) }

    Box(
        modifier = modifier
            .fillMaxHeight()
            .padding(horizontal = 16.dp)
    ) {
        LazyColumn(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
            modifier = Modifier.padding(vertical = 18.dp)
        )
        {
            items( aTopThreePlayers.count() )
            { lPlayerIndex ->
                CsPlayerCard(
                    aPlayerName = aTopThreePlayers[lPlayerIndex].fPlayerName,
                    aPlacement = aTopThreePlayers[lPlayerIndex].fPlacement,
                    aTeam = aTopThreePlayers[lPlayerIndex].fTeam,
                    aLeetifyRating = aTopThreePlayers[lPlayerIndex].fLeetifyRating,
                )

            }
            item {
                CsTeamView(
                    aTeam = aTeamOne,
                    aInspectPlayer = { lPlayer ->
                        fPlayerSheetInspect = lPlayer
                    }
                )
                Spacer(modifier = Modifier.height(32.dp))
                CsTeamView(
                    aTeam = aTeamTwo,
                    aInspectPlayer = { lPlayer ->
                        fPlayerSheetInspect = lPlayer
                    }
                )
            }
         }
    }
    fPlayerSheetInspect?.let { player ->
        CsBottomSheet(
            aTitle = player.fPlayerName,
            aDismissRequest = { fPlayerSheetInspect = null },
            aIconResId = R.drawable.icon_user,
            aIconContentDescription = "Player Icon"
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CsBackgroundSecondary, shape = RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Scoreboard Line",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                        Text(
                            text = "${player.fTotalKills}K / ${player.fTotalAssists}A / ${player.fTotalDeaths}D",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "K/D Ratio: ${String.format(Locale.US, "%.2f", player.fKdRatio)}  -  Score: ${player.fPersonalScore}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }

                    LeetifyRatingCircle(
                        aRating = player.fLeetifyRating.toFloat() * 100,
                        aCircleSize = 72.dp,
                        aStrokeWidth = 6.dp
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                            RoundedCornerShape(24.dp)
                        )
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.team_1),
                        contentDescription = "CT Side",
                        modifier = Modifier.fillMaxHeight(),
                        contentScale = ContentScale.Fit
                    )
                    Text(
                        "CT \nRating",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(Modifier.weight(1f))
                    LeetifyRatingCircle(
                        aRating = player.fCtLeetifyRating.toFloat() * 100,
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                            RoundedCornerShape(24.dp)
                        )
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.team_0),
                        contentDescription = "T Side",
                        modifier = Modifier.fillMaxHeight(),
                        contentScale = ContentScale.Fit
                    )
                    Text(
                        "T \nRating",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(Modifier.weight(1f))
                    LeetifyRatingCircle(
                        aRating = player.fTLeetifyRating.toFloat() * 100,
                    )
                }

                AnalysisCard(aTitle = "Aim & Mechanics") {
                    AnalysisRow(
                        aLabel = "Enemy-Spotted Accuracy",
                        aValue = "${(player.fAccuracyEnemySpotted * 100).toInt()}%",
                        aSubtext = "${player.fShotsHitEnemySpotted}/${player.fShotsFiredEnemySpotted} hit on target"
                    )
                    AnalysisRow(
                        aLabel = "Headshot Efficiency",
                        aValue = "${((player.fTotalHsKills.toFloat() / player.fTotalKills.coerceAtLeast(1)) * 100).toInt()}%",
                        aSubtext = "${player.fTotalHsKills} headshot kills"
                    )
                    AnalysisRow(
                        aLabel = "Perfect Counter-Strafing",
                        aValue = "${(player.fCounterStrafingShotsGoodRatio * 100).toInt()}%",
                        aSubtext = "${player.fCounterStrafingShotsGood} accurate counter-strafes strafes"
                    )
                    AnalysisRow(
                        aLabel = "Recoil Control Accuracy",
                        aValue = "${(player.fSprayAccuracy * 100).toInt()}%",
                        aSubtext = "Hits on target during sprays"
                    )
                }

                AnalysisCard(aTitle = "Match Impact") {
                    AnalysisRow(
                        aLabel = "Average Damage / Round (ADR)",
                        aValue = String.format(Locale.US, "%.1f", player.fTotalDamage.toFloat() / player.fRoundsCount.coerceAtLeast(1)),
                        aSubtext = "${player.fTotalDamage} total match damage"
                    )

                    val multiKillSummary = listOfNotNull(
                        if (player.fMulti1k > 0) "${player.fMulti1k} 1k" else null,
                        if (player.fMulti2k > 0) "${player.fMulti2k} 2k" else null,
                        if (player.fMulti3k > 0) "${player.fMulti3k} 3k" else null,
                        if (player.fMulti4k > 0) "${player.fMulti4k} 4k" else null,
                        if (player.fMulti5k > 0) "${player.fMulti5k} Aces" else null
                    ).joinToString("  -  ")

                    AnalysisRow(
                        aLabel = "Multi-Kill Rounds",
                        aValue = "${player.fMulti2k + player.fMulti3k + player.fMulti4k + player.fMulti5k}",
                        aSubtext = multiKillSummary.ifEmpty { "No multi-kill rounds" }
                    )
                }

                AnalysisCard(aTitle = "Teamplay & Utility") {
                    AnalysisRow(
                        aLabel = "Trade Kill Success Rate",
                        aValue = "${(player.fTradeKillsSuccessPercentage * 100).toInt()}%",
                        aSubtext = "${player.fTradeKillsSucceed}/${player.fTradeKillAttempts} successfully traded kills"
                    )

                    AnalysisRow(
                        aLabel = "Traded Deaths Success Rate",
                        aValue = "${(player.fTradedDeathAttemptsPercentage * 100).toInt()}%",
                        aSubtext = "${player.fTradedDeathsSucceed}/${player.fTradedDeathAttempts} successfully traded deaths"
                    )

                    AnalysisRow(
                        aLabel = "Flashbang Blind Duration",
                        aValue = "${String.format(Locale.US, "%.2f", player.fFlashbangHitFoeAvgDuration)}s",
                        aSubtext = "Blinded ${player.fFlashbangHitFoe} foes leading to ${player.fFlashAssist} kills"
                    )

                    AnalysisRow(
                        aLabel = "Utility Thrown Breakdown",
                        aValue = "${player.fSmokeThrown + player.fMolotovThrown + player.fHeThrown}",
                        aSubtext = "Smokes: ${player.fSmokeThrown}  |  Mollies: ${player.fMolotovThrown}  |  HEs: ${player.fHeThrown}"
                    )

                    AnalysisRow(
                        aLabel = "Average Unused Utility",
                        aValue = "$${player.fUtilityOnDeathAvg}",
                        aSubtext = "Average value of utility upon death."
                    )

                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun AnalysisCard(
    aTitle: String,
    aModifier: Modifier = Modifier,
    aContent: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = aModifier.fillMaxWidth()) {
        Text(
            text = aTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CsBackgroundSecondary, shape = RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = aContent
        )
        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
private fun AnalysisRow(
    aLabel: String,
    aValue: String,
    aSubtext: String,
    aModifier: Modifier = Modifier
) {
    Row(
        modifier = aModifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = aLabel,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = CsTextPrimary
            )
            Text(
                text = aSubtext,
                style = MaterialTheme.typography.labelSmall,
                color = CsTextSecondary
            )
        }
        Text(
            text = aValue,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = CsTextPrimary
        )
    }
}

data class RatingBoundaries (
    val fLowestBound: Float = -2.0f,
    val fLowBound: Float = 0.0f,
    val fHighBound: Float = 2.0f,
    val fHighestBound: Float = 5.0f,
)
@Composable
fun LeetifyRatingCircle(
    aModifier: Modifier = Modifier,
    aRating: Float,
    aInvert: Boolean = false,
    aSolidColor: Color? = null,
    aRatingBoundaries: RatingBoundaries = RatingBoundaries(),
    aTextDecoration: String = "",
    aIsRating: Boolean = true,
    aMinRating: Float = -10f,
    aMaxRating: Float = 10f,
    aCircleSize: Dp = 64.dp,
    aStrokeWidth: Dp = 5.dp,
) {
    val progress = ( (aRating - aMinRating) / (aMaxRating - aMinRating) ).coerceIn(0f, 1f)

    val progressColour : Color = aSolidColor ?:
    if (aInvert) {
        when {
            aRating > aRatingBoundaries.fLowestBound -> CsFailure
            aRating > aRatingBoundaries.fLowBound -> Color(0xFFDE7D7D)
            aRating > aRatingBoundaries.fHighBound -> CsTextPrimary
            aRating > aRatingBoundaries.fHighestBound -> Color(0xFF86EAB6)
            else -> CsSuccess
        }
    }
    else
    {
        when {
            aRating < aRatingBoundaries.fLowestBound -> CsFailure
            aRating < aRatingBoundaries.fLowBound -> Color(0xFFDE7D7D)
            aRating < aRatingBoundaries.fHighBound -> CsTextPrimary
            aRating < aRatingBoundaries.fHighestBound -> Color(0xFF86EAB6)
            else -> CsSuccess
        }
    }



    Box(
        modifier = aModifier.size(aCircleSize),
        contentAlignment = Alignment.Center
    )
    {
        Canvas(modifier = Modifier.size(aCircleSize)) {
            drawCircle(
                color = Color(0xFF374151),
                style = Stroke(width = aStrokeWidth.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = progressColour,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                style = Stroke(width = aStrokeWidth.toPx(), cap = StrokeCap.Round)
            )
        }

        val formattedRating = String.format(Locale.US, "%.2f", aRating)
        val ratingText = if (aIsRating && aRating >= 0) "+$formattedRating"
        else {
            "${String.format(Locale.US, "%.0f", aRating)}$aTextDecoration"
        }

       Text(
            text = ratingText,
            color = progressColour,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
fun CsTeamView(
    aTeam :  List<MatchPlayerStatsModel>,
    aInspectPlayer : ( MatchPlayerStatsModel ) -> Unit
)
{
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = CsBackgroundSecondary,
                shape = RoundedCornerShape(8.dp)
            )
    )
    {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        CsBackgroundTertiary,
                        RoundedCornerShape(8.dp)
                    )
                    .padding(12.dp),
            )
            {
                Text(
                    text = "Player"
                )
                Spacer(Modifier.weight(1f))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                )
                {
                    Text(
                        text = "Kills"
                    )
                    Text(
                        text = "Deaths"
                    )
                    Text(
                        text = "K/D"
                    )
                    Text(
                        text = "DPR"
                    )
                }
            }
            aTeam.forEach { lPlayer ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start,
                    modifier = Modifier
                        .clickable(onClick = { aInspectPlayer(lPlayer) })
                        .fillMaxWidth()
                        .padding(12.dp),
                )
                {
                    Text(
                        text = lPlayer.fPlayerName
                    )
                    Spacer(Modifier.weight(1f))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(26.dp),
                    )
                    {
                        Text(
                            text = lPlayer.fTotalKills.toString()
                        )
                        Text(
                            text = lPlayer.fTotalDeaths.toString()
                        )
                        Text(
                            text = lPlayer.fKdRatio.toString()
                        )
                        Text(
                            text = lPlayer.fDpr.toString()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CsPlayerCard(
    aPlayerName: String,
    aPlacement : Placement,
    aTeam : Int,
    aLeetifyRating : Float
)
{
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .background(
                color = CsBackgroundSecondary,
                shape = RoundedCornerShape(8.dp)
            )
    ) {
        Column(
            horizontalAlignment = Alignment.Start
        )
        {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(
                        color = CsBackgroundSecondary,
                        shape = RoundedCornerShape(8.dp)
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Row(
                    modifier = Modifier.padding(start = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.icon_trophy),
                                colorFilter = ColorFilter.tint(
                                    when (aPlacement)
                                    {
                                        Placement.FIRST -> {
                                            CsTrophy_Gold
                                        }
                                        Placement.SECOND -> {
                                            CsTrophy_Silver
                                        }
                                        Placement.THIRD -> {
                                            CsTrophy_Bronze
                                        }
                                    }
                                ),
                                contentDescription = "Trophy Image",
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = when (aPlacement)
                                {
                                    Placement.FIRST -> {
                                        "1st"
                                    }
                                    Placement.SECOND -> {
                                        "2nd"
                                    }
                                    Placement.THIRD -> {
                                        "3rd"
                                    }
                                },
                                color = when (aPlacement)
                                {
                                    Placement.FIRST -> {
                                        CsTrophy_Gold
                                    }
                                    Placement.SECOND -> {
                                        CsTrophy_Silver
                                    }
                                    Placement.THIRD -> {
                                        CsTrophy_Bronze
                                    }
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = MaterialTheme.typography.labelLarge.fontSize
                            )
                        }
                        Text(
                            text = aPlayerName,
                            color = CsTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = MaterialTheme.typography.bodyLarge.fontSize
                        )
                    }
                }

                Image(
                    painter = painterResource(id = if(aTeam == 0) R.drawable.team_0 else R.drawable.team_1 ),
                    contentDescription = "Player Team Image",
                    contentScale = ContentScale.FillHeight,
                    alignment = Alignment.BottomCenter,
                    modifier = Modifier
                        .fillMaxHeight()
                        .wrapContentWidth()
                )
                Spacer(Modifier.weight(1f))
                LeetifyRatingCircle(
                    aModifier = Modifier
                        .padding(horizontal = 24.dp),
                    aRating = aLeetifyRating,
                )
            }
        }
    }
}