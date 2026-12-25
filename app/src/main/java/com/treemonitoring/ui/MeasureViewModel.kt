package com.treemonitoring.ui

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.treemonitoring.TreeMonitoringApp
import com.treemonitoring.data.Tree
import com.treemonitoring.measure.CameraFacts
import com.treemonitoring.measure.TreePhoto
import com.treemonitoring.measure.dbhCm
import com.treemonitoring.measure.focalPerLongSide
import com.treemonitoring.measure.keepPhoto
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Holds one measurement, also while the screen rotates or changes language. */
class MeasureViewModel(app: Application) : AndroidViewModel(app) {
    private val treeApp = app as TreeMonitoringApp

    var working by mutableStateOf(false); private set
    var failed by mutableStateOf(false); private set
    var photo by mutableStateOf<TreePhoto?>(null); private set
    var left by mutableStateOf(0.0); private set
    var right by mutableStateOf(0.0); private set

    // Without a found trunk there is no number until the person has placed each line.
    private var leftSet by mutableStateOf(false)
    private var rightSet by mutableStateOf(false)
    private var focal = 0.0
    private var saved = false
    @Volatile private var gone = false

    val dbh: Double?
        get() = photo?.takeIf { leftSet && rightSet }?.let { dbhCm(left, right, it.width, it.height, focal) }

    fun onPhoto(raw: File, camera: CameraFacts) {
        working = true
        failed = false
        viewModelScope.launch {
            try {
                // Not cancellable: when the screen is left meanwhile, the kept file is still deleted.
                val p = withContext(NonCancellable + Dispatchers.Default) {
                    keepPhoto(treeApp, raw).also { if (gone) it.file.delete() }
                }
                focal = focalPerLongSide(camera, p.width, p.height) ?: error("no focal length")
                left = p.edges?.left ?: 0.3
                right = p.edges?.right ?: 0.7
                leftSet = p.edges != null
                rightSet = p.edges != null
                photo = p
            } catch (e: Exception) {
                Log.w("Measure", "Photo not usable", e)
                failed = true
            }
            working = false
        }
    }

    /** Moves one line by a fraction of the photo's width; the lines never cross. */
    fun move(leftLine: Boolean, by: Double) {
        if (leftLine) { left = (left + by).coerceAtMost(right - GAP).coerceAtLeast(0.0); leftSet = true }
        else { right = (right + by).coerceAtLeast(left + GAP).coerceAtMost(1.0); rightSet = true }
    }

    fun retake() {
        photo?.file?.delete()
        photo = null
    }

    fun save(name: String, note: String): Boolean {
        val p = photo ?: return false
        val cm = dbh ?: return false
        if (saved) return false
        saved = true
        val tree = Tree(
            dbhCm = cm, name = name.trim().ifEmpty { null }, note = note.trim().ifEmpty { null },
            photo = p.file.path, left = left, right = right, measuredAt = System.currentTimeMillis()
        )
        treeApp.scope.launch { treeApp.store.add(tree) }
        return true
    }

    override fun onCleared() {
        gone = true
        if (!saved) retake()
    }

    private companion object { const val GAP = 0.01 }
}
