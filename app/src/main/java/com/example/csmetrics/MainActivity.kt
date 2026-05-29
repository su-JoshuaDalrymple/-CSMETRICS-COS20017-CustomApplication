package com.example.csmetrics

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.csmetrics.ui.AppNavigation
import com.example.csmetrics.ui.theme.CSMETRICSTheme
import com.example.csmetrics.ui.theme.CsBackgroundPrimary
import com.example.csmetrics.ui.viewmodels.UserSessionViewModel

class MainActivity : ComponentActivity() {
    private val fSessionViewModel: UserSessionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CSMETRICSTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CsBackgroundPrimary)
                )
                {
                    AppNavigation(
                        fSessionViewModel,
                    )
                }
            }
        }
    }
}