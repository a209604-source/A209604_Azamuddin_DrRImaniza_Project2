package com.example.a209604_azamuddin_drrimaniza_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

// ─────────────────────────────────────────────
// DATA
// ─────────────────────────────────────────────
data class ParkingSpot(
    val name: String,
    val location: String,
    val total: Int,
    val available: Int,
    val type: String  // "MRT" or "LRT"
)

val parkingData = listOf(
    ParkingSpot("MRT Kajang",            "Kajang, Selangor",          250, 0,   "MRT"),
    ParkingSpot("MRT Putrajaya Sentral", "Putrajaya",                 400, 87,  "MRT"),
    ParkingSpot("MRT Semantan",          "Damansara, KL",             180, 42,  "MRT"),
    ParkingSpot("MRT Sunway Magnet",     "Subang Jaya, Selangor",     200, 15,  "MRT"),
    ParkingSpot("LRT Dato Keramat",      "Ampang, KL",                120, 0,   "LRT"),
    ParkingSpot("LRT Ampang",            "Ampang, KL",                150, 33,  "LRT"),
    ParkingSpot("LRT Sri Petaling",      "Sri Petaling, KL",          300, 110, "LRT"),
    ParkingSpot("LRT Putra Heights",     "Subang Jaya, Selangor",     350, 200, "LRT"),
)

// ─────────────────────────────────────────────
// SCREEN
// ─────────────────────────────────────────────
@Composable
fun ParkingScreen(navController: NavController, viewModel: AppViewModel) {
    val isDarkMode = viewModel.isDarkMode
    val rapidBlue = if (isDarkMode) Color(0xFF9FA8DA) else Color(0xFF2E3192)
    val textColor = if (isDarkMode) Color.White else Color.Black
    val bgColor   = if (isDarkMode) Color(0xFF1E1E1E) else Color(0xFFF5F5F5)
    val cardBg    = if (isDarkMode) Color(0xFF2C2C2C) else Color.White

    val availableCount = parkingData.count { it.available > 0 }
    val fullCount      = parkingData.count { it.available == 0 }

    Scaffold(
        containerColor = bgColor,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = rapidBlue)
                }
                Text(
                    "Parking Availability",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = rapidBlue
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Summary cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryCard(
                    label   = "Available",
                    count   = availableCount,
                    color   = Color(0xFF4CAF50),
                    bgColor = Color(0xFF4CAF50).copy(0.12f),
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    label   = "Full",
                    count   = fullCount,
                    color   = Color(0xFFE53935),
                    bgColor = Color(0xFFE53935).copy(0.12f),
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    label   = "Total",
                    count   = parkingData.size,
                    color   = rapidBlue,
                    bgColor = rapidBlue.copy(0.12f),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Legend
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendItem(color = Color(0xFF4CAF50), label = "Available")
                LegendItem(color = Color(0xFFFF9800), label = "Limited")
                LegendItem(color = Color(0xFFE53935), label = "Full")
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Parking list
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(parkingData) { spot ->
                    ParkingCard(
                        spot      = spot,
                        textColor = textColor,
                        cardBg    = cardBg,
                        rapidBlue = rapidBlue
                    )
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

// ─────────────────────────────────────────────
// SUB-COMPOSABLES
// ─────────────────────────────────────────────
@Composable
fun SummaryCard(label: String, count: Int, color: Color, bgColor: Color, modifier: Modifier) {
    Card(
        modifier = modifier,
        colors   = CardDefaults.cardColors(containerColor = bgColor),
        shape    = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(count.toString(), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = color)
            Text(label, fontSize = 11.sp, color = color.copy(0.8f))
        }
    }
}

@Composable
fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, fontSize = 11.sp, color = Color.Gray)
    }
}

@Composable
fun ParkingCard(spot: ParkingSpot, textColor: Color, cardBg: Color, rapidBlue: Color) {
    val isFull     = spot.available == 0
    val isLimited  = spot.available in 1..30
    val statusColor = when {
        isFull    -> Color(0xFFE53935)
        isLimited -> Color(0xFFFF9800)
        else      -> Color(0xFF4CAF50)
    }
    val statusText = when {
        isFull    -> "Full"
        isLimited -> "Limited"
        else      -> "Available"
    }

    // Badge colour per type
    val typeBadgeColor = when (spot.type) {
        "MRT" -> Color(0xFF1565C0)
        "LRT" -> Color(0xFF6A1B9A)
        else  -> rapidBlue
    }

    Card(
        modifier  = Modifier.fillMaxWidth(),
        colors    = CardDefaults.cardColors(containerColor = cardBg),
        shape     = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(typeBadgeColor.copy(0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text("🅿", fontSize = 22.sp)
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        spot.name,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 14.sp,
                        color      = textColor
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    // Type badge
                    Surface(
                        color = typeBadgeColor.copy(0.15f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            spot.type,
                            fontSize   = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color      = typeBadgeColor,
                            modifier   = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(spot.location, fontSize = 11.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(6.dp))

                // Progress bar
                val progress = if (spot.total > 0) spot.available.toFloat() / spot.total else 0f
                LinearProgressIndicator(
                    progress    = { progress },
                    modifier    = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color       = statusColor,
                    trackColor  = statusColor.copy(0.15f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "${spot.available} / ${spot.total} slots available",
                    fontSize = 11.sp,
                    color    = Color.Gray
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Status badge
            Surface(
                color = statusColor.copy(0.12f),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(
                    statusText,
                    fontSize   = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color      = statusColor,
                    modifier   = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}