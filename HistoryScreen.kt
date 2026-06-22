package com.example.a209604_azamuddin_drrimaniza_project2

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

@Composable
fun HistoryScreen(navController: NavController, viewModel: AppViewModel) {
    val isDarkMode = viewModel.isDarkMode
    val rapidBlue = if (isDarkMode) Color(0xFF9FA8DA) else Color(0xFF2E3192)
    val textColor = if (isDarkMode) Color.White else Color.Black
    val bgColor = if (isDarkMode) Color(0xFF1E1E1E) else Color(0xFFF5F5F5)
    val cardBg = if (isDarkMode) Color(0xFF2C2C2C) else Color.White

    val bookingHistory by viewModel.bookingHistory.collectAsState()

    // Edit state
    var editingBooking by remember { mutableStateOf<BookingData?>(null) }
    var editName by remember { mutableStateOf("") }
    var editFrom by remember { mutableStateOf("") }
    var editTo by remember { mutableStateOf("") }
    var editDate by remember { mutableStateOf("") }
    var editTime by remember { mutableStateOf("") }

    // Edit Dialog
    if (editingBooking != null) {
        AlertDialog(
            onDismissRequest = { editingBooking = null },
            containerColor = cardBg,
            title = {
                Text(
                    "Edit Booking",
                    fontWeight = FontWeight.Bold,
                    color = rapidBlue
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Passenger Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor
                        )
                    )
                    OutlinedTextField(
                        value = editFrom,
                        onValueChange = { editFrom = it },
                        label = { Text("From") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor
                        )
                    )
                    OutlinedTextField(
                        value = editTo,
                        onValueChange = { editTo = it },
                        label = { Text("To") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor
                        )
                    )
                    OutlinedTextField(
                        value = editDate,
                        onValueChange = { editDate = it },
                        label = { Text("Date") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor
                        )
                    )
                    OutlinedTextField(
                        value = editTime,
                        onValueChange = { editTime = it },
                        label = { Text("Time") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        editingBooking?.let { booking ->
                            viewModel.updateBooking(
                                booking.copy(
                                    passengerName = editName,
                                    from = editFrom,
                                    to = editTo,
                                    date = editDate,
                                    time = editTime
                                )
                            )
                        }
                        editingBooking = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = rapidBlue),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { editingBooking = null },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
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
                    "Booking History",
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
                "${bookingHistory.size} trip(s) recorded",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (bookingHistory.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🚐", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "No bookings yet!",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Book an On-Demand van from\nthe Explore screen.",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(bookingHistory, key = { it.id }) { booking ->
                        BookingHistoryCard(
                            booking = booking,
                            rapidBlue = rapidBlue,
                            textColor = textColor,
                            cardBg = cardBg,
                            onDelete = { viewModel.deleteBooking(booking) },
                            onEdit = {
                                editingBooking = booking
                                editName = booking.passengerName
                                editFrom = booking.from
                                editTo = booking.to
                                editDate = booking.date
                                editTime = booking.time
                            }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(8.dp)) }
                }
            }
        }
    }
}

@Composable
fun BookingHistoryCard(
    booking: BookingData,
    rapidBlue: Color,
    textColor: Color,
    cardBg: Color,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🚐", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Van OnTheGo",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = textColor
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = rapidBlue.copy(0.12f),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            "Confirmed",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = rapidBlue,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    // Edit button
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Edit booking",
                            tint = rapidBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    // Delete button
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete booking",
                            tint = Color(0xFFE57373),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color.Gray.copy(0.15f))
            Spacer(modifier = Modifier.height(12.dp))

            HistoryDetailRow(Icons.Default.Person, "Passenger", booking.passengerName, textColor)
            Spacer(modifier = Modifier.height(8.dp))
            HistoryDetailRow(Icons.Default.LocationOn, "From", booking.from, textColor)
            Spacer(modifier = Modifier.height(8.dp))
            HistoryDetailRow(Icons.Default.Place, "To", booking.to, textColor)
            Spacer(modifier = Modifier.height(8.dp))
            HistoryDetailRow(Icons.Default.DateRange, "Date", booking.date, textColor)
            Spacer(modifier = Modifier.height(8.dp))
            HistoryDetailRow(Icons.Default.DateRange, "Time", booking.time, textColor)

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color.Gray.copy(0.15f))
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "Booking ID: NS-${booking.passengerName.take(3).uppercase()}-${booking.date.takeLast(4)}",
                fontSize = 11.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun HistoryDetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    textColor: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Color.Gray, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, fontSize = 12.sp, color = Color.Gray, modifier = Modifier.width(70.dp))
        Text(
            value.ifBlank { "-" },
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = textColor
        )
    }
}