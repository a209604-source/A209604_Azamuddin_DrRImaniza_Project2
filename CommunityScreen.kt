package com.example.a209604_azamuddin_drrimaniza_project2

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch

data class CommunityReport(
    val id: String = "",
    val station: String = "",
    val report: String = "",
    val timestamp: Long = 0L
)

@Composable
fun CommunityScreen(navController: NavController, viewModel: AppViewModel) {
    val isDarkMode = viewModel.isDarkMode
    val rapidBlue = if (isDarkMode) Color(0xFF9FA8DA) else Color(0xFF2E3192)
    val textColor = if (isDarkMode) Color.White else Color.Black
    val bgColor = if (isDarkMode) Color(0xFF1E1E1E) else Color(0xFFF5F5F5)
    val cardBg = if (isDarkMode) Color(0xFF2C2C2C) else Color.White

    val db = Firebase.firestore
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var reports by remember { mutableStateOf<List<CommunityReport>>(emptyList()) }
    var stationInput by remember { mutableStateOf("") }
    var reportInput by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    // Fetch reports from Firestore
    LaunchedEffect(Unit) {
        db.collection("community_reports")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    reports = snapshot.documents.map { doc ->
                        CommunityReport(
                            id = doc.id,
                            station = doc.getString("station") ?: "",
                            report = doc.getString("report") ?: "",
                            timestamp = doc.getLong("timestamp") ?: 0L
                        )
                    }
                }
            }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = rapidBlue)
                }
                Text(
                    "Community Reports",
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
            Spacer(modifier = Modifier.height(8.dp))

            // SDG Banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = rapidBlue.copy(0.1f))
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("🌍", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Help the community by reporting station conditions!",
                        fontSize = 12.sp,
                        color = rapidBlue,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Input Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardBg)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Submit Report",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = textColor
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = stationInput,
                        onValueChange = { stationInput = it },
                        label = { Text("Station name") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = reportInput,
                        onValueChange = { reportInput = it },
                        label = { Text("Report (e.g. Crowded, Delay, Clean)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (stationInput.isNotBlank() && reportInput.isNotBlank()) {
                                isLoading = true
                                val data = hashMapOf(
                                    "station" to stationInput.trim(),
                                    "report" to reportInput.trim(),
                                    "timestamp" to System.currentTimeMillis()
                                )
                                db.collection("community_reports")
                                    .add(data)
                                    .addOnSuccessListener {
                                        stationInput = ""
                                        reportInput = ""
                                        isLoading = false
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Report submitted!")
                                        }
                                    }
                                    .addOnFailureListener {
                                        isLoading = false
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Failed to submit. Try again.")
                                        }
                                    }
                            } else {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Please fill in all fields!")
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = rapidBlue),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(Icons.Default.Send, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Submit Report")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "Community Reports (${reports.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = textColor
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (reports.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No reports yet. Be the first!", color = Color.Gray)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(reports) { report ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBg)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🚉", fontSize = 24.sp)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        report.station,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = textColor
                                    )
                                    Text(
                                        report.report,
                                        fontSize = 13.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}