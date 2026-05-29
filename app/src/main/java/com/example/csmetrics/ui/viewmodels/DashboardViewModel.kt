package com.example.csmetrics.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.csmetrics.data.local.LeetifyProfileRootResponse
import com.example.csmetrics.data.remote.PlayerRatingModel
import com.example.csmetrics.ui.theme.PremierSkillGroupRating

class DashboardViewModel( aUserData : LeetifyProfileRootResponse ) : ViewModel() {
    val fUserRating = aUserData.fRating
    val fUserStats = aUserData.fStats

    val fLeetifyRating = aUserData.fRanks.fLeetifyRating

    var fComparisonIndex by mutableIntStateOf(0)
        private set

    init {
        fComparisonIndex = (aUserData.fRanks.fPremierRating / 5000).coerceAtMost(6)
    }

    val fComparisonStats: PlayerRatingModel
        get() = PremierSkillGroupRating[fComparisonIndex]

    fun updateComparison(lComparisonIndex: Int) {
        if (lComparisonIndex in PremierSkillGroupRating.indices) {
            fComparisonIndex = lComparisonIndex
        }
    }

    companion object {
        fun provideFactory(userData: LeetifyProfileRootResponse): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return DashboardViewModel(userData) as T
                }
            }
    }
}