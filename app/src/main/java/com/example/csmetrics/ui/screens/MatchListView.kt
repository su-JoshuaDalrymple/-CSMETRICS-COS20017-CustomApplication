package com.example.csmetrics.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.csmetrics.R
import com.example.csmetrics.data.local.LeetifyOverviewMatch
import com.example.csmetrics.ui.theme.CsBackgroundSecondary
import com.example.csmetrics.ui.theme.CsFailure
import com.example.csmetrics.ui.theme.CsSuccess
import com.example.csmetrics.ui.theme.CsTextPrimary
import com.example.csmetrics.ui.theme.CsTextSecondary
import com.example.csmetrics.ui.theme.getMapBadge
import com.example.csmetrics.ui.viewmodels.MatchFilterState
import com.example.csmetrics.ui.viewmodels.MatchListViewModel
import com.example.csmetrics.ui.viewmodels.MatchSorter

@Composable
fun MatchListViewScreen(
    viewModel : MatchListViewModel,
    modifier: Modifier = Modifier
)
{
    MatchListView(
        modifier = modifier,
        aOpenDetailedMatch = { lMatchID -> viewModel.aCallback(lMatchID) },
        aRecentMatchHistory = viewModel.fRecentMatches,
        fFilterState = viewModel.fFilterState,
        fCurrentSorter = viewModel.fCurrentSorter,
        aMatchSorting = { lNewSorter -> viewModel.updateSorter(lNewSorter) },
        aMatchSourceFilter = { lMatchSource -> viewModel.updateSourceFilter(lMatchSource) },
        aMatchOutcomeFilter = { lMatchOutcome -> viewModel.updateOutcomeFilter(lMatchOutcome) },
        aClearFilters = { viewModel.clearFilters() },
        aSavedFilter = { lSaved -> viewModel.updatedSavedFilter(lSaved) }
    )
}

