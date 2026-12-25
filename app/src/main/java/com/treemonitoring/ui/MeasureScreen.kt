package com.treemonitoring.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.treemonitoring.R
import com.treemonitoring.measure.TreePhoto
import kotlin.math.abs

@Composable
fun MeasureScreen(onSaved: () -> Unit, onBack: () -> Unit) {
    val model: MeasureViewModel = viewModel()
    val photo = model.photo
    when {
        photo != null -> ResultScreen(model, photo, onSaved)
        model.working -> Surface(Modifier.fillMaxSize()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
                Text(stringResource(R.string.working), style = MaterialTheme.typography.bodyLarge)
            }
        }
        else -> CameraScreen(model.failed, model::onPhoto, onBack)
    }
}

@Composable
private fun ResultScreen(model: MeasureViewModel, photo: TreePhoto, onSaved: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    val cm = model.dbh
    // Back returns to the camera, one step, not out of the measurement.
    BackHandler { model.retake() }
    val low = typingOnLowScreen()
    Scaffold(
        topBar = { if (!low) TitleBar(stringResource(R.string.result), onBack = { model.retake() }) },
        bottomBar = {
            if (!low) Box(Modifier.fillMaxWidth().safeBottom().padding(16.dp, 8.dp), contentAlignment = Alignment.Center) {
                Button(
                    onClick = { if (model.save(name, note)) onSaved() }, enabled = cm != null,
                    modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth().heightIn(min = 56.dp)
                ) { Text(stringResource(R.string.save), style = MaterialTheme.typography.titleMedium) }
            }
        }
    ) { padding ->
        TwoPanes(
            Modifier.padding(padding).consumeWindowInsets(padding).imePadding(),
            photo = { high ->
                TrunkPhoto(
                    photo.file, photo.width.toFloat() / photo.height, model.left, model.right,
                    stringResource(R.string.photo_lines), high,
                    Modifier.pointerInput(photo) {
                        // A drag anywhere moves the nearest line, so the finger need not cover it.
                        var leftLine = true
                        detectHorizontalDragGestures(onDragStart = { at ->
                            val x = at.x / size.width
                            leftLine = abs(x - model.left) <= abs(x - model.right)
                        }) { change, by ->
                            change.consume()
                            model.move(leftLine, by.toDouble() / size.width)
                        }
                    }
                )
            },
            text = {
                if (cm != null) {
                    Text(stringResource(R.string.about_cm, number(cm)), style = MaterialTheme.typography.displaySmall)
                    Text(stringResource(R.string.estimate), style = MaterialTheme.typography.bodyLarge)
                    Text(stringResource(R.string.result_ok), style = MaterialTheme.typography.bodyLarge)
                } else {
                    Text(
                        stringResource(R.string.result_none), style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                    Text(stringResource(R.string.result_none_text), style = MaterialTheme.typography.bodyLarge)
                    Text(stringResource(R.string.drag_both), style = MaterialTheme.typography.bodyLarge)
                }
                OutlinedButton(model::retake, Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Icon(Icons.Filled.PhotoCamera, null)
                    Text("  " + stringResource(R.string.retake))
                }
                OutlinedTextField(
                    name, { name = it }, Modifier.fillMaxWidth(), singleLine = true,
                    label = { Text(stringResource(R.string.name_label)) },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                )
                OutlinedTextField(
                    note, { note = it }, Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.note_label)) },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                )
            }
        )
    }
}
