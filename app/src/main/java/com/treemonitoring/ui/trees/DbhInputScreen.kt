package com.treemonitoring.ui.trees

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DbhInputScreen(treeId: String, onSaved: () -> Unit, onBack: () -> Unit) {
    var dbhCm by remember { mutableStateOf("") }; var heightM by remember { mutableStateOf("") }; var canopyM by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }; Text(text = "DBH Measurements", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f)) }
        Text(text = "Tree ID: $treeId", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "Enter the latest measurements for this tree.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(20.dp))
        OutlinedTextField(value = dbhCm, onValueChange = { dbhCm = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("DBH (cm)") }, supportingText = { Text("Diameter at Breast Height") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(value = heightM, onValueChange = { heightM = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Height (m)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(value = canopyM, onValueChange = { canopyM = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Canopy Diameter (m)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onSaved, modifier = Modifier.fillMaxWidth(), enabled = dbhCm.isNotBlank() && heightM.isNotBlank() && canopyM.isNotBlank()) { Text("Save Measurements") }
    }
}
