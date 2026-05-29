package com.example.csmetrics.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.csmetrics.R
import com.example.csmetrics.ui.theme.CsTextPrimary
import com.example.csmetrics.ui.theme.CsTextSecondary
import com.example.csmetrics.ui.theme.MapBanners
import com.example.csmetrics.ui.viewmodels.LoginViewModel
import com.example.csmetrics.ui.viewmodels.LoginViewState
import kotlinx.coroutines.delay

@Composable
fun LoginViewScreen( viewModel: LoginViewModel )
{
    val fLoginViewState by viewModel.fLoginViewState.collectAsState()
    BackgroundPan()
    when (val state = fLoginViewState) {
        is LoginViewState.LoginUser -> {
            when (state) {
                is LoginViewState.LoginUser.Login -> {
                    LoginView(
                        aUserInput = viewModel.fSteamID,
                        aUserChangedInput = viewModel::onSteamIDChanged,
                        aUserSubmitInput = { viewModel.submitSteamID() }
                    )
                }
                is LoginViewState.LoginUser.Switch -> {
                    LoginView(
                        aUserInput = viewModel.fSteamID,
                        aUserChangedInput = viewModel::onSteamIDChanged,
                        aUserSubmitInput = { viewModel.submitSteamID() },
                        aReturnable = true,
                        aReturnFunction = {
                            viewModel.fReturnFromLogin()
                        }
                    )
                }
            }
        }
        is LoginViewState.SwitchUser -> {
            SwitchUserView(
                fUserCount = viewModel.fUserCount,
                getUserBitmap = { aUserIndex ->
                    viewModel.getUserBitmap(aUserIndex)
                },
                getPersonaName = { aUserIndex ->
                    viewModel.getPersonaName(aUserIndex)
                },
                getProfileID = { aUserIndex ->
                    viewModel.getSteamID(aUserIndex)
                },
                selectNewUser = { lSwitchSteamID ->
                    viewModel.fAttemptLoginFromSavedUser(lSwitchSteamID)
                },
                addNewUser = {
                    viewModel.fAddNewUser()
                },
            )
        }
    }

}

@Composable
fun LoginView(
    aUserInput: String,
    aUserChangedInput: (String) -> Unit,
    aUserSubmitInput: () -> Unit,
    aReturnable: Boolean = false,
    aReturnFunction : () -> Unit = {}
)
{
    var fHelpSheetVisibility by remember { mutableStateOf(false) }
    Box(modifier = Modifier
        .fillMaxSize()
    )
    {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
        ) {
            Image(
                painter = painterResource(id = R.drawable.csmetrics),
                contentDescription = "CSMetrics Logo",
                modifier = Modifier
                    .size(width = 280.dp, height = 80.dp)
            )
            CsOutlinedInput(
                aValue = aUserInput,
                aValueChange = aUserChangedInput,
                aValueSubmit = aUserSubmitInput
            )
            Image(
                painter = painterResource(id = R.drawable.icon_leetify_badge),
                contentDescription = "Data Provided By Leetify",
                modifier = Modifier
                    .padding(top = 25.dp)
                    .size(width = 136.dp, height = 58.dp)
            )
        }
        if( !aReturnable ) CsInfo(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp),
            aCallback = { fHelpSheetVisibility = true },
            aTitle = "SteamID Help",
            aIconResId = R.drawable.icon_info,
            aIconContentDescription = "Information Icon"
        )
        else CsInfo(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp),
            aCallback = aReturnFunction,
            aTitle = "Return to User Switch",
            aIconResId = R.drawable.icon_left_arrow,
            aIconContentDescription = "Information Icon"
        )
        if(fHelpSheetVisibility)
            CsBottomSheet(
            modifier = Modifier,
            aTitle = stringResource(id = R.string.help_login_sheet_title),
            aDismissRequest = { fHelpSheetVisibility = false },
            aIconResId = R.drawable.icon_info,
            aIconContentDescription = "SteamID Help Icon",
            aContent = {
                Column(
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = stringResource(id = R.string.help_login_sheet_subtitle_A),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .padding(bottom = 8.dp)
                    )
                    Text(
                        text = stringResource(id = R.string.help_login_sheet_content_A),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CsTextSecondary
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = stringResource(id = R.string.help_login_sheet_subtitle_B),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .padding(bottom = 8.dp)
                    )
                    Text(
                        text = stringResource(id = R.string.help_login_sheet_content_B),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CsTextSecondary
                    )
                }
            },
        )
    }
}