@Composable
fun MatchListView(
    modifier: Modifier = Modifier,
    aOpenDetailedMatch : (String) -> Unit,
    aRecentMatchHistory: List<LeetifyOverviewMatch>,
    fFilterState: MatchFilterState,
    fCurrentSorter: MatchSorter,
    aMatchSorting : (MatchSorter) -> Unit,
    aMatchSourceFilter : (String?) -> Unit,
    aMatchOutcomeFilter : (String?) -> Unit,
    aSavedFilter : (Boolean) -> Unit,
    aClearFilters: () -> Unit
)
{
    val listState = rememberLazyListState()
    var fDisplayFilters by remember { mutableStateOf(false) }
    var fDisplaySorters by remember { mutableStateOf(false) }
    var isScrollingUp by remember { mutableStateOf(true) }

    LaunchedEffect(listState) {
        var lPreviousIndex = 0
        var lPreviousOffset = 0

        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
            .collect { (lCurrentIndex, lCurrentOffset) ->
                isScrollingUp = if (lCurrentIndex != lPreviousIndex)
                {
                    lCurrentIndex < lPreviousIndex
                }
                else
                {
                    lCurrentOffset < lPreviousOffset
                }
                lPreviousIndex = lCurrentIndex
                lPreviousOffset = lCurrentOffset
            }
    }

    val fListSettingsVisibility by remember {
        derivedStateOf {
            val isAtTop = listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
            isAtTop || isScrollingUp
        }
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 8.dp)
    )
    {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Spacer(
                    modifier = Modifier
                        .height(72.dp)
                )
            }
            items(aRecentMatchHistory.size) { lItemIndex ->
                val lMatch = aRecentMatchHistory[lItemIndex]
                val lMapBadgeResId = getMapBadge(lMatch.fMapName)
                val lOutcome = when (lMatch.fMatchOutcome) {
                    "loss" -> CsFailure
                    "win" -> CsSuccess
                    else -> CsTextSecondary
                }

                MatchListItem(
                    "${lMatch.fMatchScore[0]}:${lMatch.fMatchScore[1]}",
                    lMatch.fMapName,
                    lMatch.fMatchDateTime.split("T", ignoreCase = true, limit = 2).first(),
                    lMapBadgeResId,
                    lOutcome,
                    {
                        aOpenDetailedMatch( lMatch.fMatchID )
                    }
                )
            }
        }

        AnimatedVisibility(
            visible = fListSettingsVisibility,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            )
            {
                Button(
                    modifier = Modifier
                        .border(
                            width = 2.dp,
                            brush = SolidColor(CsFailure),
                            shape = RoundedCornerShape(50)
                        ),
                    onClick = { fDisplaySorters = true },
                    shape = RoundedCornerShape(50),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CsBackgroundSecondary.copy(alpha = .6f),
                        contentColor = CsFailure,
                    )
                ) {
                    Text(
                        text = "SORT BY",
                        fontWeight = FontWeight.Bold,
                        fontSize = MaterialTheme.typography.labelLarge.fontSize
                    )
                }
                Button(
                    modifier = Modifier
                        .border(
                            width = 2.dp,
                            brush = SolidColor(CsFailure),
                            shape = RoundedCornerShape(50)
                        ),
                    onClick = { fDisplayFilters = true },
                    shape = RoundedCornerShape(50),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CsBackgroundSecondary.copy(alpha = .6f),
                        contentColor = CsFailure,
                    )
                ) {
                    Text(
                        text = "FILTERS",
                        fontWeight = FontWeight.Bold,
                        fontSize = MaterialTheme.typography.labelLarge.fontSize
                    )
                }
            }
        }
    }
    if (fDisplaySorters) {
        CsBottomSheet(
            aTitle = "Sort By",
            aDismissRequest = { fDisplaySorters = false },
            aIconResId = R.drawable.icon_settings,
            aIconContentDescription = "Sorter Icon"
        ) {
            LazyColumn(modifier = Modifier.padding(16.dp)) {
                val sorters = listOf(
                    "Newest Date" to MatchSorter.DateNewest,
                    "Oldest Date" to MatchSorter.DateOldest,
                    "Highest Leetify Rating" to MatchSorter.LeetifyRatingHighest,
                    "Highest Headshot Accuracy" to MatchSorter.HeadshotAccuracyHighest
                )

                items(sorters.size) { index ->
                    val (label, sorter) = sorters[index]
                    val isSelected = fCurrentSorter == sorter
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                aMatchSorting(sorter)
                                fDisplaySorters = false
                            }
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = label, color = if (isSelected) CsFailure else CsTextPrimary)
                        if (isSelected) Text("✓", color = CsFailure)
                    }
                }
            }
        }}
    if (fDisplayFilters) {
        CsBottomSheet(
            aTitle = "Filters",
            aDismissRequest = { fDisplayFilters = false },
            aIconResId = R.drawable.icon_settings,
            aIconContentDescription = "Filter Icon"
        ) {
            LazyColumn(
                modifier = Modifier
                    .padding(16.dp)
            )
            {
                item {
                    Text(
                        text = "Outcomes",
                        color = CsTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    )
                    {
                        listOf("win", "loss", "tie").forEach { outcome ->
                            val isSelected = fFilterState.matchOutcome == outcome
                            Button(
                                onClick = { aMatchOutcomeFilter(if (isSelected) null else outcome) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) CsFailure else CsBackgroundSecondary
                                )
                            ) {
                                Text(
                                    outcome.uppercase(),
                                    color = CsTextPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Match Source",
                        color = CsTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    )
                    {
                        listOf("faceit", "hltv", "matchmaking").forEach { source ->
                            val isSelected = fFilterState.matchSource == source
                            Button(
                                onClick = { aMatchSourceFilter(if (isSelected) null else source) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) CsFailure else CsBackgroundSecondary
                                )
                            ) {
                                Text(
                                    source.uppercase(),
                                    color = CsTextPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
                item {
                    Text(text = "Status & Actions", color = CsTextPrimary, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val isSelected = fFilterState.saved
                        Button(
                            modifier = Modifier.weight(1f),
                            onClick = { aSavedFilter(!isSelected) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) CsFailure else CsBackgroundSecondary
                            )
                        ) {
                            Text("SAVED MATCHES", color = CsTextPrimary, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            modifier = Modifier
                                .weight(1f)
                                .border(2.dp, SolidColor(CsFailure), RoundedCornerShape(50)),
                            onClick = {
                                aClearFilters()
                            },
                            shape = RoundedCornerShape(50),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CsBackgroundSecondary.copy(alpha = .6f),
                                contentColor = CsFailure,
                            )
                        )
                        {
                        Text(
                            text = "CLEAR ALL",
                            color = CsTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = MaterialTheme.typography.labelLarge.fontSize
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
fun MatchListItem(
    aMatchScore: String,
    aMapName: String,
    aMapDate: String,
    aMapBadge: Int,
    aOutcome: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CsBackgroundSecondary)
            .clickable(onClick = onClick),
    )
    {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        )
        {
            Box(
                modifier = Modifier
                    .width(12.dp)
                    .height(84.dp)
                    .background(aOutcome)
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(84.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround,
            ) {
                Image(
                    painter = painterResource(id = aMapBadge),
                    contentDescription = "Map: $aMapName Badge",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(64.dp)
                )
                Text(
                    text = aMatchScore,
                    color = CsTextPrimary,
                    fontSize = MaterialTheme.typography.titleLarge.fontSize,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = aMapDate,
                    color = CsTextSecondary,
                    fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                )
            }
        }
    }
}


