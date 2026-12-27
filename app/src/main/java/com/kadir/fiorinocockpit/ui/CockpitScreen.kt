package com.kadir.fiorinocockpit.ui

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kadir.fiorinocockpit.model.CockpitUiState
import com.kadir.fiorinocockpit.model.DataSourceMode

@Composable
fun CockpitScreen(
    state: CockpitUiState,
    onRequestLocationPermission: () -> Unit,
    onToggleSimulation: () -> Unit,
    modifier: Modifier = Modifier
) {
    var lightsOn by remember { mutableStateOf(false) }

    val bgColor = if (lightsOn) Color(0xFF070A10) else Color(0xFF0B0F17)
    val cardColor = Color(0xFF151C28)
    val accentColor = if (state.dataSourceMode == DataSourceMode.SIMULATION) {
        Color(0xFFFFA000)
    } else {
        Color(0xFF00E5FF)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "FIORINO COCKPIT",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = state.statusMessage,
                    color = accentColor,
                    fontSize = 13.sp
                )
            }

            Box(
                modifier = Modifier
                    .background(cardColor, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (state.dataSourceMode == DataSourceMode.SIMULATION) "SIM" else "GPS",
                    color = accentColor,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = cardColor),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LiveFiorinoCar(
                    speedKmh = state.speedKmh,
                    lightsOn = lightsOn
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${state.speedKmh}",
                    color = Color.White,
                    fontSize = 76.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "KM/H",
                    color = Color(0xFF9AA5B4),
                    fontSize = 16.sp,
                    letterSpacing = 2.sp
                )
                state.gpsAccuracyMeters?.let { acc ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Hassasiyet: ±${acc.toInt()} m",
                        color = Color(0xFF7B8794),
                        fontSize = 12.sp
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricCard(
                title = "RPM",
                value = state.rpm?.toString() ?: "--",
                modifier = Modifier.weight(1f),
                containerColor = cardColor
            )
            MetricCard(
                title = "ISI",
                value = state.coolantTempC?.let { "$it°C" } ?: "--",
                modifier = Modifier.weight(1f),
                containerColor = cardColor
            )
            MetricCard(
                title = "AKÜ",
                value = state.batteryVoltage?.let { String.format("%.1fV", it) } ?: "--",
                modifier = Modifier.weight(1f),
                containerColor = cardColor
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!state.hasLocationPermission) {
                    Button(
                        onClick = onRequestLocationPermission,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("GPS İzni Ver")
                    }
                }
                Button(
                    onClick = onToggleSimulation,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (state.isSimulationActive) "Simülasyonu Durdur" else "Simülasyon")
                }
            }

            OutlinedButton(
                onClick = { lightsOn = !lightsOn },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (lightsOn) "Farları Kapat" else "Farları Aç")
            }
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                color = Color(0xFF9AA5B4),
                style = MaterialTheme.typography.labelMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
