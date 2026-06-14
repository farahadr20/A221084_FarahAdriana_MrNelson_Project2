package com.example.a221084_farahadriana_mrnelson_project2.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a221084_farahadriana_mrnelson_project2.AppViewModel

data class MonthlyTotal(
    val month: String,
    val totalKwh: Double,
    val recordCount: Int
)

@Composable
fun MonthlyTrackingScreen(viewModel: AppViewModel) {
    val monthlyTotals by viewModel.monthlyTotals.collectAsState()
    val currentMonth = viewModel.getCurrentMonth()

    // availableMonths: sorted descending so index 0 = most recent
    val availableMonths = remember(monthlyTotals) {
        monthlyTotals.map { it.month }.sortedDescending().ifEmpty { listOf(currentMonth) }
    }

    var selectedMonthIndex by remember { mutableStateOf(0) }

    // Reset index when available months change to avoid out-of-bounds
    LaunchedEffect(availableMonths) {
        if (selectedMonthIndex >= availableMonths.size) selectedMonthIndex = 0
    }

    val selectedMonth = availableMonths.getOrElse(selectedMonthIndex) { currentMonth }

    // Collect ONLY records for the selected month
    val selectedMonthRecords by remember(selectedMonth) {
        viewModel.getRecordsByMonth(selectedMonth)
    }.collectAsState(initial = emptyList())

    val allTimeRecords by viewModel.usageHistory.collectAsState()
    val totalAllTime = monthlyTotals.sumOf { it.totalKwh }

    // Overall highest usage day across ALL records (grouped by date, sum kWh per day)
    val overallHighestDay = remember(allTimeRecords) {
        allTimeRecords
            .groupBy { it.date }
            .mapValues { (_, records) -> records.sumOf { it.kWh } }
            .maxByOrNull { it.value }
    }

    val highestDay = selectedMonthRecords.maxByOrNull { it.kWh }
    val lowestDay = selectedMonthRecords.minByOrNull { it.kWh }

    // Group by date
    val dailyData = remember(selectedMonthRecords) {
        selectedMonthRecords
            .groupBy { it.date }
            .map { (date, records) -> date to records.sumOf { it.kWh } }
            .sortedBy { it.first }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            "Monthly Tracking",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            "Your electricity usage month by month.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(20.dp))

        // Summary cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SummaryCard(
                modifier = Modifier.weight(1f),
                label = "All-time total",
                value = String.format("%.1f", totalAllTime),
                unit = "kWh",
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
            SummaryCard(
                modifier = Modifier.weight(1f),
                label = "Highest usage day",
                value = overallHighestDay?.key ?: "-",
                unit = if (overallHighestDay != null)
                    String.format("%.2f kWh", overallHighestDay.value) else "",
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Month navigator
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left arrow = go to OLDER month (higher index)
                IconButton(
                    onClick = { selectedMonthIndex++ },
                    enabled = selectedMonthIndex < availableMonths.lastIndex
                ) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Previous month",
                        tint = if (selectedMonthIndex < availableMonths.lastIndex)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = selectedMonth,
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${availableMonths.size} month(s) recorded",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }

                // Right arrow = go to NEWER month (lower index)
                IconButton(
                    onClick = { selectedMonthIndex-- },
                    enabled = selectedMonthIndex > 0
                ) {
                    Icon(
                        Icons.Default.ArrowForward,
                        contentDescription = "Next month",
                        tint = if (selectedMonthIndex > 0)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Daily bar chart for selected month
        Text(
            "Daily Usage — $selectedMonth",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (dailyData.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant,
                        MaterialTheme.shapes.large
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📊", style = MaterialTheme.typography.displayLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "No data for this month.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            val highestDayDate = dailyData.maxByOrNull { it.second }?.first
            val lowestDayDate = dailyData.minByOrNull { it.second }?.first
            DailyBarChart(
                data = dailyData,
                highestDayDate = highestDayDate,
                lowestDayDate = lowestDayDate
            )
            Spacer(modifier = Modifier.height(8.dp))
            // ── Colour legend
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(start = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(Color(0xFF4CAF50), MaterialTheme.shapes.small)
                    )
                    Text(
                        "Lowest usage day",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(Color(0xFFE53935), MaterialTheme.shapes.small)
                    )
                    Text(
                        "Highest usage day",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        //Records list for selected month ONLY
        Text(
            "Records — $selectedMonth",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (selectedMonthRecords.isEmpty()) {
            Text(
                "No records for this month yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                selectedMonthRecords.forEach { record ->
                    val isHighest = record == highestDay
                    val isLowest = record == lowestDay
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                isHighest -> MaterialTheme.colorScheme.errorContainer
                                isLowest -> MaterialTheme.colorScheme.tertiaryContainer
                                else -> MaterialTheme.colorScheme.surfaceBright
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    record.applianceName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    "📅 ${record.date}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(80.dp))
    }
}

// Daily bar chart
@Composable
fun DailyBarChart(
    data: List<Pair<String, Double>>,
    highestDayDate: String? = null,
    lowestDayDate: String? = null
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val highColor = Color(0xFFE53935)
    val lowColor = Color(0xFF4CAF50)
    val maxKwh = data.maxOfOrNull { it.second } ?: 1.0

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surfaceVariant,
                MaterialTheme.shapes.large
            )
            .padding(16.dp)
    ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            item {
                val barWidthDp = 36.dp
                val spacingDp = 12.dp
                val totalWidth = (barWidthDp + spacingDp) * data.size

                Canvas(
                    modifier = Modifier
                        .width(maxOf(totalWidth, 300.dp))
                        .height(200.dp)
                ) {
                    val chartHeight = size.height
                    val barWidth = barWidthDp.toPx()
                    val spacing = spacingDp.toPx()
                    val bottomPadding = 50f
                    val topPadding = 30f
                    val usableHeight = chartHeight - bottomPadding - topPadding

                    data.forEachIndexed { index, (date, kwh) ->
                        val barHeight = ((kwh / maxKwh) * usableHeight).toFloat()
                        val left = index * (barWidth + spacing) + spacing / 2
                        val top = topPadding + usableHeight - barHeight

                        val barColor = when (date) {
                            highestDayDate -> highColor
                            lowestDayDate -> lowColor
                            else -> primaryColor
                        }
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(left, top),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(6f, 6f)
                        )

                        // kWh value on top of bar
                        drawContext.canvas.nativeCanvas.drawText(
                            String.format("%.1f", kwh),
                            left + barWidth / 2,
                            top - 6f,
                            android.graphics.Paint().apply {
                                color = labelColor.toArgb()
                                textSize = 22f
                                textAlign = android.graphics.Paint.Align.CENTER
                                isAntiAlias = true
                            }
                        )

                        // Day number label below bar
                        val dayLabel = date.split("/").firstOrNull() ?: date
                        drawContext.canvas.nativeCanvas.drawText(
                            dayLabel,
                            left + barWidth / 2,
                            chartHeight - 10f,
                            android.graphics.Paint().apply {
                                color = labelColor.toArgb()
                                textSize = 26f
                                textAlign = android.graphics.Paint.Align.CENTER
                                isAntiAlias = true
                            }
                        )
                    }
                }
            }
        }
    }
}

// ── Summary card
@Composable
fun SummaryCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    unit: String,
    containerColor: Color,
    contentColor: Color
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.75f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                value,
                style = MaterialTheme.typography.displayMedium,
                color = contentColor,
                fontWeight = FontWeight.Bold
            )
            Text(
                unit,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.75f)
            )
        }
    }
}