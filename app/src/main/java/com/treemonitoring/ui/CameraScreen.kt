package com.treemonitoring.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.net.Uri
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.camera2.interop.Camera2CameraInfo
import androidx.camera.camera2.interop.ExperimentalCamera2Interop
import androidx.camera.core.AspectRatio
import androidx.camera.core.Camera
import androidx.camera.core.CameraInfo
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.treemonitoring.R
import com.treemonitoring.measure.CameraFacts
import com.treemonitoring.measure.notedFocalMm
import java.io.File
import kotlin.math.abs

private fun allowed(context: Context) =
    ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

@Composable
fun CameraScreen(failed: Boolean, onPhoto: (File, CameraFacts) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var ok by remember { mutableStateOf(allowed(context)) }
    var asked by rememberSaveable { mutableStateOf(false) }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok = it }
    LaunchedEffect(Unit) { if (!ok && !asked) { asked = true; ask.launch(Manifest.permission.CAMERA) } }
    // The person may come back from the phone settings.
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) ok = allowed(context) }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    Box(Modifier.fillMaxSize().background(Color.Black).safeDrawingPadding()) {
        if (ok) LiveCamera(failed, onPhoto)
        else CameraMessage(R.string.camera_denied) {
            Button(onClick = {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                )
            }) { Text(stringResource(R.string.open_settings)) }
        }
        IconButton(onBack, Modifier.align(Alignment.TopStart).padding(4.dp), colors = overPhoto()) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
        }
    }
}

@Composable
private fun overPhoto() = IconButtonDefaults.iconButtonColors(
    containerColor = Color.Black.copy(alpha = 0.6f), contentColor = Color.White
)

@Composable
private fun CameraMessage(text: Int, action: @Composable () -> Unit = {}) = Column(
    Modifier.fillMaxSize().padding(32.dp),
    Arrangement.spacedBy(16.dp, Alignment.CenterVertically), Alignment.CenterHorizontally
) {
    Text(
        stringResource(text), Modifier.widthIn(max = 480.dp), color = Color.White,
        textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge
    )
    action()
}

/** What this camera tells about its lens and sensor. The focal lengths may be several. */
private class Lens(val focals: List<Double>, val facts: CameraFacts) {
    /** The photo's own note decides between several lenses; without it only a single one is certain. */
    fun factsFor(noted: Double?): CameraFacts? {
        val focal = focals.singleOrNull() ?: focals.find { noted != null && abs(it - noted) < it * 0.03 }
        return focal?.let { facts.copy(focalMm = it) }
    }
}

@OptIn(ExperimentalCamera2Interop::class)
private fun lensOf(info: CameraInfo): Lens? {
    val c = Camera2CameraInfo.from(info)
    val focals = c.getCameraCharacteristic(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)
        ?.map { it.toDouble() }?.filter { it > 0 }.orEmpty()
    val sensor = c.getCameraCharacteristic(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE) ?: return null
    val pixels = c.getCameraCharacteristic(CameraCharacteristics.SENSOR_INFO_PIXEL_ARRAY_SIZE) ?: return null
    val active = c.getCameraCharacteristic(CameraCharacteristics.SENSOR_INFO_ACTIVE_ARRAY_SIZE) ?: return null
    if (focals.isEmpty() || sensor.width <= 0 || sensor.height <= 0) return null
    return Lens(
        focals,
        CameraFacts(
            focals.first(), sensor.width.toDouble(), sensor.height.toDouble(),
            pixels.width, pixels.height, active.width(), active.height()
        )
    )
}

