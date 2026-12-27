package com.example.a209470_sadiq_drnorizal_project1

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Screen 3: Summary. Reads BOTH the profile and the appliances from the shared ViewModel.

@Composable
fun SummaryScreen(
    viewModel: SolarViewModel,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onHome: () -> Unit,
) {
    val profile by viewModel.profile.collectAsState()
    val appliances by viewModel.appliances.collectAsState()
    val usage = appliances.totalDailyKwh()

    ScreenScaffold(title = "Solar Summary", onBack = onBack) {
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Hello, ${profile.name}!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    "${profile.place}, ${profile.city}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                InfoRow("Panels", "${profile.panelCount} × ${profile.panelWatt} W")
                InfoRow("System size", "%.2f kW".format(profile.systemKw))
                InfoRow("Est. daily energy", "%.1f kWh".format(profile.dailyKwh))
                InfoRow("Days generating", "${profile.daysRunning}")
                InfoRow("Total energy", "%.1f kWh".format(profile.totalKwh))
                InfoRow("Money saved", "RM %.2f".format(profile.savingsRm))
                InfoRow("Appliances added", "${appliances.size}")
                InfoRow("Home usage per day", "%.2f kWh".format(usage))
                InfoRow(
                    "Solar coverage",
                    if (appliances.isEmpty()) "--"
                    else "%.0f%%".format(coveragePercent(profile.dailyKwh, usage)),
                )
                Text(
                    "Estimate assumes ${profile.sunHours} peak sun hours per day " +
                            "and RM %.2f per kWh. Change these in Solar Manager.".format(profile.tariffRm),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        ExpandableTipCard()

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = onEdit,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
            ) { Text("Edit Details") }
            Button(
                onClick = onHome,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
            ) { Text("Back to Home") }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
