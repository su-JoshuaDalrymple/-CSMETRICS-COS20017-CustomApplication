package com.example.csmetrics.ui.screens

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.csmetrics.R
import com.example.csmetrics.ui.Routes
import com.example.csmetrics.ui.theme.CsBackgroundSecondary
import com.example.csmetrics.ui.theme.CsFailure
import com.example.csmetrics.ui.theme.CsTextPrimary
import com.example.csmetrics.ui.theme.CsTextSecondary


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CsBottomSheet(
    modifier: Modifier = Modifier,
    aTitle: String,
    aDismissRequest: () -> Unit,
    aIconResId: Int? = null,
    aIconContentDescription: String? = null,
    aContent: @Composable ColumnScope.() -> Unit
) {
    val fSheetState = rememberModalBottomSheetState()
    ModalBottomSheet(
        onDismissRequest = aDismissRequest,
        sheetState = fSheetState,
        containerColor = CsBackgroundSecondary,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 32.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (aIconResId != null) {
                    Image(
                        painter = painterResource(id = aIconResId),
                        contentDescription = aIconContentDescription,
                        modifier = Modifier.size(32.dp),
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Text(
                    text = aTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            aContent()
        }
    }
}

@Composable
fun CsInfo(
    modifier: Modifier = Modifier,
    aCallback: () -> Unit,
    aTitle: String,
    aIconResId: Int = R.drawable.icon_info,
    aIconContentDescription: String? = "Information",
) {
    Box(
        modifier = modifier
            .clickable(onClick = aCallback),
    )
    {
        Row (
            verticalAlignment = Alignment.CenterVertically
        )
        {
            Image(
                painter = painterResource(id = aIconResId),
                contentDescription = aIconContentDescription,
                modifier = Modifier
                    .size(width = 48.dp, height = 48.dp)
            )
            Text(
                text = aTitle,
                modifier = Modifier
                    .padding(start = 8.dp),
                fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                color = CsTextSecondary
            )
        }
    }
}

@Composable
fun CsProfileContainer(
    aAvatarBitmap : ImageBitmap?,
    aProfileName : String,
    aProfileID : String,
    aOnClick : (String) -> Unit
)
{
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 48.dp, vertical = 16.dp)
            .clickable(
                onClick = { aOnClick(aProfileID) }
            )
    )
    {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        )
        {
            if (aAvatarBitmap != null)
            {
                Image(
                    bitmap = aAvatarBitmap,
                    contentDescription = "User Profile Picture",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else
            {
                Image(
                    painter = painterResource(id = R.drawable.usr_profile),
                    contentDescription = "User Profile Picture",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(modifier = Modifier.width(32.dp))

        Text(
            text = aProfileName,
            fontSize = MaterialTheme.typography.titleLarge.fontSize,
            fontWeight = FontWeight.Bold,
            color = CsTextPrimary,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun CsAlertDialog(
    modifier: Modifier = Modifier,
    aTitle: String,
    aContent: String,
    aConfirm: () -> Unit,
    aTitleColor: Color = MaterialTheme.colorScheme.onBackground,
    aIconResId: Int? = null,
    aIconContentDescription: String? = null,
    aConfirmButtonText: String = "OK",
    aDismissRequest: (() -> Unit)? = null,
    aDismissButtonText: String? = null
) {
    AlertDialog(
        onDismissRequest = { aDismissRequest?.invoke() ?: aConfirm() },
        modifier = modifier,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (aIconResId != null) {
                    Image(
                        painter = painterResource(id = aIconResId),
                        contentDescription = aIconContentDescription,
                        modifier = Modifier.size(32.dp),
                        colorFilter = ColorFilter.tint(aTitleColor)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Text(
                    text = aTitle,
                    color = aTitleColor
                )
            }
        },
        text = {
            Text(text = aContent)
        },
        confirmButton = {
            TextButton(onClick = aConfirm) {
                Text(text = aConfirmButtonText, color = MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = {
            if (aDismissRequest != null && aDismissButtonText != null) {
                TextButton(onClick = aDismissRequest) {
                    Text(text = aDismissButtonText, color = CsTextSecondary)
                }
            }
        },
        containerColor = CsBackgroundSecondary,
        titleContentColor = MaterialTheme.colorScheme.onBackground,
        textContentColor = CsTextSecondary
    )
}



@Composable
fun CsNavigationBar(
    aDashboardClick: () -> Unit,
    aMatchHistoryClick: () -> Unit,
    aSettingsClick: () -> Unit,
    aSwitchUserClick: () -> Unit,
)
{
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
            .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
            .background(CsBackgroundSecondary)
    )
    {
        Row(
            modifier = Modifier
                .fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        )
        {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Image(
                painter = painterResource(R.drawable.icon_dashboard),
                contentDescription = "Home",
                modifier = Modifier
                    .size(48.dp)
                    .clickable(onClick = aDashboardClick),
                )
                Text(
                    text = "Dashboard",
                    fontSize = MaterialTheme.typography.labelLarge.fontSize,
                    color = CsTextPrimary
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Image(
                painter = painterResource(R.drawable.icon_history),
                contentDescription = "Match History",
                modifier = Modifier
                    .size(48.dp)
                    .clickable(onClick = aMatchHistoryClick),
            )
                Text(
                    text = "Match History",
                    fontSize = MaterialTheme.typography.labelLarge.fontSize,
                    color = CsTextPrimary
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Image(
                painter = painterResource(R.drawable.icon_settings),
                contentDescription = "Application Settings",
                modifier = Modifier
                    .size(48.dp)
                    .clickable(onClick = aSettingsClick),
            )
                Text(
                    text = "Settings",
                    fontSize = MaterialTheme.typography.labelLarge.fontSize,
                    color = CsTextPrimary
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Image(
                painter = painterResource(R.drawable.icon_switchuser),
                contentDescription = "Switch Users",
                modifier = Modifier
                    .size(48.dp)
                    .clickable(onClick = aSwitchUserClick),
                )
                Text(
                    text = "Switch user",
                    fontSize = MaterialTheme.typography.labelLarge.fontSize,
                    color = CsTextPrimary
                )

            }
                                                        }
    }
}

@Composable
fun CsLoadingScreen() {
    var animatedTarget by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        animatedTarget = 1f
    }

    val lAlpha by animateFloatAsState(
        targetValue = animatedTarget,
        animationSpec = tween(durationMillis = 300, easing = LinearOutSlowInEasing),
        label = "LoadingScreenFade"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(lAlpha)
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {},
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = CsFailure
        )
    }
}

@Composable
fun CsScaffold(
    aCurrentRoute : String,
    aNavigationController : NavHostController,
    aOnSwitchUserClick: () -> Unit,
    aTopBar: @Composable () -> Unit = {},
    aContent: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = aTopBar,
        bottomBar = {
            CsNavigationBar(
                aDashboardClick = {
                    if (aCurrentRoute != Routes.DASHBOARD) {
                        aNavigationController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.DASHBOARD) { inclusive = false }
                        }
                    }
                },
                aMatchHistoryClick = {
                    if (aCurrentRoute != Routes.MATCHLIST) {
                        aNavigationController.navigate(Routes.MATCHLIST)
                    }
                },
                aSettingsClick = {
                    if (aCurrentRoute != Routes.SETTINGS) {
                        aNavigationController.navigate(Routes.SETTINGS)
                    }
                },
                aSwitchUserClick = {
                    aOnSwitchUserClick()
                    aNavigationController.navigate(Routes.SWITCHUSER)
                }
            )
        },
        content = aContent
    )
}
