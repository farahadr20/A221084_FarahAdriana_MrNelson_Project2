package com.example.a221084_farahadriana_mrnelson_project2.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a221084_farahadriana_mrnelson_project2.R
import com.example.a221084_farahadriana_mrnelson_project2.api.RetrofitInstance
import kotlinx.coroutines.launch

// Coordinates for Bangi — hardcoded
private const val LAT = 2.9656
private const val LON = 101.7509

data class TipCard(
    val title: String,
    val description: String,
    val icon: Int
)

@Composable
fun TipsScreen(
    onBack: () -> Unit,
) {
    // State for weather data
    var temperature by remember { mutableStateOf<Double?>(null) }
    var weatherDesc by remember { mutableStateOf("Loading weather...") }
    var isLoading by remember { mutableStateOf(true) }
    var hasError by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    // LaunchedEffect runs once when the screen first appears
    // This is where we call the Retrofit API
    LaunchedEffect(Unit) {
        scope.launch {
            try {
                // This is the actual Retrofit call
                val response = RetrofitInstance.api.getCurrentWeather(
                    latitude = LAT,
                    longitude = LON
                )
                temperature = response.currentWeather.temperature
                weatherDesc = describeWeather(response.currentWeather.weatherCode,
                    response.currentWeather.temperature)
                isLoading = false
            } catch (e: Exception) {
                // Network error or no internet
                hasError = true
                isLoading = false
                weatherDesc = "Could not load weather. Showing general tips."
            }
        }
    }

    //Tips - static base set
    val staticTips = listOf(
        TipCard(
            title = "Use Energy-Saving Lamps",
            description = "Switch to LED bulbs because they use up to 80% less energy than traditional incandescent bulbs and last much longer.",
            icon = R.drawable.efficiency
        ),
        TipCard(
            title = "Turn Off Lights",
            description = "Always turn off lights when leaving a room. Small habits like this can reduce your electricity bill significantly over time.",
            icon = R.drawable.energy_efficient
        ),
        TipCard(
            title = "Unplug Unused Devices",
            description = "Unplug chargers and electronics when not in use. Many devices still consume energy even when turned off.",
            icon = R.drawable.unplug
        )
    )

    //Tips - Dynamic weather-based tip
    val weatherTip: TipCard? = temperature?.let { temp ->
        when {
            temp >= 32 -> TipCard(
                "Hot weather tip ☀️",
                "It's ${temp}°C outside. Your AC is likely working hard. Set it to 24–25°C and use fans to circulate air.",
                R.drawable.helpful_tips
            )
            temp <= 22 -> TipCard(
                "Cool weather tip 🌥",
                "It's only ${temp}°C. Consider turning off the AC and opening windows to save energy.",
                R.drawable.helpful_tips
            )
            else -> TipCard(
                "Moderate weather tip 🌤",
                "At ${temp}°C, natural ventilation can replace AC. Open windows and use ceiling fans.",
                R.drawable.helpful_tips
            )
        }
    }
    val allTips = if (weatherTip != null) listOf(weatherTip) + staticTips else staticTips

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = stringResource(R.string.tips_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "Simple habits to reduce your electricity usage.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(20.dp))

        //Weather Card (Retrofit result)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor =
                    if (hasError) MaterialTheme.colorScheme.errorContainer
                else MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Loading weather data...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                } else {
                    Column {
                        Text(
                            // Show actual temperature when loaded
                            text = if (temperature != null) "🌡 ${temperature}°C · Bandar Baru Bangi"
                            else "⚠ Weather unavailable",
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (hasError) MaterialTheme.colorScheme.onErrorContainer
                            else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            weatherDesc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (hasError) MaterialTheme.colorScheme.onErrorContainer
                            else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Horizontal scrolling tip cards
        LazyRow(
            contentPadding = PaddingValues(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(allTips) { tip ->
                TipCardItem(tip = tip)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // SDG banner below
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.tertiaryContainer)
                .padding(16.dp)
        ) {
            Column {
                Text(
                    text = "🌍 Supporting SDG 7",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Every kWh saved reduces CO₂ emissions and helps Malaysia achieve its clean energy and climate action targets.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// Maps WMO weather codes to human-readable descriptions
fun describeWeather(code: Int, temp: Double): String = when (code) {
    0 -> "Clear sky — a great day to air-dry laundry instead of using a dryer."
    1, 2, 3 -> "Partly cloudy — natural light is available, keep artificial lights off."
    45, 48 -> "Foggy — visibility is low, avoid unnecessary outdoor AC units."
    51, 53, 55, 61, 63, 65 -> "Rainy — good time to collect rainwater and avoid the dryer."
    71, 73, 75 -> "Snowy — insulate your home to reduce heating energy."
    80, 81, 82 -> "Rain showers — switch off outdoor appliances."
    95 -> "Thunderstorm — unplug sensitive electronics to avoid surge damage."
    else -> if (temp > 30) "Hot and humid — optimise your AC settings to save energy."
    else "Moderate weather — a good day to reduce energy usage."
}

@Composable
fun TipCardItem(tip: TipCard) {
    Card(
        modifier = Modifier
            .width(260.dp)
            .height(380.dp),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Icon circle at top
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .clip(MaterialTheme.shapes.large)
                    .background(MaterialTheme.colorScheme.inversePrimary),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = tip.icon),
                    contentDescription = tip.title,
                    modifier = Modifier.size(80.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Title
            Text(
                text = tip.title.uppercase(),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Description
            Text(
                text = tip.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
        }
    }
}