package com.example.csmetrics.ui.screens

import android.widget.Space
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.csmetrics.R
import com.example.csmetrics.data.remote.PlayerRatingModel
import com.example.csmetrics.data.remote.PlayerStatsModel
import com.example.csmetrics.ui.theme.CSMETRICSTheme
import com.example.csmetrics.ui.theme.CsBackgroundSecondary
import com.example.csmetrics.ui.theme.CsBackgroundTertiary
import com.example.csmetrics.ui.theme.CsPrem_Blue
import com.example.csmetrics.ui.theme.CsPrem_Gold
import com.example.csmetrics.ui.theme.CsPrem_Gray
import com.example.csmetrics.ui.theme.CsPrem_LtBlue
import com.example.csmetrics.ui.theme.CsPrem_Pink
import com.example.csmetrics.ui.theme.CsPrem_Purple
import com.example.csmetrics.ui.theme.CsPrem_Red
import com.example.csmetrics.ui.theme.CsTextPrimary
import com.example.csmetrics.ui.viewmodels.DashboardViewModel
import java.util.Locale

@Composable
fun DashboardViewScreen(
    aModifier: Modifier,
    aViewModel : DashboardViewModel
)
{
    Box(
        modifier = aModifier
    )
    {
        DashboardView(
            aUserRating = aViewModel.fUserRating,
            aUserStats = aViewModel.fUserStats,
            aComparisonData = aViewModel.fComparisonStats,
            aCurrentComparisonIndex = aViewModel.fComparisonIndex,
            updateComparisonData = { lNewComparison ->
                aViewModel.updateComparison(lNewComparison)
            }
        )
    }
}


