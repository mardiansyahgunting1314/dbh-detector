package com.treemonitoring.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.treemonitoring.data.model.HealthStatus
import com.treemonitoring.ui.theme.Green40
import com.treemonitoring.ui.theme.Red40
import com.treemonitoring.ui.theme.Earth40
import com.treemonitoring.ui.theme.Blue40

@Composable
fun HealthBadge(status: HealthStatus, modifier: Modifier = Modifier) {
    val (label, bgColor, textColor) = when (status) {
        HealthStatus.HEALTHY -> Triple("Healthy", Green40.copy(alpha = 0.12f), Green40)
        HealthStatus.MILD_CONCERN -> Triple("Mild", Blue40.copy(alpha = 0.12f), Blue40)
        HealthStatus.MODERATE_CONCERN -> Triple("Moderate", Earth40.copy(alpha = 0.12f), Earth40)
        HealthStatus.SEVERE_CONCERN -> Triple("Severe", Red40.copy(alpha = 0.12f), Red40)
        HealthStatus.CRITICAL -> Triple("Critical", Color(0xFFB71C1C).copy(alpha = 0.12f), Color(0xFFB71C1C))
    }
    Surface(modifier = modifier, shape = RoundedCornerShape(16.dp), color = bgColor) {
        Text(text = label, color = textColor, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
    }
}
