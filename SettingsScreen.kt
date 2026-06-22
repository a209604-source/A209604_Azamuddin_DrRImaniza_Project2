package com.example.a209604_azamuddin_drrimaniza_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun SettingsScreen(navController: NavController, viewModel: AppViewModel) {
    val isDarkMode = viewModel.isDarkMode
    val rapidBlue = if (isDarkMode) Color(0xFF9FA8DA) else Color(0xFF2E3192)
    val textColor = if (isDarkMode) Color.White else Color.Black
    val bgColor = if (isDarkMode) Color(0xFF1E1E1E) else Color(0xFFF5F5F5)
    val cardBg = if (isDarkMode) Color(0xFF2C2C2C) else Color.White

    Scaffold(
        containerColor = bgColor,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .statusBarsPadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = rapidBlue)
                }
                Text("Settings", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = rapidBlue)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Appearance
            SettingsSectionTitle("Appearance", textColor)
            Card(
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(rapidBlue.copy(0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🌙", fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Dark Mode", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = textColor)
                        Text("Switch between light and dark theme", fontSize = 11.sp, color = Color.Gray)
                    }
                    Switch(
                        checked = viewModel.isDarkMode,
                        onCheckedChange = { viewModel.isDarkMode = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = rapidBlue)
                    )
                }
            }

            // Notifications
            SettingsSectionTitle("Notifications", textColor)
            Card(
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                SettingsToggleRow(
                    icon = Icons.Default.Notifications,
                    label = "Push Notifications",
                    description = "Receive alerts for routes and delays",
                    checked = viewModel.notificationsEnabled,
                    onCheckedChange = { viewModel.notificationsEnabled = it },
                    accentColor = rapidBlue,
                    textColor = textColor,
                    cardBg = cardBg
                )
            }

            // Location
            SettingsSectionTitle("Location", textColor)
            Card(
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                SettingsToggleRow(
                    icon = Icons.Default.LocationOn,
                    label = "Location Services",
                    description = "Enable for nearby station detection",
                    checked = viewModel.locationEnabled,
                    onCheckedChange = { viewModel.locationEnabled = it },
                    accentColor = rapidBlue,
                    textColor = textColor,
                    cardBg = cardBg
                )
            }

            // About
            SettingsSectionTitle("About", textColor)
            Card(
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SettingsInfoRow(Icons.Default.Info, "App Version", "2.0.0 (Project 2)", rapidBlue, textColor)
                    HorizontalDivider(color = Color.Gray.copy(0.15f))
                    SettingsInfoRow(Icons.Default.Star, "Course", "TM2213 / TK2323", rapidBlue, textColor)
                    HorizontalDivider(color = Color.Gray.copy(0.15f))
                    SettingsInfoRow(Icons.Default.Person, "Developer", "OnTheGo Route App", rapidBlue, textColor)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun SettingsSectionTitle(title: String, textColor: Color) {
    Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = textColor.copy(0.6f), modifier = Modifier.padding(start = 4.dp))
}

@Composable
fun SettingsToggleRow(
    icon: ImageVector,
    label: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accentColor: Color,
    textColor: Color,
    cardBg: Color
) {
    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(accentColor.copy(0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = accentColor, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = textColor)
            Text(description, fontSize = 11.sp, color = Color.Gray)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = accentColor)
        )
    }
}

@Composable
fun SettingsInfoRow(icon: ImageVector, label: String, value: String, accentColor: Color, textColor: Color) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(9.dp)).background(accentColor.copy(0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = accentColor, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, fontSize = 12.sp, color = Color.Gray)
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = textColor)
        }
    }
}
