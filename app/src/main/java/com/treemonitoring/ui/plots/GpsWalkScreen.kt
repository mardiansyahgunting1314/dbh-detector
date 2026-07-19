package com.treemonitoring.ui.plots

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun GpsWalkScreen(onSaved: () -> Unit, onBack: () -> Unit, viewModel: PlotViewModel = viewModel()) {
    val gpsState by viewModel.gpsWalkState.collectAsState()

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }; Text(text = "GPS Walk", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f)) }
        Spacer(modifier = Modifier.height(24.dp))

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = if (gpsState.isRecording) "Recording in progress..." else "Ready to start", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(24.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(text = "${gpsState.waypoints}", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary); Text(text = "Waypoints", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(text = String.format("%.1f", gpsState.distanceMeters), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary); Text(text = "Meters", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (gpsState.isRecording) {
            Button(onClick = { viewModel.addWaypoint() }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Filled.Flag, contentDescription = null); Text("  Mark Waypoint") }
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = { viewModel.toggleRecording() }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) { Text("Stop Recording") }
        } else if (gpsState.waypoints > 0) {
            Button(onClick = { viewModel.resetGpsWalk(); onSaved() }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Filled.LocationOn, contentDescription = null); Text("  Save Walk") }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(onClick = { viewModel.resetGpsWalk() }, modifier = Modifier.fillMaxWidth()) { Text("Discard") }
        } else {
            Button(onClick = { viewModel.toggleRecording() }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Filled.LocationOn, contentDescription = null); Text("  Start Recording") }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(onClick = { viewModel.resetGpsWalk() }, modifier = Modifier.fillMaxWidth()) { Text("Reset") }
        }
    }
}
