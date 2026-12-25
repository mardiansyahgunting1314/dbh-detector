package com.treemonitoring.ui

import android.content.res.Configuration
import android.graphics.BitmapFactory
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import java.io.File

/** Clear of the navigation bar, the keyboard and a side cutout. */
@Composable
fun Modifier.safeBottom() =
    windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))

/** True while the keyboard leaves too little of a low screen for anything but the field being typed in. */
@Composable
fun typingOnLowScreen() =
    WindowInsets.ime.getBottom(LocalDensity.current) > 0 && LocalConfiguration.current.screenHeightDp < 480

/** The photo above the text, or beside it when the screen is wider than high. [photo] gets its largest height. */
@Composable
fun TwoPanes(modifier: Modifier, photo: @Composable (Dp) -> Unit, text: @Composable ColumnScope.() -> Unit) =
    BoxWithConstraints(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val high = maxHeight
        // Not from the space left, which the keyboard changes.
        val wide = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
        if (wide) Row(Modifier.padding(16.dp), Arrangement.spacedBy(24.dp)) {
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.TopCenter) { photo((high - 32.dp).coerceAtLeast(0.dp)) }
            Column(
                Modifier.weight(1f).widthIn(max = 560.dp).verticalScroll(rememberScrollState()),
                Arrangement.spacedBy(12.dp), content = text
            )
        } else Column(
            Modifier.widthIn(max = 720.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
            Arrangement.spacedBy(12.dp)
        ) {
            photo(high * 0.55f)
            text()
        }
    }

/** Width over height; the kept photos are already upright. */
fun photoShape(file: File): Float {
    val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.path, o)
    return if (o.outWidth > 0 && o.outHeight > 0) o.outWidth.toFloat() / o.outHeight else 0.75f
}