@Composable
fun SwitchUserView(
    fUserCount : Int,
    getUserBitmap : (Int) -> ImageBitmap?,
    getPersonaName : (Int) -> String,
    getProfileID : (Int) -> String,
    selectNewUser : (String) -> Unit,
    addNewUser : () -> Unit
)
{
    Box(
        modifier = Modifier
            .fillMaxSize()
    )
    {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
        )
        {
            Image(
                painter = painterResource(id = R.drawable.csmetrics),
                contentDescription = "CSMetrics Logo",
                modifier = Modifier
                    .size(width = 280.dp, height = 80.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(384.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.05f to Color.Transparent,
                                0.25f to Color(0x66000000),
                                0.75f to Color(0x66000000),
                                0.95f to Color.Transparent
                            )
                        )
                    )
                    .border(
                        width = 2.dp,
                        brush = Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.02f to Color.Transparent,
                                0.22f to Color(0x80FFFFFF),
                                0.78f to Color(0x80FFFFFF),
                                0.98f to Color.Transparent
                            )
                        ),
                        shape = RectangleShape
                    )
            )
            {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                )
                {
                    items(fUserCount) { lProfileIndex ->
                        val user = getUserBitmap(lProfileIndex)
                        CsProfileContainer(
                            aAvatarBitmap = user,
                            aProfileName = getPersonaName(lProfileIndex),
                            aProfileID = getProfileID(lProfileIndex),
                            aOnClick = { aProfileID ->
                                selectNewUser(aProfileID)
                            },
                        )
                    }
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 48.dp, vertical = 16.dp)
                                .clickable(onClick = addNewUser)
                        )
                        {
                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(RoundedCornerShape(24.dp)),
                                contentAlignment = Alignment.Center
                            )
                            {
                                Image(
                                    painter = painterResource(id = R.drawable.usr_add),
                                    contentDescription = "User Profile Picture",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            Spacer(modifier = Modifier.width(32.dp))

                            Text(
                                text = "Add New Profile",
                                fontSize = MaterialTheme.typography.titleLarge.fontSize,
                                fontWeight = FontWeight.Bold,
                                color = CsTextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            Image(
                painter = painterResource(id = R.drawable.icon_leetify_badge),
                contentDescription = "Data Provided By Leetify",
                modifier = Modifier
                    .padding(top = 25.dp)
                    .size(width = 136.dp, height = 58.dp)
            )
        }
    }
}

@Composable
fun BackgroundPan(
    aMapBackgrounds: List<Int> = MapBanners.bannerResources
)
{
    if (aMapBackgrounds.isEmpty()) return
    var currentImageIndex by remember { mutableIntStateOf(0) }

    val infiniteTransition = rememberInfiniteTransition(label = "BackgroundPanTransition")
    val panOffset by infiniteTransition.animateFloat(
        initialValue = -0.5f,
        targetValue = 0.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 20000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PanOffset"
    )

    LaunchedEffect(aMapBackgrounds) {
        while (true) {
            delay(8000)
            currentImageIndex = (currentImageIndex + 1) % aMapBackgrounds.size
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .blur(8.dp)
    ) {
        Crossfade(
            targetState = currentImageIndex,
            animationSpec = tween(durationMillis = 2000),
            label = "BackgroundCrossfade"
        ) { targetIndex ->
            Image(
                painter = painterResource(id = aMapBackgrounds[targetIndex]),
                contentDescription = "Animated Background",
                contentScale = ContentScale.Crop,
                alignment = BiasAlignment(horizontalBias = panOffset, verticalBias = 0f),
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(.1f)
            )
        }
    }
}

@Composable
fun CsOutlinedInput(
    aValue: String,
    aValueChange: (String) -> Unit,
    aValueSubmit: () -> Unit
)
{
    val fKeyboardController = LocalSoftwareKeyboardController.current
    OutlinedTextField(
        value = aValue,
        onValueChange = aValueChange,
        label = { Text("SteamID") },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(
            onDone = {
                fKeyboardController?.hide()
                aValueSubmit()
            }
        )
    )
}