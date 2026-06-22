package com.example.a209604_azamuddin_drrimaniza_project2

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.launch

@Composable
fun ExploreScreen(navController: NavController, viewModel: AppViewModel) {
    val isDarkMode = viewModel.isDarkMode

    // Futuristic color palette
    val darkNavy = Color(0xFF0A0E27)
    val deepBlue = Color(0xFF1A1F3A)
    val accentBlue = Color(0xFF2E6BE6)
    val accentCyan = Color(0xFF00D4FF)
    val cardBg = if (isDarkMode) Color(0xFF1A1F3A) else Color.White
    val textColor = if (isDarkMode) Color.White else Color(0xFF0A0E27)
    val subTextColor = if (isDarkMode) Color(0xFF8892B0) else Color(0xFF546E7A)
    val bgColor = if (isDarkMode) darkNavy else Color(0xFFF0F4FF)
    val headerBg = if (isDarkMode)
        Brush.verticalGradient(listOf(Color(0xFF0D1B4B), Color(0xFF1A1F3A)))
    else
        Brush.verticalGradient(listOf(Color(0xFF1A3A7A), Color(0xFF2E6BE6)))

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var confirmedDestination by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }
    var isNearbyExpanded by remember { mutableStateOf(false) }

    val bookingHistory by viewModel.bookingHistory.collectAsState()
    val latestBooking = bookingHistory.firstOrNull()
    val userProfile by viewModel.userProfile.collectAsState()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = { AppBottomBar(navController, isDarkMode) },
        containerColor = bgColor
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // ── HEADER ──────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBg)
                    .padding(horizontal = 24.dp, vertical = 28.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "Good day, ${userProfile.name.ifBlank { "Traveller" }} 👋",
                                fontSize = 13.sp,
                                color = Color.White.copy(0.7f)
                            )
                            Text(
                                "OnTheGo Route",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        IconButton(
                            onClick = { navController.navigate(Routes.SETTINGS) },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(0.15f))
                        ) {
                            Icon(Icons.Default.Settings, null, tint = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Search Bar
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(0.15f),
                        tonalElevation = 0.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Search, null, tint = Color.White.copy(0.7f))
                            Spacer(modifier = Modifier.width(8.dp))
                            TextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = {
                                    Text("Where to?", color = Color.White.copy(0.5f))
                                },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )
                            IconButton(onClick = {
                                if (searchQuery.isNotBlank()) {
                                    confirmedDestination = searchQuery
                                    isSearching = true
                                } else {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Please enter your destination")
                                    }
                                }
                            }) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(accentCyan),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowForward,
                                        null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Search Result
                    AnimatedVisibility(visible = isSearching) {
                        Column {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(0.2f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.LocationOn,
                                        null,
                                        tint = accentCyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            confirmedDestination,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = Color.White
                                        )
                                        Text(
                                            "Finding fastest route...",
                                            fontSize = 12.sp,
                                            color = Color.White.copy(0.6f)
                                        )
                                    }
                                    IconButton(onClick = { isSearching = false }) {
                                        Icon(
                                            Icons.Default.Close,
                                            null,
                                            tint = Color.White.copy(0.7f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ── BODY ────────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                // SERVICES
                Text(
                    "SERVICES",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = subTextColor,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Row 1 — On-Demand, Parking, History
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FuturisticServiceCard(
                        label = "OnTheGo",
                        emoji = "🚐",
                        gradient = listOf(Color(0xFF1A3A7A), Color(0xFF2E6BE6)),
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate(Routes.BOOK_FORM) }
                    )
                    FuturisticServiceCard(
                        label = "Parking",
                        emoji = "🅿️",
                        gradient = listOf(Color(0xFF1B4332), Color(0xFF2D6A4F)),
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate(Routes.PARKING) }
                    )
                    FuturisticServiceCard(
                        label = "History",
                        emoji = "📋",
                        gradient = listOf(Color(0xFF4A1942), Color(0xFF7B2D8B)),
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate(Routes.HISTORY) }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Row 2 — Weather, Community
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FuturisticServiceCard(
                        label = "Weather",
                        emoji = "🌤️",
                        gradient = listOf(Color(0xFF1A4A6B), Color(0xFF0096C7)),
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate(Routes.WEATHER) }
                    )
                    FuturisticServiceCard(
                        label = "Community",
                        emoji = "👥",
                        gradient = listOf(Color(0xFF6B2737), Color(0xFFE63946)),
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate(Routes.COMMUNITY) }
                    )
                    // Empty space
                    Spacer(modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(24.dp))

                // NEARBY STATIONS
                Text(
                    "NEARBY STATIONS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = subTextColor,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isNearbyExpanded = !isNearbyExpanded },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(accentBlue.copy(0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.LocationOn,
                                    null,
                                    tint = accentBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                "Nearby Stations",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = textColor,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                if (isNearbyExpanded) Icons.Default.KeyboardArrowUp
                                else Icons.Default.KeyboardArrowDown,
                                null,
                                tint = subTextColor
                            )
                        }
                        if (isNearbyExpanded) {
                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider(color = Color.Gray.copy(0.1f))
                            Spacer(modifier = Modifier.height(12.dp))
                            NearbyStationItem("🚇", "KL Sentral (LRT/MRT)", "500m", accentBlue, textColor, subTextColor)
                            Spacer(modifier = Modifier.height(10.dp))
                            NearbyStationItem("🚇", "Pasar Seni Station", "1.2km", accentBlue, textColor, subTextColor)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Info,
                                    null,
                                    modifier = Modifier.size(14.dp),
                                    tint = subTextColor
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "Enable location for better accuracy",
                                    fontSize = 11.sp,
                                    color = subTextColor
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // LATEST BOOKING
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "LATEST BOOKING",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = subTextColor,
                        letterSpacing = 2.sp,
                        modifier = Modifier.weight(1f)
                    )
                    if (latestBooking != null) {
                        Text(
                            "See all →",
                            fontSize = 12.sp,
                            color = accentBlue,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.clickable { navController.navigate(Routes.HISTORY) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(accentBlue.copy(0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🚐", fontSize = 24.sp)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        if (latestBooking == null) {
                            Column {
                                Text(
                                    "No bookings yet",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = textColor
                                )
                                Text(
                                    "Book an OnTheGo van to get started!",
                                    fontSize = 12.sp,
                                    color = subTextColor
                                )
                            }
                        } else {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${latestBooking.from} → ${latestBooking.to}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = textColor
                                )
                                Text(
                                    "${latestBooking.passengerName} • ${latestBooking.date}",
                                    fontSize = 12.sp,
                                    color = subTextColor
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    color = Color(0xFF00C853).copy(0.12f),
                                    shape = RoundedCornerShape(20.dp)
                                ) {
                                    Text(
                                        "✓ Confirmed",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF00C853),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun FuturisticServiceCard(
    label: String,
    emoji: String,
    gradient: List<Color>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(100.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(gradient)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(emoji, fontSize = 26.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun NearbyStationItem(
    emoji: String,
    name: String,
    distance: String,
    accentColor: Color,
    textColor: Color,
    subTextColor: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(emoji, fontSize = 20.sp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(name, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = textColor)
        }
        Surface(
            color = accentColor.copy(0.1f),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                distance,
                fontSize = 11.sp,
                color = accentColor,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}