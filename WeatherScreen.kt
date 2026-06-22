package com.example.a209604_azamuddin_drrimaniza_project2

import android.Manifest
import android.content.pm.PackageManager
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.a209604_azamuddin_drrimaniza_project2.network.RetrofitInstance
import com.example.a209604_azamuddin_drrimaniza_project2.network.WeatherResponse
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.launch

// Helper: listen for a fresh GPS fix that matches Extended Controls location
fun getLocation(
    context: android.content.Context,
    onSuccess: (Double, Double) -> Unit,
    onError: () -> Unit
) {
    if (ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED
    ) {
        onError()
        return
    }

    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    val locationRequest = LocationRequest.Builder(
        Priority.PRIORITY_HIGH_ACCURACY,
        500L // request interval: 0.5 second
    ).setMaxUpdates(1).build() // stop right after first valid fix

    val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val loc = result.lastLocation
            fusedLocationClient.removeLocationUpdates(this)
            if (loc != null) {
                onSuccess(loc.latitude, loc.longitude)
            } else {
                onError()
            }
        }
    }

    try {
        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )
    } catch (e: SecurityException) {
        onError()
    }
}

@Composable
fun WeatherScreen(navController: NavController, viewModel: AppViewModel) {
    val isDarkMode = viewModel.isDarkMode
    val rapidBlue = if (isDarkMode) Color(0xFF9FA8DA) else Color(0xFF2E3192)
    val textColor = if (isDarkMode) Color.White else Color.Black
    val bgColor = if (isDarkMode) Color(0xFF1E1E1E) else Color(0xFFF5F5F5)
    val cardBg = if (isDarkMode) Color(0xFF2C2C2C) else Color.White

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var weatherData by remember { mutableStateOf<WeatherResponse?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var locationName by remember { mutableStateOf("Detecting location...") }

    val API_KEY = "44bce1d878153d03428e1a89b544b43c"

    fun fetchWeather(lat: Double, lon: Double) {
        scope.launch {
            isLoading = true
            errorMessage = ""
            try {
                val result = RetrofitInstance.api.getWeatherByLocation(lat, lon, API_KEY)
                weatherData = result
                locationName = result.name
            } catch (e: Exception) {
                errorMessage = "Failed to fetch weather. Check internet connection."
            } finally {
                isLoading = false
            }
        }
    }

    fun detectLocationAndFetch() {
        isLoading = true
        errorMessage = ""
        locationName = "Detecting location..."
        getLocation(
            context = context,
            onSuccess = { lat, lon -> fetchWeather(lat, lon) },
            onError = {
                isLoading = false
                errorMessage = "Could not detect GPS location. Make sure Location is enabled."
            }
        )
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            detectLocationAndFetch()
        } else {
            errorMessage = "Location permission denied."
        }
    }

    LaunchedEffect(Unit) {
        when {
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                detectLocationAndFetch()
            }
            else -> locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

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
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = rapidBlue)
                }
                Text(
                    "Weather & Travel Info",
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
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Location indicator
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.LocationOn, null, tint = rapidBlue, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(locationName, fontSize = 14.sp, color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Loading
            if (isLoading) {
                CircularProgressIndicator(color = rapidBlue)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Fetching weather data...", color = Color.Gray, fontSize = 13.sp)
            }

            // Error
            if (errorMessage.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, null, tint = Color(0xFFE53935))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(errorMessage, color = Color(0xFFE53935), fontSize = 13.sp)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { detectLocationAndFetch() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = rapidBlue),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Refresh, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Retry GPS Detection")
                }
            }

            // Weather Card
            AnimatedVisibility(visible = weatherData != null && !isLoading) {
                weatherData?.let { weather ->
                    val temp = weather.main.temp.toInt()
                    val condition = weather.weather.firstOrNull()?.main ?: ""
                    val description = weather.weather.firstOrNull()?.description ?: ""
                    val humidity = weather.main.humidity
                    val windSpeed = weather.wind.speed

                    val weatherEmoji = when (condition) {
                        "Clear" -> "☀️"
                        "Clouds" -> "⛅"
                        "Rain" -> "🌧️"
                        "Thunderstorm" -> "⛈️"
                        "Drizzle" -> "🌦️"
                        "Snow" -> "❄️"
                        "Mist", "Fog", "Haze" -> "🌫️"
                        else -> "🌤️"
                    }

                    val gradientColors = when (condition) {
                        "Clear" -> listOf(Color(0xFFFF9800), Color(0xFFFFEB3B))
                        "Rain", "Drizzle", "Thunderstorm" -> listOf(Color(0xFF1565C0), Color(0xFF42A5F5))
                        "Clouds" -> listOf(Color(0xFF607D8B), Color(0xFF90A4AE))
                        else -> listOf(rapidBlue, Color(0xFF9FA8DA))
                    }

                    val travelAdvice = when (condition) {
                        "Clear" -> "☀️ Great day to walk to the station! Public transport is running smoothly."
                        "Clouds" -> "⛅ Good day for public transport. Bring an umbrella just in case."
                        "Rain", "Drizzle" -> "🌧️ Rainy day! Take LRT/MRT to avoid traffic jams."
                        "Thunderstorm" -> "⛈️ Thunderstorm alert! Stay safe and use public transport."
                        "Mist", "Fog", "Haze" -> "🌫️ Poor visibility. Public transport is the safest option."
                        else -> "🚌 Check live updates before heading out."
                    }

                    val adviceColor = when (condition) {
                        "Clear" -> Color(0xFF388E3C)
                        "Rain", "Drizzle", "Thunderstorm" -> Color(0xFF1565C0)
                        else -> rapidBlue
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Brush.horizontalGradient(gradientColors))
                                    .padding(24.dp)
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                weather.name,
                                                fontSize = 22.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                            Text(
                                                description.replaceFirstChar { it.uppercase() },
                                                fontSize = 14.sp,
                                                color = Color.White.copy(0.8f)
                                            )
                                        }
                                        Text(weatherEmoji, fontSize = 48.sp)
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        "$temp°C",
                                        fontSize = 56.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        WeatherDetailItem("💧", "Humidity", "$humidity%")
                                        WeatherDetailItem("💨", "Wind", "$windSpeed m/s")
                                        WeatherDetailItem("🌡️", "Feels like", "${weather.main.feels_like.toInt()}°C")
                                    }
                                }
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBg),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    "🚌 Travel Advice",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = textColor
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    travelAdvice,
                                    fontSize = 14.sp,
                                    color = adviceColor,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = rapidBlue.copy(0.1f)
                            ),
                            elevation = CardDefaults.cardElevation(0.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    "🌍 SDG 11 — Sustainable Cities",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = rapidBlue
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "Using public transport reduces carbon emissions and helps build sustainable cities. Check the weather before you travel!",
                                    fontSize = 12.sp,
                                    color = textColor.copy(0.7f)
                                )
                            }
                        }

                        Button(
                            onClick = { detectLocationAndFetch() },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = rapidBlue),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Refresh, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Refresh GPS")
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherDetailItem(emoji: String, label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, fontSize = 20.sp)
        Text(label, fontSize = 11.sp, color = Color.White.copy(0.7f))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}