@Composable
private fun LiveCamera(failed: Boolean, onPhoto: (File, CameraFacts) -> Unit) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    // Preview and photo share the sensor's own 4:3 shape, so both show the same view.
    val shape = remember {
        ResolutionSelector.Builder().setAspectRatioStrategy(
            AspectRatioStrategy(AspectRatio.RATIO_4_3, AspectRatioStrategy.FALLBACK_RULE_AUTO)
        ).build()
    }
    val capture = remember {
        ImageCapture.Builder().setResolutionSelector(shape).setFlashMode(ImageCapture.FLASH_MODE_OFF).build()
    }
    val view = remember { PreviewView(context).apply { scaleType = PreviewView.ScaleType.FIT_CENTER } }
    var camera by remember { mutableStateOf<Camera?>(null) }
    var lens by remember { mutableStateOf<Lens?>(null) }
    var problem by remember { mutableStateOf(0) }
    var shooting by remember { mutableStateOf(false) }
    var shotFailed by remember { mutableStateOf(failed) }
    var torch by remember { mutableStateOf(false) }

    DisposableEffect(owner) {
        var provider: ProcessCameraProvider? = null
        var gone = false
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            if (!gone) try {
                val p = future.get()
                provider = p
                val preview = Preview.Builder().setResolutionSelector(shape).build()
                preview.setSurfaceProvider(view.surfaceProvider)
                p.unbindAll()
                val c = p.bindToLifecycle(owner, CameraSelector.DEFAULT_BACK_CAMERA, preview, capture)
                // The formula holds for 1x only; the screen offers no zoom.
                c.cameraControl.setZoomRatio(1f)
                lens = lensOf(c.cameraInfo)
                camera = c
                if (lens == null) problem = R.string.camera_unknown
            } catch (e: Exception) {
                Log.w("Measure", "Camera did not start", e)
                problem = R.string.camera_failed
            }
        }, ContextCompat.getMainExecutor(context))
        onDispose {
            gone = true
            provider?.unbindAll()
        }
    }

    if (problem != 0) {
        CameraMessage(problem)
        return
    }

    fun shoot() {
        val known = lens ?: return
        shooting = true
        shotFailed = false
        view.display?.let { capture.targetRotation = it.rotation }
        val raw = File.createTempFile("shot", ".jpg", context.cacheDir)
        capture.takePicture(
            ImageCapture.OutputFileOptions.Builder(raw).build(), ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(result: ImageCapture.OutputFileResults) {
                    shooting = false
                    val facts = known.factsFor(notedFocalMm(raw))
                    if (facts != null) onPhoto(raw, facts)
                    else { raw.delete(); problem = R.string.camera_unknown }
                }

                override fun onError(e: ImageCaptureException) {
                    Log.w("Measure", "Shot failed", e)
                    raw.delete()
                    shooting = false
                    shotFailed = true
                }
            }
        )
    }

    // One view that moves between the two layouts; adding it twice would crash.
    val finder = remember { movableContentOf { m: Modifier -> Finder(view, m) } }
    val steps: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (shotFailed) Text(
                stringResource(R.string.shot_failed), color = LineColor, style = MaterialTheme.typography.titleMedium
            )
            listOf(R.string.step_stand, R.string.step_height, R.string.step_aim).forEachIndexed { i, s ->
                Text("${i + 1}. " + stringResource(s), color = Color.White, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
    val light: @Composable () -> Unit = {
        if (camera?.cameraInfo?.hasFlashUnit() == true) IconButton(
            { torch = !torch; camera?.cameraControl?.enableTorch(torch) }, colors = overPhoto()
        ) { Icon(if (torch) Icons.Filled.FlashOn else Icons.Filled.FlashOff, stringResource(R.string.light)) }
    }
    val shutter: @Composable () -> Unit = {
        FilledIconButton(
            ::shoot, Modifier.size(76.dp), enabled = camera != null && !shooting, shape = CircleShape,
            colors = IconButtonDefaults.filledIconButtonColors(
                Color.White, Color.Black, disabledContainerColor = Color.Gray, disabledContentColor = Color.Black
            )
        ) {
            if (shooting) CircularProgressIndicator(Modifier.size(28.dp), color = Color.Black)
            else Icon(Icons.Filled.PhotoCamera, stringResource(R.string.take_photo), Modifier.size(34.dp))
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        if (maxWidth > maxHeight) Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                finder(Modifier.aspectRatio(4f / 3f, matchHeightConstraintsFirst = true))
            }
            Column(
                Modifier.widthIn(max = 260.dp).fillMaxHeight().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(Modifier.weight(1f).verticalScroll(rememberScrollState())) { steps() }
                Row(
                    Modifier.padding(top = 8.dp), Arrangement.spacedBy(16.dp), Alignment.CenterVertically
                ) { shutter(); light() }
            }
        } else Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                finder(Modifier.aspectRatio(3f / 4f))
            }
            Column(Modifier.widthIn(max = 560.dp).padding(16.dp, 12.dp), Arrangement.spacedBy(12.dp)) {
                steps()
                Box(Modifier.fillMaxWidth()) {
                    Box(Modifier.align(Alignment.Center)) { shutter() }
                    Box(Modifier.align(Alignment.CenterEnd)) { light() }
                }
            }
        }
    }
}

/** The preview with a line for the middle of the trunk and one for chest height. */
@Composable
private fun Finder(view: PreviewView, modifier: Modifier) = Box(modifier) {
    AndroidView({ view }, Modifier.fillMaxSize())
    Canvas(Modifier.fillMaxSize()) {
        val dash = PathEffect.dashPathEffect(floatArrayOf(12.dp.toPx(), 8.dp.toPx()))
        for ((from, to) in listOf(
            Offset(size.width / 2, 0f) to Offset(size.width / 2, size.height),
            Offset(0f, size.height / 2) to Offset(size.width, size.height / 2)
        )) {
            drawLine(Color.Black, from, to, 4.dp.toPx(), pathEffect = dash)
            drawLine(LineColor, from, to, 2.dp.toPx(), pathEffect = dash)
        }
    }
    Text(
        stringResource(R.string.chest_height), color = Color.White, style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.align(Alignment.CenterStart).padding(start = 8.dp, bottom = 32.dp)
            .background(Color.Black.copy(alpha = 0.6f)).padding(horizontal = 6.dp, vertical = 2.dp)
    )
}
