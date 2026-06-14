package com.example.a221084_farahadriana_mrnelson_project2.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.a221084_farahadriana_mrnelson_project2.AppViewModel
import com.example.a221084_farahadriana_mrnelson_project2.R
import androidx.compose.runtime.collectAsState

@Composable
fun HomeScreen(
    viewModel: AppViewModel,
    onAddUsageClick: () -> Unit,
    onLearnMoreTipsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 14.dp)
            .verticalScroll(rememberScrollState())
    ) {
        GreetingSection(userName = viewModel.userName.value)
        Spacer(modifier = Modifier.height(14.dp))

        TodayTotalSection(
            totalKwh = viewModel.getTotalKwhToday(),
            dailyLimit = viewModel.dailyLimit.value
        )
        Spacer(modifier = Modifier.height(16.dp))

        Top3Section(viewModel = viewModel)
        Spacer(modifier = Modifier.height(16.dp))

        TipsSection(onLearnMoreTipsClick)
        Spacer(modifier = Modifier.height(16.dp))

        AddNewUsage(onAddUsageClick)
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun GreetingSection(userName: String) {
    var expanded by remember { mutableStateOf(true) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (expanded) "Welcome\n$userName!" else "Welcome",
                    style = if (expanded)
                        MaterialTheme.typography.displayLarge
                    else
                        MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                // Circle expand button
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { expanded = !expanded },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun TodayTotalSection(totalKwh: Double, dailyLimit: Double) {

    val progress =
        if (dailyLimit > 0) (totalKwh / dailyLimit).coerceIn(0.0, 1.0).toFloat()
        else 0f
    val isOverLimit = totalKwh > dailyLimit

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.primary)
            .padding(dimensionResource(R.dimen.padding_sections))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Today Total Usage",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = String.format("%.2f kWh", totalKwh),
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.thundericon),
                    contentDescription = "Thunder Icon",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (isOverLimit)
                "⚠ Over daily limit! (${String.format("%.1f", dailyLimit)} kWh)"
            else
                "Daily limit: ${String.format("%.1f", dailyLimit)} kWh",
            style = MaterialTheme.typography.labelSmall,
            color = if (isOverLimit)
                MaterialTheme.colorScheme.error
            else
                MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
        )
        Spacer(modifier = Modifier.height(8.dp))

        //Progress bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = if (isOverLimit)
                    MaterialTheme.colorScheme.error
                else
                    MaterialTheme.colorScheme.onPrimary,
                trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.3f)
            )
            Spacer(modifier = Modifier.width(12.dp))
            // Percentage
            Text(
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
fun Top3Section(viewModel: AppViewModel) {
    val usageHistory by viewModel.usageHistory.collectAsState()

    val top3 = if (usageHistory.isNotEmpty()) {
        usageHistory
            .groupBy { it.applianceName }
            .map { (name, records) ->
                val totalKwh = records.sumOf { it.kWh }
                Triple(name, String.format("%.1f kWh", totalKwh), totalKwh)
            }
            .sortedByDescending { it.third }
            .take(3)
            .map { Triple(it.first, it.second, "Total recorded usage for ${it.first}.") }
    } else {
        emptyList()
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "Top 3 Appliances",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (top3.isEmpty()) {
                // Empty state
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "⚡",
                            style = MaterialTheme.typography.displayLarge
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No appliance usage yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Add your first appliance usage!",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                // Real data
                top3.forEach { (name, usage, details) ->
                    var expandedItem by remember { mutableStateOf(false) }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .background(MaterialTheme.colorScheme.surfaceBright)
                            .animateContentSize(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = name, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                            Text(text = usage, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(end = 8.dp))
                            IconButton(onClick = { expandedItem = !expandedItem }) {
                                Icon(
                                    imageVector = if (expandedItem) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                        if (expandedItem) {
                            Spacer(modifier = Modifier.height(6.dp))

                            // Calculate real stats from usage history
                            val records = usageHistory.filter { it.applianceName == name }
                            val sessionCount = records.size
                            val avgKwh = if (sessionCount > 0) records.sumOf { it.kWh } / sessionCount else 0.0

                            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                                Text(
                                    text = details,  // "Total recorded usage for X"
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "📊 Average per session: ${String.format("%.2f", avgKwh)} kWh",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
fun TipsSection(onLearnMoreClick: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    val tips = listOf(
        "Turn off lights and unplug chargers when not in use to reduce standby power.",
        "Use energy-efficient appliances to lower electricity consumption.",
        "Avoid peak-hour usage to reduce energy cost and grid load."
    )

    // BACKGROUND COLOR ANIMATION
    val bgColor by animateColorAsState(
        targetValue = if (expanded)
            MaterialTheme.colorScheme.tertiary
        else
            MaterialTheme.colorScheme.tertiaryContainer
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(bgColor)
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
            .padding(12.dp)
    ) {

        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    painter = painterResource(R.drawable.efficiency),
                    contentDescription = "Tips Icon",
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier
                        .size(34.dp)
                        .padding(end = 8.dp)
                )
                Text(
                    text = "Energy Tips",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.weight(1f)
                )

                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }

            // EXPANDED
            if (expanded) {
                Spacer(modifier = Modifier.height(16.dp))

                tips.forEach { tip ->
                    Text(
                        text = "• $tip",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                //LearnMore button
                TextButton(
                    onClick = onLearnMoreClick,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(
                        text = "Learn More →",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}

@Composable
fun AddNewUsage(onClick: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterEnd
    ) {
        Button(
            onClick = onClick,
            shape = MaterialTheme.shapes.small,
            colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.primary)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Usage",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Add Usage",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}