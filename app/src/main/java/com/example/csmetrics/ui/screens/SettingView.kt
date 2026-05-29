package com.example.csmetrics.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.unit.dp
import com.example.csmetrics.R
import com.example.csmetrics.ui.theme.CsBackgroundPrimary
import com.example.csmetrics.ui.theme.CsBackgroundSecondary
import com.example.csmetrics.ui.theme.CsFailure
import com.example.csmetrics.ui.theme.CsTextPrimary
import com.example.csmetrics.ui.theme.CsTextSecondary
import com.example.csmetrics.ui.viewmodels.SettingsViewModel


@Composable
fun SettingViewScreen(
    viewModel : SettingsViewModel,
    modifier: Modifier = Modifier
)
{
    SettingView(
        modifier = modifier,
        fDatabaseSize = viewModel.fDatabaseSize,
        fPersonaName = viewModel.fUserPersonaName,
        fSteamID = viewModel.fSteamID,
        fNotifications = viewModel.fNotifications,
        fNotificationCallback = { lNewState ->
            viewModel.onNotificationToggled(lNewState)
        },
        fRemoveUser = { lSteamID ->
            viewModel.aDeleteUser(lSteamID)
        },
        fClearCache = viewModel.aClearCache
    )
}
@Composable
fun SettingView(
    modifier: Modifier = Modifier,
    fDatabaseSize : String,
    fPersonaName : String,
    fSteamID : String,
    fNotifications : Boolean,
    fNotificationCallback : (Boolean) -> Unit,
    fRemoveUser : (String) -> Unit,
    fClearCache : () -> Unit
)
{
    var fAboutSheetVisibility by remember { mutableStateOf(false) }
    var fConfirmationDeleteUserRequest by remember { mutableStateOf(false) }
    var fConfirmationDeleteCacheRequest by remember { mutableStateOf(false) }

    Box (
        modifier = modifier.fillMaxSize()
    )
    {
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Top,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 48.dp)
        )
        {
            Text(
                text = "Settings",
                fontWeight = FontWeight.Bold,
                fontSize = MaterialTheme.typography.titleLarge.fontSize
            )
            Text(
                text = "Account",
                fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                color = CsTextSecondary
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CsBackgroundSecondary)
                    .padding(12.dp)
            )
            {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                )
                {
                    Image(
                        painter = painterResource(id = R.drawable.icon_user),
                        contentDescription = "User Profile",
                        modifier = Modifier
                            .size(48.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Column(
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy((-6).dp)
                    ) {
                        Text(
                            text = "User Profile",
                            fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                            color = CsTextPrimary
                        )
                        Text(
                            text = fPersonaName,
                            fontSize = MaterialTheme.typography.labelLarge.fontSize,
                            color = CsTextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))


                    OutlinedButton(
                        onClick = {
                            fConfirmationDeleteUserRequest = true
                        },
                        modifier = Modifier,
                        shape = CircleShape,
                        border = BorderStroke(width = 2.dp, color = CsFailure),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.Transparent
                        ),
                        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 24.dp)
                    ) {
                        Text(
                            text = "Remove",
                            color = CsFailure,
                            fontSize = MaterialTheme.typography.bodyLarge.fontSize
                        )
                    }
                }

            }
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Performance And Privacy",
                fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                color = CsTextSecondary
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CsBackgroundSecondary)
                    .padding(12.dp)
            )
            {
                Column()
                {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start,
                        modifier = Modifier
                            .fillMaxWidth()
                    )
                    {
                        Image(
                            painter = painterResource(id = R.drawable.icon_database),
                            contentDescription = "Database Icon",
                            modifier = Modifier
                                .size(48.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(
                            horizontalAlignment = Alignment.Start,
                            verticalArrangement = Arrangement.spacedBy((-6).dp)
                        ) {
                            Text(
                                text = "Cache",
                                fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                                color = CsTextPrimary
                            )
                            Text(
                                text = "Storage Used: $fDatabaseSize",
                                fontSize = MaterialTheme.typography.labelLarge.fontSize,
                                color = CsTextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        OutlinedButton(
                            onClick = {
                                fConfirmationDeleteCacheRequest = true
                            },
                            modifier = Modifier,
                            shape = CircleShape,
                            border = BorderStroke(width = 2.dp, color = CsFailure),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.Transparent
                            ),
                            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 24.dp)
                        ) {
                            Text(
                                text = "Clear",
                                color = CsFailure,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start,
                        modifier = Modifier
                            .fillMaxWidth()
                    )
                    {
                        Image(
                            painter = painterResource(id = R.drawable.icon_notifications),
                            contentDescription = "Notifications Icon",
                            modifier = Modifier
                                .size(48.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Notifications",
                            fontSize = MaterialTheme.typography.bodyLarge.fontSize,
                            color = CsTextPrimary
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        Switch(
                            checked = fNotifications,
                            onCheckedChange = { lNewState ->
                                fNotificationCallback(lNewState)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = CsTextPrimary,
                                checkedTrackColor = CsFailure,
                                checkedBorderColor = Color.Transparent,

                                uncheckedThumbColor = CsTextPrimary,
                                uncheckedTrackColor = CsBackgroundPrimary,
                                uncheckedBorderColor = Color.Transparent
                            ),
                        )
                    }
                }

            }
        }
        CsInfo(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp),
            aCallback = { fAboutSheetVisibility = true },
            aTitle = "About CSMETRICS",
            aIconResId = R.drawable.icon_info,
            aIconContentDescription = "Information Icon"
        )
        if(fAboutSheetVisibility) CsBottomSheet(
            aTitle = "Hello!",
            aDismissRequest = { fAboutSheetVisibility = false },
            aContent = {
                Text(
                    text = "Hello Again!"
                )
            },
        )
        if(fConfirmationDeleteUserRequest)
        {
            CsAlertDialog(
                aTitle = "Delete $fPersonaName?",
                aContent = "Are you really Sure you want to delete this user and all of their saved Data?",
                aConfirm = {
                    fRemoveUser(fSteamID)
                    fConfirmationDeleteUserRequest = false

               },
                aTitleColor = CsFailure,
                aIconResId = R.drawable.icon_user,
                aIconContentDescription = "User Icon",
                aConfirmButtonText = "Yes",
                aDismissRequest = {
                    fConfirmationDeleteUserRequest = false
                },
                aDismissButtonText = "No!"
            )
        }
        if(fConfirmationDeleteCacheRequest)
        {
            CsAlertDialog(
                aTitle = "Delete Cache?",
                aContent = "Are you sure you want to delete all of the unsaved matches from the Cache? \nSome Matches may not be recoverable!",
                aConfirm = {
                    fClearCache()
                    fConfirmationDeleteCacheRequest = false
                },
                aTitleColor = CsFailure,
                aIconResId = R.drawable.icon_database,
                aIconContentDescription = "User Icon",
                aConfirmButtonText = "Yes",
                aDismissRequest = {
                    fConfirmationDeleteCacheRequest = false
                },
                aDismissButtonText = "No!"
            )
        }
    }
}
