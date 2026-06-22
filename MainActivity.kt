package com.example.a209604_azamuddin_drrimaniza_project2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Obtain repository from Application
            val repository = (application as OnTheGoApplication).repository

            val appViewModel: AppViewModel = viewModel(
                factory = AppViewModelFactory(repository)
            )
            val systemTheme = isSystemInDarkTheme()

            LaunchedEffect(systemTheme) {
                appViewModel.isDarkMode = systemTheme
            }

            MaterialTheme(
                colorScheme = if (appViewModel.isDarkMode) darkColorScheme() else lightColorScheme()
            ) {
                AppNavigation(viewModel = appViewModel)
            }
        }
    }
}
