package com.example.a209604_azamuddin_drrimaniza_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.launch

@Composable
fun FavouriteScreen(navController: NavController, viewModel: AppViewModel) {
    val isDarkMode = viewModel.isDarkMode
    val rapidBlue = if (isDarkMode) Color(0xFF9FA8DA) else Color(0xFF2E3192)
    val textColor = if (isDarkMode) Color.White else Color.Black
    val bgColor = if (isDarkMode) Color(0xFF1E1E1E) else Color(0xFFF5F5F5)
    val cardBg = if (isDarkMode) Color(0xFF2C2C2C) else Color.White

    var newStation by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Collect StateFlow from Room
    val favouriteStations by viewModel.favouriteStations.collectAsState()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = { AppBottomBar(navController, isDarkMode) },
        containerColor = bgColor
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Favourite Stations",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = rapidBlue
                )
                IconButton(onClick = { navController.navigate(Routes.SETTINGS) }) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = rapidBlue)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "${favouriteStations.size} saved station(s)",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newStation,
                    onValueChange = { newStation = it },
                    placeholder = { Text("Add a station...", color = Color.Gray) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor
                    ),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (newStation.isNotBlank()) {
                            viewModel.addFavourite(newStation.trim())
                            newStation = ""
                        } else {
                            scope.launch { snackbarHostState.showSnackbar("Enter a station name") }
                        }
                    },
                    modifier = Modifier
                        .background(rapidBlue, CircleShape)
                        .size(48.dp)
                ) {
                    Icon(Icons.Default.Add, null, tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (favouriteStations.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No favourite stations yet.\nAdd one above!",
                        color = Color.Gray,
                        fontSize = 15.sp
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    favouriteStations.forEach { station ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = cardBg),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.LocationOn,
                                    null,
                                    tint = rapidBlue,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    station,
                                    modifier = Modifier.weight(1f),
                                    color = textColor,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                IconButton(onClick = { viewModel.removeFavourite(station) }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        null,
                                        tint = Color(0xFFE57373),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
