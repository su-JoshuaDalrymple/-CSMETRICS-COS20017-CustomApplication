package com.example.csmetrics.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.csmetrics.R
import com.example.csmetrics.ui.theme.CsFailure
import com.example.csmetrics.ui.theme.CsTextPrimary
import com.example.csmetrics.ui.theme.CsTextSecondary
import com.example.csmetrics.ui.viewmodels.CsHeaderViewModel
import com.example.csmetrics.ui.viewmodels.CsMatchHeaderViewModel


@Composable
fun CsProfileHeaderScreen( viewModel: CsHeaderViewModel )
{
    CsProfileHeader(
        aAvatarBitmap = viewModel.fAvatarBitmap,
        aPersonaName = viewModel.fPersonaName,
        aPremierRating = viewModel.fPremierRating,
        aPremierBadgeRes = viewModel.fPremierBadgeRes,
        aTextColor = viewModel.fPremierRatingColor,
        aCompetitiveBadgeRank = viewModel.fCompetitiveBadgeRank
    )
}

@Composable
fun CsProfileHeader(
    aAvatarBitmap : ImageBitmap? = null,
    aPersonaName : String,
    aPremierRating : String,
    aPremierBadgeRes : Int,
    aTextColor : Color,
    aCompetitiveBadgeRank : Int
)
{
    Box(
        modifier = Modifier
            .fillMaxWidth()
    )
    {
        Image(
            painter = painterResource(id = R.drawable.usr_background),
            contentDescription = "User Background",
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomCenter,
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 48.dp, start = 24.dp, end = 24.dp)
        )
        {
            if (aAvatarBitmap != null) {
                Image(
                    bitmap = aAvatarBitmap,
                    contentDescription = "User Profile Picture",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(128.dp)
                        .clip(CircleShape)
                )}
            else {
                Image(
                    painter = painterResource(id = R.drawable.usr_profile),
                    contentDescription = "Placeholder Profile Picture",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(128.dp)
                        .clip(CircleShape)
                        .clip(RoundedCornerShape(16.dp))
                )
            }
            Column(
                horizontalAlignment = Alignment.Start,
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 52.dp)
            ){
                Text(
                    text = aPersonaName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = CsTextPrimary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                )
                {
                    CsPremierRating(
                        aPremierRating,
                        aPremierBadgeRes,
                        aTextColor
                    )
                    Image(
                        painter = painterResource(aCompetitiveBadgeRank),
                        contentDescription = "User Rank Secondary",
                        modifier = Modifier.size(86.dp, 40.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CsPremierRating(
    aPremierRating: String,
    aPremierBadgeRes: Int,
    aTextColor: Color
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(86.dp, 40.dp)
    ) {
        Image(
            painter = painterResource(id = aPremierBadgeRes),
            contentDescription = "User Rank Main",
            modifier = Modifier.matchParentSize()
        )
        Text(
            text = aPremierRating,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = aTextColor,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

@Composable
fun CsMatchHeaderScreen(
    viewModel: CsMatchHeaderViewModel,
)
{
    CsMatchHeader(
        aMapBanner = viewModel.fMapBanner,
        aMapName = viewModel.fMapName,
        aMapBadge = viewModel.fMapBadge,
        aMatchScore = viewModel.fMatchScore,
        aMatchScoreColour = viewModel.fMatchScoreColour,
        aMatchDate = viewModel.fMatchDate,
        aIsSaved = viewModel.isSaved,
        aSaveMap = { viewModel.saveMatch() }
    )
}

@Composable
fun CsMatchHeader(
    modifier: Modifier = Modifier,
    aMapBanner: Int,
    aMapName: String,
    aMapBadge: Int,
    aMatchScore: String,
    aMatchScoreColour: Color,
    aMatchDate: String,
    aIsSaved : Boolean,
    aSaveMap: () -> Unit,
) {

    var isSaved by remember(aIsSaved) { mutableStateOf(aIsSaved) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        Image(
            painter = painterResource(aMapBanner),
            contentDescription = "$aMapName Banner",
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .blur(4.dp)
                .alpha(0.15f)
        )
        Column(
            verticalArrangement = Arrangement.Bottom,
            modifier = Modifier
                .fillMaxSize()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(top = 16.dp)
                    .wrapContentHeight()
            ) {
                Image(
                    painter = painterResource(aMapBadge),
                    contentDescription = "$aMapName Badge",
                    modifier = Modifier.size(96.dp)
                )
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = aMapName,
                        color = CsTextPrimary,
                        fontSize = MaterialTheme.typography.displayLarge.fontSize,
                    )
                    Text(
                        text = aMatchScore,
                        color = aMatchScoreColour,
                        fontWeight = FontWeight.Bold,
                        fontSize = MaterialTheme.typography.headlineLarge.fontSize,
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(start = 24.dp, end = 24.dp, bottom = 8.dp)
            ) {
                Image(
                    painter = painterResource(if (isSaved) R.drawable.icon_favourite_true else R.drawable.icon_favourite),
                    contentDescription = "Save Map",
                    colorFilter = ColorFilter.tint(if (isSaved) CsFailure else CsTextSecondary),
                    modifier = Modifier
                        .size(32.dp)
                        .clickable {
                            aSaveMap()
                        },
                )
                Text(
                    text = aMatchDate,
                    color = CsTextSecondary,
                    fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}