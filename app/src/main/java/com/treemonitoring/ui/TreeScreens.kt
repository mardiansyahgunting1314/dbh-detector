package com.treemonitoring.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.treemonitoring.R
import com.treemonitoring.data.Tree
import java.io.File
import kotlinx.coroutines.launch

@Composable
fun TreeListScreen(
    message: Int, onMessageShown: () -> Unit,
    onMeasure: () -> Unit, onTree: (Long) -> Unit, onData: () -> Unit, onAbout: () -> Unit
) {
    val trees by treeApp().store.trees.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    LaunchedEffect(message) {
        if (message != 0) {
            onMessageShown.let { snackbar.showSnackbar(context.getString(message)); it() }
        }
    }
    Scaffold(
        topBar = {
            TitleBar(stringResource(R.string.app_name), null) {
                IconButton(onClick = onData) { Icon(Icons.Filled.Save, stringResource(R.string.data)) }
                IconButton(onClick = onAbout) { Icon(Icons.Filled.Info, stringResource(R.string.about)) }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onMeasure,
                // The button hides its text from screen readers, so the icon carries the name.
                icon = { Icon(Icons.Filled.PhotoCamera, stringResource(R.string.measure_tree)) },
                text = { Text(stringResource(R.string.measure_tree), style = MaterialTheme.typography.titleMedium) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { padding ->
        val all = trees
        when {
            all == null -> Unit
            all.isEmpty() -> Column(
                Modifier.padding(padding).fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Filled.Park, null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
                Text(stringResource(R.string.no_trees_title), style = MaterialTheme.typography.titleLarge)
                Text(
                    stringResource(R.string.no_trees_text), textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            else -> LazyVerticalGrid(
                GridCells.Adaptive(320.dp), Modifier.padding(padding).fillMaxSize(),
                // Room for the button below the last card.
                contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 96.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(all, key = { it.id }) { TreeCard(it) { onTree(it.id) } }
            }
        }
    }
}

@Composable
private fun TreeCard(tree: Tree, onClick: () -> Unit) = Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
    Row(
        Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(Modifier.size(64.dp).clip(RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
            if (tree.photo == null) Icon(Icons.Filled.Park, null, tint = MaterialTheme.colorScheme.primary)
            else AsyncImage(File(tree.photo), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.cm, number(tree.dbhCm)), style = MaterialTheme.typography.titleLarge)
            Text(nameOf(tree), style = MaterialTheme.typography.bodyLarge)
            Text(
                dateText(tree.measuredAt), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun TreeScreen(id: Long, onDeleted: () -> Unit, onBack: () -> Unit) {
    val app = treeApp()
    val trees by app.store.trees.collectAsStateWithLifecycle()
    val tree = trees?.find { it.id == id }
    var asking by rememberSaveable { mutableStateOf(false) }
    Scaffold(topBar = {
        TitleBar(tree?.let { nameOf(it) }.orEmpty(), onBack) {
            IconButton(onClick = { asking = true }) { Icon(Icons.Filled.Delete, stringResource(R.string.delete)) }
        }
    }) { padding ->
        if (tree != null) TwoPanes(
            Modifier.padding(padding),
            photo = {
                val file = tree.photo?.let(::File)?.takeIf { it.exists() }
                if (file != null) {
                    val shape = remember(file) { photoShape(file) }
                    TrunkPhoto(file, shape, tree.left, tree.right, stringResource(R.string.tree_photo), it)
                }
            },
            text = {
                Text(stringResource(R.string.about_cm, number(tree.dbhCm)), style = MaterialTheme.typography.displaySmall)
                if (tree.left != null) Text(stringResource(R.string.estimate), style = MaterialTheme.typography.bodyLarge)
                tree.note?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
                Text(dateText(tree.measuredAt), style = MaterialTheme.typography.bodyMedium)
            }
        )
    }
    if (asking && tree != null) AlertDialog(
        onDismissRequest = { asking = false },
        text = { Text(stringResource(R.string.delete_question)) },
        confirmButton = {
            TextButton(onClick = { asking = false; app.scope.launch { app.store.delete(tree) }; onDeleted() }) {
                Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = { asking = false }) { Text(stringResource(R.string.cancel)) } }
    )
}
