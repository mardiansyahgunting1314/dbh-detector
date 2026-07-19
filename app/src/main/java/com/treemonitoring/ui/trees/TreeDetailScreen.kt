package com.treemonitoring.ui.trees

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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.SquareFoot
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.treemonitoring.ui.components.HealthBadge
import com.treemonitoring.ui.components.MapPlaceholder

@Composable
fun TreeDetailScreen(treeId: String, onDbhClick: () -> Unit, onHealthHistoryClick: () -> Unit, onBack: () -> Unit, viewModel: TreeViewModel = viewModel()) {
    val state by viewModel.treeDetailState.collectAsState()
    LaunchedEffect(treeId) { viewModel.loadTreeDetail(treeId) }
    val tree = state.tree

    if (tree == null) { Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) { Text("Tree not found", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error) }; return }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            Text(text = tree.commonName, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            HealthBadge(status = tree.healthStatus)
        }
        Text(text = tree.species, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = "Tree ID: ${tree.id}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
        Spacer(modifier = Modifier.height(20.dp))
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Filled.Straighten, contentDescription = null, modifier = Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary); Text("DBH", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant); Text("${tree.dbhCm} cm", style = MaterialTheme.typography.titleMedium) }
                Column(horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Filled.SquareFoot, contentDescription = null, modifier = Modifier.size(24.dp), tint = MaterialTheme.colorScheme.secondary); Text("Height", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant); Text("${tree.heightM} m", style = MaterialTheme.typography.titleMedium) }
                Column(horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Filled.SquareFoot, contentDescription = null, modifier = Modifier.size(24.dp), tint = MaterialTheme.colorScheme.tertiary); Text("Canopy", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant); Text("${tree.canopyDiameterM} m", style = MaterialTheme.typography.titleMedium) }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) { Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant); Spacer(modifier = Modifier.size(8.dp)); Column { Text("Last Assessed", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant); Text(tree.lastAssessed, style = MaterialTheme.typography.bodyMedium) } } }
        Spacer(modifier = Modifier.height(12.dp))
        MapPlaceholder(latitude = tree.latitude, longitude = tree.longitude, label = tree.commonName)
        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = onDbhClick, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Filled.Straighten, contentDescription = null); Text("  Update DBH Measurements") }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(onClick = onHealthHistoryClick, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Filled.History, contentDescription = null); Text("  View Health History") }
    }
}
