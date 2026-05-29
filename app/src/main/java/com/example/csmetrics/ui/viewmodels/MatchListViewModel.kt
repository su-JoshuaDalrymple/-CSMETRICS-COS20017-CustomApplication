package com.example.csmetrics.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.csmetrics.data.local.LeetifyOverviewMatch


data class MatchFilterState (
    val matchSource: String? = null,
    val matchOutcome: String? = null,
    val mapNames: List<String> = emptyList(),
    val saved: Boolean = false
)
sealed interface MatchSorter
{
    object DateNewest : MatchSorter
    object DateOldest : MatchSorter
    object LeetifyRatingHighest : MatchSorter
    object HeadshotAccuracyHighest : MatchSorter
}

class MatchListViewModel(
    private val aRecentMatches : List<LeetifyOverviewMatch>,
    val aCallback: (String) -> Unit
) : ViewModel() {

    var fFilterState by mutableStateOf(MatchFilterState())
        private set
    var fCurrentSorter by mutableStateOf<MatchSorter>(MatchSorter.DateNewest)
        private set


    fun updatedSavedFilter(aNewState : Boolean) {
        fFilterState = fFilterState.copy(saved = aNewState)
    }

    fun updateSourceFilter(source: String?) {
        fFilterState = fFilterState.copy(matchSource = source)
    }

    fun updateOutcomeFilter(outcome: String?) {
        fFilterState = fFilterState.copy(matchOutcome = outcome)
    }

    fun clearFilters() {
        fFilterState = MatchFilterState()
    }

    fun updateSorter(newSorter: MatchSorter) {
        fCurrentSorter = newSorter
    }

    val fRecentMatches: List<LeetifyOverviewMatch>
        get() {
            val filteredList = aRecentMatches.filter { match ->
                val matchesSource = fFilterState.matchSource == null || match.fMatchSource == fFilterState.matchSource
                val matchesOutcome = fFilterState.matchOutcome == null || match.fMatchOutcome == fFilterState.matchOutcome
                val matchesSaved = !fFilterState.saved || match.fOverviewSaved
                matchesSource && matchesOutcome && matchesSaved
            }

            return when (fCurrentSorter) {
                is MatchSorter.DateNewest -> filteredList.sortedByDescending { it.fMatchDateTime }
                is MatchSorter.DateOldest -> filteredList.sortedBy { it.fMatchDateTime }
                is MatchSorter.LeetifyRatingHighest -> filteredList.sortedByDescending { it.fLeetifyRating }
                is MatchSorter.HeadshotAccuracyHighest -> filteredList.sortedBy { it.fHeadshotAccuracy }
            }
        }
}
