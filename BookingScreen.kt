package com.example.a209604_azamuddin_drrimaniza_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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

// ─────────────────────────────────────────────
// SCREEN 5: BOOK FORM
// ─────────────────────────────────────────────
@Composable
fun BookFormScreen(navController: NavController, viewModel: AppViewModel) {
    val isDarkMode = viewModel.isDarkMode
    val rapidBlue = if (isDarkMode) Color(0xFF9FA8DA) else Color(0xFF2E3192)
    val textColor = if (isDarkMode) Color.White else Color.Black
    val bgColor = if (isDarkMode) Color(0xFF1E1E1E) else Color(0xFFF5F5F5)
    val cardBg = if (isDarkMode) Color(0xFF2C2C2C) else Color.White

    var passengerName by remember { mutableStateOf(viewModel.currentBooking.passengerName) }
    var from by remember { mutableStateOf(viewModel.currentBooking.from) }
    var to by remember { mutableStateOf(viewModel.currentBooking.to) }
    var date by remember { mutableStateOf(viewModel.currentBooking.date) }
    var time by remember { mutableStateOf(viewModel.currentBooking.time) }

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
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = rapidBlue)
                }
                Text("Book Van OnTheGo", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = rapidBlue)
            }
        },
        bottomBar = {
            Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Button(
                    onClick = {
                        viewModel.updateCurrentBooking(
                            BookingData(
                                passengerName = passengerName,
                                from = from,
                                to = to,
                                date = date,
                                time = time
                            )
                        )
                        navController.navigate(Routes.BOOKING_PREVIEW)
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = rapidBlue),
                    shape = RoundedCornerShape(16.dp),
                    enabled = passengerName.isNotBlank() && from.isNotBlank() && to.isNotBlank() && date.isNotBlank() && time.isNotBlank()
                ) {
                    Text("Preview Booking", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Info card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = rapidBlue.copy(0.12f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🚐", fontSize = 28.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Van OnTheGo Booking", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = rapidBlue)
                        Text("On-demand door-to-door service", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }

            BookingFormField("Passenger Name", passengerName, { passengerName = it }, "Enter your full name", textColor, cardBg)
            BookingFormField("From (Origin)", from, { from = it }, "e.g. KL Sentral", textColor, cardBg)
            BookingFormField("To (Destination)", to, { to = it }, "e.g. Putrajaya", textColor, cardBg)
            BookingFormField("Travel Date", date, { date = it }, "e.g. 25 Apr 2026", textColor, cardBg)
            BookingFormField("Time", time, { time = it }, "e.g. 10:30 AM", textColor, cardBg)

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun BookingFormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    textColor: Color,
    cardBg: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text(placeholder, color = Color.Gray, fontSize = 14.sp) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = textColor,
                    unfocusedTextColor = textColor,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent
                )
            )
        }
    }
}

// ─────────────────────────────────────────────
// SCREEN 6: BOOKING PREVIEW
// ─────────────────────────────────────────────
@Composable
fun BookingPreviewScreen(navController: NavController, viewModel: AppViewModel) {
    val isDarkMode = viewModel.isDarkMode
    val rapidBlue = if (isDarkMode) Color(0xFF9FA8DA) else Color(0xFF2E3192)
    val bgColor = if (isDarkMode) Color(0xFF1E1E1E) else Color(0xFFF5F5F5)
    val booking = viewModel.currentBooking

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
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = rapidBlue)
                }
                Text("Booking Preview", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = rapidBlue)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Blue preview card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = rapidBlue),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "VAN ONTHEGO BOOKING",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(0.7f),
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Van OnTheGo", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = Color.White.copy(0.3f))
                    Spacer(modifier = Modifier.height(16.dp))

                    PreviewRow("Passenger", booking.passengerName)
                    Spacer(modifier = Modifier.height(10.dp))
                    PreviewRow("From", booking.from)
                    Spacer(modifier = Modifier.height(10.dp))
                    PreviewRow("To", booking.to)
                    Spacer(modifier = Modifier.height(10.dp))
                    PreviewRow("Date", booking.date)
                    Spacer(modifier = Modifier.height(10.dp))
                    PreviewRow("Time", booking.time)

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = Color.White.copy(0.3f))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Service: On-Demand Van", fontSize = 12.sp, color = Color.White.copy(0.7f))
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    viewModel.confirmBooking() // saves to lastConfirmedBooking + history
                    navController.navigate(Routes.TRIP_CONFIRMED) {
                        popUpTo(Routes.BOOK_FORM) { inclusive = true }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = rapidBlue),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Confirm Booking", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Edit Details", fontSize = 16.sp, color = rapidBlue)
            }
        }
    }
}

@Composable
fun PreviewRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 14.sp, color = Color.White.copy(0.7f))
        Text(value.ifBlank { "-" }, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
    }
}

// ─────────────────────────────────────────────
// SCREEN 7: TRIP CONFIRMED
// ─────────────────────────────────────────────
@Composable
fun TripConfirmedScreen(navController: NavController, viewModel: AppViewModel) {
    val isDarkMode = viewModel.isDarkMode
    val rapidBlue = if (isDarkMode) Color(0xFF9FA8DA) else Color(0xFF2E3192)
    val textColor = if (isDarkMode) Color.White else Color.Black
    val bgColor = if (isDarkMode) Color(0xFF1E1E1E) else Color(0xFFF5F5F5)
    val cardBg = if (isDarkMode) Color(0xFF2C2C2C) else Color.White

    // Read from lastConfirmedBooking — not currentBooking (which is already reset)
    val booking = viewModel.lastConfirmedBooking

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
                IconButton(onClick = {
                    navController.navigate(Routes.EXPLORE) {
                        popUpTo(Routes.EXPLORE) { inclusive = true }
                    }
                }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = rapidBlue)
                }
                Text("Trip Confirmed!", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = rapidBlue)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Checkmark circle
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(rapidBlue.copy(0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    tint = rapidBlue,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Booking Confirmed!", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = rapidBlue)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Your trip has been successfully booked.", fontSize = 13.sp, color = Color.Gray)

            Spacer(modifier = Modifier.height(24.dp))

            // Trip summary card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Trip Summary", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textColor)
                    Spacer(modifier = Modifier.height(16.dp))

                    SummaryRow("Service", "Van OnTheGo", textColor)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color.Gray.copy(0.15f))
                    SummaryRow("Passenger", booking.passengerName, textColor)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color.Gray.copy(0.15f))
                    SummaryRow("From", booking.from, textColor)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color.Gray.copy(0.15f))
                    SummaryRow("To", booking.to, textColor)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color.Gray.copy(0.15f))
                    SummaryRow("Date", booking.date, textColor)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color.Gray.copy(0.15f))
                    SummaryRow("Time", booking.time, textColor)

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = Color.Gray.copy(0.15f))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Booking ID: NS-${booking.passengerName.take(3).uppercase()}-${booking.date.takeLast(4)}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    navController.navigate(Routes.EXPLORE) {
                        popUpTo(Routes.EXPLORE) { inclusive = true }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = rapidBlue),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Back to Home", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SummaryRow(label: String, value: String, textColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 13.sp, color = Color.Gray)
        Text(value.ifBlank { "-" }, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = textColor)
    }
}