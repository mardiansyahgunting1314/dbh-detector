package com.treemonitoring.measure

import kotlin.math.atan
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** From the camera to the FRONT of the trunk (the bark facing the camera). */
const val DISTANCE_CM = 100.0

/** The camera facts that turn pixels into angles. Lengths in mm, sizes in pixels. */
data class CameraFacts(
    val focalMm: Double,
    val sensorWmm: Double, val sensorHmm: Double,
    val pixelsW: Int, val pixelsH: Int,
    val activeW: Int, val activeH: Int
)

/**
 * The focal length as a fraction of the photo's long side. This does not
 * change when the photo is rotated or scaled down. The camera crops the
 * largest centred area with the photo's shape out of the active sensor area.
 */
fun focalPerLongSide(c: CameraFacts, photoW: Int, photoH: Int): Double? {
    val sizes = listOf(c.focalMm, c.sensorWmm, c.sensorHmm)
    if (sizes.any { !it.isFinite() || it <= 0 }) return null
    if (listOf(c.pixelsW, c.pixelsH, c.activeW, c.activeH, photoW, photoH).any { it <= 0 }) return null
    val focalPx = c.focalMm / max(c.sensorWmm, c.sensorHmm) * max(c.pixelsW, c.pixelsH)
    val shape = max(photoW, photoH).toDouble() / min(photoW, photoH)
    val cropLong = min(max(c.activeW, c.activeH).toDouble(), min(c.activeW, c.activeH) * shape)
    return focalPx / cropLong
}

/**
 * The trunk's diameter, from its left and right edge as fractions (0 to 1) of
 * the photo's width.
 *
 * The trunk is a cylinder, so its visible edges are where the line of sight
 * just touches the bark. With d the distance to the front of the trunk, r its
 * radius and a half the angle between the edges: sin(a) = r / (d + r), which
 * gives r = d sin(a) / (1 - sin(a)).
 */
fun dbhCm(left: Double, right: Double, photoW: Int, photoH: Int, focalPerLongSide: Double): Double? {
    if (right <= left || photoW <= 0 || photoH <= 0 || focalPerLongSide <= 0) return null
    val focal = focalPerLongSide * max(photoW, photoH)
    fun angle(x: Double) = atan((x - 0.5) * photoW / focal)
    val s = sin((angle(right) - angle(left)) / 2)
    return 2 * DISTANCE_CM * s / (1 - s)
}
