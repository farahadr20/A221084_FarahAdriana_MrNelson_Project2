package com.example.a221084_farahadriana_mrnelson_project2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.a221084_farahadriana_mrnelson_project2.AppViewModel
import com.example.a221084_farahadriana_mrnelson_project2.data.AppliancesData
import com.example.a221084_farahadriana_mrnelson_project2.data.UsageRecord

@Composable
fun EditApplianceScreen(
    appliance: AppliancesData,
    viewModel: AppViewModel,
    onBack: () -> Unit
) {
    //pre-fill fields with existing values
    var nameInput by remember { mutableStateOf(appliance.name)}
    var wattInput by remember { mutableStateOf(appliance.watt.toString())}
    var showError by remember { mutableStateOf(false) }
    var saveSuccess by remember { mutableStateOf(false) }

    Column (
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground)
            }
            Text("Edit Appliance", style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(start = 8.dp))
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text("Update appliance name or wattage.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it; showError = false; saveSuccess = false },
                    label = { Text("Appliance Name", style = MaterialTheme.typography.labelSmall) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    isError = showError && nameInput.isBlank(),
                    shape = MaterialTheme.shapes.medium
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = wattInput,
                    onValueChange = { wattInput = it.filter { c -> c.isDigit() }; showError = false; saveSuccess = false },
                    label = { Text("Wattage", style = MaterialTheme.typography.labelSmall) },
                    suffix = { Text("W") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    isError = showError && wattInput.isBlank(),
                    shape = MaterialTheme.shapes.medium
                )

                if (showError) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Please fill in both fields.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (nameInput.isNotBlank() && wattInput.isNotBlank()) {
                            // Copy the existing appliance but with updated name/watt
                            viewModel.updateAppliance(
                                appliance.copy(
                                    name = nameInput.trim(),
                                    watt = wattInput.toIntOrNull() ?: appliance.watt
                                )
                            )
                            saveSuccess = true
                        } else {
                            showError = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("Save Changes", style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold)
                }

                if (saveSuccess) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("✓ Appliance updated!", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                        Text("Back to Appliances")
                    }
                }
            }
        }
    }
}
@Composable
fun EditUsageScreen(
    record: UsageRecord,
    viewModel: AppViewModel,
    onBack: () -> Unit
) {
    val applianceList by viewModel.appliances.collectAsState()

    var selectedAppliance by remember { mutableStateOf(record.applianceName) }
    var hourUsed by remember { mutableStateOf("") }  // we don't store hours, only kWh
    var selectedDate by remember { mutableStateOf(record.date) }
    var showError by remember { mutableStateOf(false) }
    var saveSuccess by remember { mutableStateOf(false) }

    val selectedWatt = applianceList.find { it.name == selectedAppliance }?.watt ?: 0
    val totalKwh = if (selectedWatt > 0 && hourUsed.isNotEmpty())
        (selectedWatt * (hourUsed.toDoubleOrNull() ?: 0.0)) / 1000.0
    else record.kWh  // keep original kWh if hour not re-entered

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground)
            }
            Text("Edit Usage Record", style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(start = 8.dp))
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text("Update hours or date for this record.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(24.dp))

        // Show current values as reference
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = MaterialTheme.shapes.large
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Current record", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                Text("${record.applianceName} · ${record.date} · ${String.format("%.2f", record.kWh)} kWh",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {

                // Re-enter hours to recalculate
                Text("New Hours Used", style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(start = 3.dp))
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = hourUsed,
                    onValueChange = { hourUsed = it; showError = false; saveSuccess = false },
                    label = { Text("Hours", style = MaterialTheme.typography.labelSmall) },
                    placeholder = { Text("Leave blank to keep current kWh") },
                    suffix = { Text("h") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Recalculated kWh preview
                Text("kWh: ${String.format("%.2f", totalKwh)}",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        // Keep the same id — Room will UPDATE the existing row
                        viewModel.updateUsageRecord(
                            record.copy(kWh = totalKwh, date = selectedDate)
                        )
                        saveSuccess = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("Save Changes", style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold)
                }

                if (saveSuccess) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("✓ Record updated!", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                        Text("Back to Usage")
                    }
                }
            }
        }
    }
}