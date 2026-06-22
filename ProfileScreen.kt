package com.example.a209604_azamuddin_drrimaniza_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
fun ProfileScreen(navController: NavController, viewModel: AppViewModel) {
    val isDarkMode = viewModel.isDarkMode
    val rapidBlue = if (isDarkMode) Color(0xFF9FA8DA) else Color(0xFF2E3192)
    val textColor = if (isDarkMode) Color.White else Color.Black
    val bgColor = if (isDarkMode) Color(0xFF1E1E1E) else Color(0xFFF5F5F5)
    val cardBg = if (isDarkMode) Color(0xFF2C2C2C) else Color.White

    // Collect StateFlow from Room
    val userProfile by viewModel.userProfile.collectAsState()

    var isEditing by remember { mutableStateOf(false) }
    var tempName by remember(userProfile) { mutableStateOf(userProfile.name) }
    var tempEmail by remember(userProfile) { mutableStateOf(userProfile.email) }
    var tempPhone by remember(userProfile) { mutableStateOf(userProfile.phone) }
    var tempHomeStation by remember(userProfile) { mutableStateOf(userProfile.homeStation) }

    Scaffold(
        bottomBar = { AppBottomBar(navController, isDarkMode) },
        containerColor = bgColor
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "My Profile",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = rapidBlue
                )
                IconButton(onClick = { navController.navigate(Routes.SETTINGS) }) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = rapidBlue)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(rapidBlue),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (userProfile.name.isNotBlank())
                        userProfile.name.first().uppercase()
                    else "?",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = userProfile.name.ifBlank { "Your Name" },
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            Text(
                text = userProfile.email.ifBlank { "your@email.com" },
                fontSize = 13.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (isEditing) {
                        ProfileTextField("Full Name", tempName, { tempName = it }, textColor)
                        ProfileTextField("Email", tempEmail, { tempEmail = it }, textColor)
                        ProfileTextField("Phone", tempPhone, { tempPhone = it }, textColor)
                        ProfileTextField("Home Station", tempHomeStation, { tempHomeStation = it }, textColor)

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(
                                onClick = { isEditing = false },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cancel")
                            }
                            Button(
                                onClick = {
                                    viewModel.updateProfile(
                                        UserProfile(tempName, tempEmail, tempPhone, tempHomeStation)
                                    )
                                    isEditing = false
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = rapidBlue)
                            ) { Text("Save") }
                        }
                    } else {
                        ProfileInfoRow(Icons.Default.Person, "Name", userProfile.name.ifBlank { "Not set" }, rapidBlue, textColor)
                        HorizontalDivider(color = Color.Gray.copy(0.15f))
                        ProfileInfoRow(Icons.Default.Email, "Email", userProfile.email.ifBlank { "Not set" }, rapidBlue, textColor)
                        HorizontalDivider(color = Color.Gray.copy(0.15f))
                        ProfileInfoRow(Icons.Default.Phone, "Phone", userProfile.phone.ifBlank { "Not set" }, rapidBlue, textColor)
                        HorizontalDivider(color = Color.Gray.copy(0.15f))
                        ProfileInfoRow(Icons.Default.Home, "Home Station", userProfile.homeStation.ifBlank { "Not set" }, rapidBlue, textColor)

                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = { isEditing = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = rapidBlue),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Edit, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Edit Profile")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    textColor: Color
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = textColor,
            unfocusedTextColor = textColor
        )
    )
}

@Composable
fun ProfileInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    accentColor: Color,
    textColor: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = accentColor, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(label, fontSize = 11.sp, color = Color.Gray)
            Text(value, fontSize = 14.sp, color = textColor, fontWeight = FontWeight.Medium)
        }
    }
}
