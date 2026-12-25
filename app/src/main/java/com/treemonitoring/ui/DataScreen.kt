package com.treemonitoring.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.treemonitoring.R
import com.treemonitoring.data.exportName
import java.util.Date

@Composable
fun DataScreen(onReset: () -> Unit, onBack: () -> Unit) {
    val model: DataViewModel = viewModel()
    val context = LocalContext.current
    val trees by treeApp().store.trees.collectAsStateWithLifecycle()
    val all = trees.orEmpty()
    val done = model.done
    val ready = done == null && all.isNotEmpty()
    val canReset = model.canReset(all)
    var asking by rememberSaveable { mutableStateOf(false) }
    var noPicker by rememberSaveable { mutableStateOf(false) }
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) model.saveTo(uri)
    }
    LaunchedEffect(model.toShare) {
        model.toShare?.let { model.toShare = null; context.startActivity(Intent.createChooser(it, null)) }
    }

    Scaffold(topBar = { TitleBar(stringResource(R.string.data), onBack) }) { padding ->
        Page(Modifier.padding(padding)) {
            Heading(R.string.export_title)
            Text(
                if (all.isEmpty()) stringResource(R.string.export_empty) else stringResource(R.string.export_text, all.size),
                style = MaterialTheme.typography.bodyLarge
            )
            val wide = Modifier.fillMaxWidth().heightIn(min = 56.dp)
            Button({
                try { noPicker = false; pick.launch(exportName(Date())) } catch (e: ActivityNotFoundException) { noPicker = true }
            }, wide, enabled = ready) {
                Icon(Icons.Filled.Save, null); Text("  " + stringResource(R.string.export_save))
            }
            OutlinedButton({ model.share() }, wide, enabled = ready) {
                Icon(Icons.Filled.Share, null); Text("  " + stringResource(R.string.export_share))
            }
            if (done != null) {
                Text(
                    if (done < all.size) stringResource(R.string.export_working, done + 1, all.size)
                    else stringResource(R.string.export_checking),
                    style = MaterialTheme.typography.bodyLarge
                )
                LinearProgressIndicator({ done.toFloat() / all.size.coerceAtLeast(1) }, Modifier.fillMaxWidth())
                TextButton(model::cancel, Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.cancel)) }
            }
            if (noPicker) Text(stringResource(R.string.export_failed), color = MaterialTheme.colorScheme.error)
            model.outcome?.let {
                val color = if (it.bad) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                Text(stringResource(it.text, it.file), color = color, style = MaterialTheme.typography.bodyLarge)
                if (it.missingPhotos > 0) Text(
                    stringResource(R.string.export_missing, it.missingPhotos),
                    color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyLarge
                )
            }

            Heading(R.string.reset_title)
            Text(
                stringResource(if (canReset) R.string.reset_text else R.string.export_first),
                style = MaterialTheme.typography.bodyLarge
            )
            Button(
                { asking = true }, wide, enabled = canReset,
                colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.onError)
            ) { Icon(Icons.Filled.DeleteForever, null); Text("  " + stringResource(R.string.reset_title)) }
        }
    }
    if (asking && canReset) AlertDialog(
        onDismissRequest = { asking = false },
        title = { Text(stringResource(R.string.reset_title)) },
        text = { Text(stringResource(R.string.reset_question, all.size, model.savedFile)) },
        confirmButton = {
            TextButton({ asking = false; model.reset(onReset) }) {
                Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton({ asking = false }) { Text(stringResource(R.string.cancel)) } }
    )
}
