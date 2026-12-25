package com.treemonitoring.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.treemonitoring.R
import com.treemonitoring.Settings
import com.treemonitoring.TreeMonitoringApp
import com.treemonitoring.data.Tree
import java.io.File
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@Composable
fun treeApp() = LocalContext.current.applicationContext as TreeMonitoringApp

@Composable
private fun locale(): Locale = LocalConfiguration.current.locales[0]

@Composable
fun number(cm: Double): String = String.format(locale(), "%.1f", cm)

@Composable
fun dateText(millis: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, locale()).format(Date(millis))

@Composable
fun nameOf(tree: Tree) = tree.name ?: stringResource(R.string.unnamed, tree.id)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TitleBar(title: String, onBack: (() -> Unit)?, actions: @Composable RowScope.() -> Unit = {}) = TopAppBar(
    title = { Text(title) },
    navigationIcon = {
        if (onBack != null) IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
        }
    },
    actions = actions
)

/** Both names stay in their own language, so anyone can find theirs. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageButtons(modifier: Modifier = Modifier) {
    val activity = LocalContext.current as? ComponentActivity
    val settings = Settings(LocalContext.current)
    // Java reports Indonesian as "in" on older versions and "id" on newer ones.
    val now = if (locale().language in listOf("in", "id")) "in" else "en"
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf("in" to "Indonesia", "en" to "English").forEach { (code, label) ->
            FilterChip(
                selected = now == code,
                onClick = { if (now != code) { settings.language = code; activity?.recreate() } },
                label = { Text(label, style = MaterialTheme.typography.bodyLarge) },
                modifier = Modifier.heightIn(min = 48.dp)
            )
        }
    }
}

@Composable
fun IconLine(icon: ImageVector, text: String) = Row(
    Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(16.dp)
) {
    Icon(icon, null, Modifier.size(28.dp), tint = MaterialTheme.colorScheme.primary)
    Text(text, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
}

val LineColor = Color(0xFFFFD600)

/** The whole photo with a line on each edge of the trunk. */
@Composable
fun TrunkPhoto(
    file: File, shape: Float, left: Double?, right: Double?, description: String,
    maxHeight: Dp, modifier: Modifier = Modifier
) {
    Box(Modifier.fillMaxWidth().heightIn(max = maxHeight), contentAlignment = Alignment.Center) {
        Box(Modifier.aspectRatio(shape).clip(RoundedCornerShape(12.dp)).then(modifier)) {
            AsyncImage(file, description, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
            if (left != null && right != null) Canvas(Modifier.fillMaxSize()) {
                val y = size.height / 2
                for (edge in listOf(left, right)) {
                    val x = (edge * size.width).toFloat()
                    // Dark under yellow stays visible on any bark and in sunlight.
                    drawLine(Color.Black, Offset(x, 0f), Offset(x, size.height), 4.dp.toPx())
                    drawLine(LineColor, Offset(x, 0f), Offset(x, size.height), 2.dp.toPx())
                    drawCircle(Color.Black, 11.dp.toPx(), Offset(x, y))
                    drawCircle(LineColor, 9.dp.toPx(), Offset(x, y))
                }
            }
        }
    }
}
