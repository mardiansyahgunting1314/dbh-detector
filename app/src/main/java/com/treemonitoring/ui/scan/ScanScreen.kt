package com.treemonitoring.ui.scan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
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
import com.treemonitoring.ui.components.CameraPreview

@Composable
fun ScanScreen(onDetectionComplete: (String) -> Unit, onBack: () -> Unit, viewModel: ScanViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val capturedImageUri by viewModel.capturedImageUri.collectAsState()

    when (val state = uiState) {
        is ScanUiState.Result -> {
            LaunchedEffect(state.tree.id) { onDetectionComplete(state.tree.id) }
        }
        else -> {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                    Text(text = "Scan Tree", style = MaterialTheme.typography.headlineLarge)
                }
                Text(text = "Take a photo to identify tree species and health", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(24.dp))
                when (state) {
                    is ScanUiState.Idle, is ScanUiState.Capturing -> CameraPreview(
                        imageUri = capturedImageUri,
                        onCapture = {
                            viewModel.startCapture()
                            viewModel.analyzeImage("mock_capture_${System.currentTimeMillis()}")
                        },
                        onPickFromGallery = {
                            viewModel.analyzeImage("mock_gallery_${System.currentTimeMillis()}")
                        }
                    )
                    is ScanUiState.Analyzing -> Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(text = "Analyzing tree...", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = "Identifying species and health status", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    is ScanUiState.Error -> Text(
                        text = "Error: ${state.message}",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    else -> {}
                }
            }
        }
    }
}
