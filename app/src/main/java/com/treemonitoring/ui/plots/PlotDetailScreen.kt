package com.treemonitoring.ui.plots

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.treemonitoring.ui.components.MapPlaceholder
import com.treemonitoring.ui.components.TreeCard

@Composable
fun PlotDetailScreen(plotId: String, onTreeClick: (String) -> Unit, onRemeasure: () -> Unit, onBack: () -> Unit, viewModel: PlotViewModel = viewModel()) {
    val state by viewModel.plotDetailState.collectAsState()
    LaunchedEffect(plotId) { viewModel.loadPlotDetail(plotId) }
    val plot = state.plot
    if (plot == null) { Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) { Text("Plot not found", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error) }; return }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }; Text(text = plot.name, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f)) }
            Text(text = plot.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(text = "${plot.areaHa} ha", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary); Text(text = "${plot.treeCount} trees", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary) }
            Spacer(modifier = Modifier.height(12.dp))
            MapPlaceholder(latitude = plot.centerLatitude, longitude = plot.centerLongitude, label = plot.name)
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onRemeasure, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Filled.LocationOn, contentDescription = null); Text("  Start GPS Walk") }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "Trees in this Plot", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
        }
        items(state.trees, key = { it.id }) { tree -> TreeCard(tree = tree, onClick = { onTreeClick(tree.id) }) }
    }
}
