package com.treemonitoring.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import android.system.ErrnoException
import android.system.Os
import android.system.OsConstants
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.treemonitoring.R
import com.treemonitoring.Settings
import com.treemonitoring.TreeMonitoringApp
import com.treemonitoring.data.Tree
import com.treemonitoring.data.exportName
import com.treemonitoring.data.fingerprint
import com.treemonitoring.data.resetAllowed
import com.treemonitoring.data.verifyExport
import com.treemonitoring.data.writeExport
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream
import java.util.Date
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** What the last export or reset came to. [text] is a string that may name [file]. */
data class Outcome(val text: Int, val bad: Boolean, val file: String = "", val missingPhotos: Int = 0)

class DataViewModel(app: Application) : AndroidViewModel(app) {
    private val treeApp = app as TreeMonitoringApp
    private val settings = Settings(app)
    private var job: Job? = null

    /** Trees done so far, or null when nothing runs. */
    var done by mutableStateOf<Int?>(null); private set
    var outcome by mutableStateOf<Outcome?>(null); private set
    /** A finished ZIP waiting for the share sheet. */
    var toShare by mutableStateOf<Intent?>(null)
    private var savedMark by mutableStateOf(settings.exportMark)
    val savedFile: String get() = settings.exportFile.orEmpty()

    fun canReset(trees: List<Tree>) = done == null && resetAllowed(trees, savedMark)

    /** Writes to the place the person picked, then reads it back before reset opens. */
    fun saveTo(uri: Uri) = run {
        val trees = treeApp.store.trees.value.orEmpty()
        val files = treeApp.contentResolver
        var kept = false
        try {
            val written = (files.openOutputStream(uri, "wt") ?: throw IOException("no stream")).use {
                checkSpace(it, trees)
                writeExport(it, trees) { n -> ensureActive(); progress(n) }
            }
            val good = (files.openInputStream(uri) ?: throw IOException("no stream")).use {
                verifyExport(it, written) { ensureActive() }
            }
            if (!good) throw IOException("the saved file differs")
            val name = files.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { if (it.moveToFirst()) it.getString(0) else null } ?: "ZIP"
            val mark = fingerprint(trees)
            ensureActive()
            // From here a cancel comes too late: the file stays, so that reset never opens without it.
            withContext(NonCancellable + Dispatchers.Main) {
                settings.exportFile = name
                settings.exportMark = mark
                savedMark = mark
                kept = true
                outcome = Outcome(R.string.export_saved, false, name, written.missingPhotos)
            }
            outcome
        } catch (e: Exception) {
            // No half file is left that could pass for a backup.
            if (!kept) try { DocumentsContract.deleteDocument(files, uri) } catch (x: Exception) { Log.w(TAG, "Not deleted", x) }
            throw e
        }
    }

    /** Makes a ZIP for another app. That the file arrives cannot be known, so this never opens reset. */
    fun share() = run {
        val trees = treeApp.store.trees.value.orEmpty()
        val folder = File(treeApp.cacheDir, "export")
        folder.deleteRecursively()
        folder.mkdirs()
        val file = File(folder, exportName(Date()))
        try {
            val written = file.outputStream().use {
                checkSpace(it, trees)
                writeExport(it, trees) { n -> ensureActive(); progress(n) }
            }
            if (!file.inputStream().use { verifyExport(it, written) { ensureActive() } }) throw IOException("bad file")
            val uri = FileProvider.getUriForFile(treeApp, treeApp.packageName + ".files", file)
            withContext(Dispatchers.Main) {
                toShare = Intent(Intent.ACTION_SEND).setType("application/zip").putExtra(Intent.EXTRA_STREAM, uri)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    .also { it.clipData = android.content.ClipData.newRawUri(file.name, uri) }
            }
            if (written.missingPhotos == 0) null
            else Outcome(R.string.export_ready, false, file.name, written.missingPhotos)
        } catch (e: Exception) {
            file.delete()
            throw e
        }
    }

    fun cancel() { job?.cancel() }

    fun reset(onDone: () -> Unit) {
        val mark = savedMark ?: return
        if (done != null) return
        // Outlives the screen, so the photos go together with the trees.
        treeApp.scope.launch {
            if (treeApp.store.reset(mark)) {
                settings.exportMark = null
                savedMark = null
                File(treeApp.cacheDir, "export").deleteRecursively()
                onDone()
            } else outcome = Outcome(R.string.export_first, true)
        }
    }

    private fun progress(n: Int) { if (done != n) done = n }

    private fun run(work: suspend CoroutineScope.() -> Outcome?) {
        if (done != null) return
        done = 0
        outcome = null
        job = viewModelScope.launch {
            outcome = try {
                withContext(Dispatchers.IO, work)
            } catch (e: CancellationException) {
                done = null
                if (outcome == null) outcome = Outcome(R.string.export_cancelled, false)
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Export failed", e)
                Outcome(if (e.isDiskFull()) R.string.export_full else R.string.export_failed, true)
            }
            done = null
        }
    }

    /**
     * Stops before the storage runs out: once it is truly full, Android's own file service dies
     * and takes the app with it, so no message could be shown.
     */
    private fun checkSpace(out: OutputStream, trees: List<Tree>) {
        val file = out as? FileOutputStream ?: return
        val space = try { Os.fstatvfs(file.fd) } catch (e: ErrnoException) { return }
        val needed = trees.sumOf { t -> t.photo?.let { File(it).length() } ?: 0L } + SPARE_BYTES
        // Places that do not report their size are simply tried.
        if (space.f_blocks > 0 && space.f_bavail * space.f_frsize < needed) {
            throw ErrnoException("checkSpace", OsConstants.ENOSPC)
        }
    }

    private fun Throwable.isDiskFull(): Boolean =
        generateSequence(this) { it.cause }.any { it is ErrnoException && it.errno == OsConstants.ENOSPC }

    private companion object { const val TAG = "Export"; const val SPARE_BYTES = 50_000_000L }
}
