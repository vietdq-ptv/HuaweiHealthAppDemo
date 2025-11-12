package com.ptv.ihealth.ui.screen.healthdata

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.huawei.hms.hihealth.data.DataType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthDataScreen(
    healthDataState: HealthDataUiState,
    onRefresh: () -> Unit,
    onOpenMenu: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Health Data") },
                navigationIcon = {
                    IconButton(onClick = onOpenMenu) {
                        Icon(Icons.Default.Menu, contentDescription = "Open Menu")
                    }
                }
            )
        },
        content = { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Top
            ) {
                Button(onClick = onRefresh) {
                    Text("Fetch Health Data")
                }

                Spacer(modifier = Modifier.height(16.dp))

                when (healthDataState) {
                    HealthDataUiState.Idle -> Text("Empty data. Please fetch data.")
                    HealthDataUiState.Loading -> CircularProgressIndicator()
                    is HealthDataUiState.Success -> {
                        val data = healthDataState.data

                        // Steps
                        val steps = data[DataType.DT_CONTINUOUS_STEPS_TOTAL.name] ?: "N/A"
                        Text("Steps: $steps")

                        // Heart Rate
                        val heartRate = data[DataType.DT_INSTANTANEOUS_HEART_RATE.name] ?: "N/A"
                        Text("Heart Rate: $heartRate bpm")

                        // Weight
                        val weight = data[DataType.DT_INSTANTANEOUS_BODY_WEIGHT.name] ?: "N/A"
                        Text("Weight: $weight kg")

                        // Height
                        val height = data[DataType.DT_INSTANTANEOUS_HEIGHT.name] ?: "N/A"
                        Text("Height: $height cm")
                    }

                    is HealthDataUiState.Error -> Text("Error: ${healthDataState.message}")
                }
            }
        }
    )
}

@Composable
private fun HealthDataRow(label: String, value: Any?) {
    Column(
        modifier = Modifier
            .padding(vertical = 8.dp, horizontal = 4.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value?.toString() ?: "—",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