@Composable
fun DashboardView(
    aUserStats : PlayerStatsModel,
    aUserRating : PlayerRatingModel,
    aComparisonData: PlayerRatingModel,
    aCurrentComparisonIndex: Int,
    updateComparisonData: (Int) -> Unit
)
{
    var fShowComparisons by remember{ mutableStateOf(false) }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp)

    ) {
        Box(
            modifier = Modifier
                .padding(vertical = 8.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(CsBackgroundSecondary)
                .fillMaxWidth()
        )
        {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CsBackgroundSecondary, shape = RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LeetifyRatingCircle(
                        aRating = aUserRating.fctRating.toFloat() * 100,
                        aCircleSize = 72.dp,
                        aStrokeWidth = 6.dp,
                        aMinRating = -6f,
                        aMaxRating = 6f,
                        aSolidColor = Color(0xFF718FD9)

                    )
                    Text(
                        text = "CT RATING",
                        fontSize = MaterialTheme.typography.labelLarge.fontSize,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LeetifyRatingCircle(
                        aRating = aUserRating.ftRating.toFloat() * 100,
                        aCircleSize = 72.dp,
                        aStrokeWidth = 6.dp,
                        aMinRating = -6f,
                        aMaxRating = 6f,
                        aSolidColor = Color(0xFFDE9B35)
                    )
                    Text(
                        text = "T RATING",
                        fontSize = MaterialTheme.typography.labelLarge.fontSize,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LeetifyRatingCircle(
                        aRating = ( ( aUserRating.ftRating + aUserRating.fctRating.toFloat() ) /2 ).toFloat() * 100,
                        aCircleSize = 144.dp,
                        aStrokeWidth = 12.dp,
                        aMinRating = -6f,
                        aMaxRating = 6f,
                        aRatingBoundaries = RatingBoundaries(
                            fLowestBound = -2f,
                            fLowBound = -1f,
                            fHighBound = 1f,
                            fHighestBound = 2f
                        )
                    )
                    Text(
                        text = "LEETIFY RATING",
                        fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .padding(vertical = 8.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(CsBackgroundSecondary)
                .fillMaxWidth()
        )
        {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CsBackgroundSecondary, shape = RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LeetifyRatingCircle(
                        aRating = aUserStats.fHeadshotAccuracy.toFloat(),
                        aCircleSize = 72.dp,
                        aStrokeWidth = 6.dp,
                        aIsRating = false,
                        aMinRating = 0f,
                        aMaxRating = 100f,
                        aTextDecoration = "%",
                        aRatingBoundaries = RatingBoundaries(
                            fLowestBound = 8f,
                            fLowBound = 16f,
                            fHighBound = 23f,
                            fHighestBound = 32f
                        )
                    )
                    Text(
                        text = "HEADSHOT\nACCURACY",
                        fontSize = MaterialTheme.typography.labelLarge.fontSize,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LeetifyRatingCircle(
                        aRating = aUserStats.fReactionTime.toFloat(),
                        aInvert = true,
                        aCircleSize = 72.dp,
                        aStrokeWidth = 6.dp,
                        aIsRating = false,
                        aMinRating = 0f,
                        aMaxRating = 1000f,
                        aTextDecoration = "ms",
                        aRatingBoundaries = RatingBoundaries(
                            fLowestBound = 700f,
                            fLowBound = 650f,
                            fHighBound = 450f,
                            fHighestBound = 400f
                        )
                    )
                    Text(
                        text = "TIME TO\nDAMAGE",
                        fontSize = MaterialTheme.typography.labelLarge.fontSize,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LeetifyRatingCircle(
                        aRating = aUserStats.fPreAim.toFloat(),
                        aCircleSize = 72.dp,
                        aStrokeWidth = 6.dp,
                        aInvert = true,
                        aIsRating = false,
                        aMinRating = 0f,
                        aMaxRating = 30f,
                        aTextDecoration = "°",
                        aRatingBoundaries = RatingBoundaries(
                            fLowestBound = 18f,
                            fLowBound = 12f,
                            fHighBound = 8f,
                            fHighestBound = 6f
                        )
                    )
                    Text(
                        text = "CROSSHAIR\nPLACEMENT",
                        fontSize = MaterialTheme.typography.labelLarge.fontSize,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .padding(vertical = 8.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(CsBackgroundSecondary)
                .fillMaxWidth()
        )
        {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)

            ) {
                Text(
                    text = "Your Performance Metrics",
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .size(256.dp)
                )
                {
                    ShowRadar(
                        player = aUserRating,
                        comparison = aComparisonData
                    )
                }
                Button(
                    modifier = Modifier
                        .padding(12.dp),
                    onClick = { fShowComparisons = true },
                    shape = RoundedCornerShape(50),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CsBackgroundTertiary,
                        contentColor = CsTextPrimary,
                    )
                ) {
                    PremierShortIcon(
                        when (aCurrentComparisonIndex.coerceIn(0, 6)) {
                            0 -> R.drawable.prems_0
                            1 -> R.drawable.prems_1
                            2 -> R.drawable.prems_2
                            3 -> R.drawable.prems_3
                            4 -> R.drawable.prems_4
                            5 -> R.drawable.prems_5
                            6 -> R.drawable.prems_6
                            else -> R.drawable.prems_0
                        }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "COMPARE",
                        fontWeight = FontWeight.Bold,
                        fontSize = MaterialTheme.typography.labelLarge.fontSize
                    )
                }
            }
        }
    }
    if(fShowComparisons) CsBottomSheet(
        aTitle = "COMPARE TO:",

        aDismissRequest = { fShowComparisons = false },
        aIconResId = R.drawable.icon_settings,
        aIconContentDescription = "Setting Icon"
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
            modifier = Modifier
                .padding(horizontal = 48.dp, vertical = 24.dp)
                .fillMaxWidth()
        ) {
            PremierFilterButton(
                "30,000+",
                R.drawable.prems_6,
                CsPrem_Gold
            ) {
                updateComparisonData(6)
                fShowComparisons = false
            }
            PremierFilterButton(
                "25,000 - 29,999",
                R.drawable.prems_5,
                CsPrem_Red
            ) {
                updateComparisonData(5)
                fShowComparisons = false
            }
            PremierFilterButton(
                "20,000 - 24,999",
                R.drawable.prems_4,
                CsPrem_Pink
            ) {
                updateComparisonData(4)
                fShowComparisons = false
            }
            PremierFilterButton(
                "15,000 - 19,999",
                R.drawable.prems_3,
                CsPrem_Purple
            ) {
                updateComparisonData(3)
                fShowComparisons = false
            }
            PremierFilterButton(
                "10,000 - 14,999",
                R.drawable.prems_2,
                CsPrem_Blue
            ) {
                updateComparisonData(2)
                fShowComparisons = false
            }
            PremierFilterButton(
                "5,000 - 9,999",
                R.drawable.prems_1,
                CsPrem_LtBlue
            ) {
                updateComparisonData(1)
                fShowComparisons = false
            }
            PremierFilterButton(
                "0 - 4,999",
                R.drawable.prems_0,
                CsPrem_Gray
            ) {
                updateComparisonData(0)
                fShowComparisons = false
            }
        }
    }
}

@Composable
fun PremierShortIcon(
    aIconRes : Int
)
{
    Image(
        painter = painterResource(aIconRes),
        contentDescription = "Premier Rank",
        modifier = Modifier
            .size(18.dp)
    )
}

@Composable
fun PremierFilterButton(
    aText : String,
    aIconRes : Int,
    aTextColour: Color,
    aCallback: () -> Unit
)
{
    Button(
        modifier = Modifier
            .padding(4.dp),
        onClick = aCallback,
        shape = RoundedCornerShape(50),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = CsBackgroundTertiary,
            contentColor = CsTextPrimary,
        )
    ) {
        Row(
            modifier = Modifier
                .width(128.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        )
        {
            PremierShortIcon(aIconRes)
            Text(
                modifier = Modifier.weight(1f),
                text = aText,
                fontWeight = FontWeight.Bold,
                fontSize = MaterialTheme.typography.labelLarge.fontSize,
                color = aTextColour,
                textAlign = TextAlign.Center
            )
        }
    }
}