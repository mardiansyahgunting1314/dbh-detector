package com.treemonitoring

import com.treemonitoring.measure.CameraFacts
import com.treemonitoring.measure.dbhCm
import com.treemonitoring.measure.findTrunk
import com.treemonitoring.measure.focalPerLongSide
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.tan
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MeasureTest {
    private val phone = CameraFacts(4.0, 5.6, 4.2, 4000, 3000, 4000, 3000)

    /** Edge positions of a cylinder whose front is 100 cm away, from the geometry. */
    private fun edges(dbh: Double, w: Int, h: Int, focal: Double, aside: Double = 0.0): Pair<Double, Double> {
        val half = asin(dbh / 2 / (100 + dbh / 2))
        val f = focal * maxOf(w, h)
        return 0.5 + tan(aside - half) * f / w to 0.5 + tan(aside + half) * f / w
    }

    @Test fun knownTrunksGiveTheirDiameter() {
        val focal = focalPerLongSide(phone, 3000, 4000)!!
        for ((w, h) in listOf(1536 to 2048, 2048 to 1536)) for (dbh in listOf(5.0, 20.0, 40.0, 60.0)) {
            val (l, r) = edges(dbh, w, h, focal)
            assertEquals(dbh, dbhCm(l, r, w, h, focal)!!, 1e-6)
        }
    }

    @Test fun trunkBesideTheMiddleGivesTheSame() {
        val focal = focalPerLongSide(phone, 3000, 4000)!!
        val (l, r) = edges(30.0, 1536, 2048, focal, aside = 0.1)
        assertEquals(30.0, dbhCm(l, r, 1536, 2048, focal)!!, 1e-6)
    }

    @Test fun focalFollowsTheCropNotTheRotation() {
        assertEquals(4.0 / 5.6, focalPerLongSide(phone, 4000, 3000)!!, 1e-9)
        assertEquals(4.0 / 5.6, focalPerLongSide(phone, 1500, 2000)!!, 1e-9)
        // 16:9 keeps the full long side; a square photo only the short side.
        assertEquals(4.0 / 5.6, focalPerLongSide(phone, 1920, 1080)!!, 1e-9)
        assertEquals(4.0 / 4.2, focalPerLongSide(phone, 1000, 1000)!!, 1e-9)
        // The active area may be smaller than all the pixels.
        assertEquals(4.0 / 5.6 * 2, focalPerLongSide(phone.copy(activeW = 2000, activeH = 1500), 4, 3)!!, 1e-9)
    }

    @Test fun missingFactsGiveNoNumber() {
        assertNull(focalPerLongSide(phone.copy(focalMm = 0.0), 3, 4))
        assertNull(focalPerLongSide(phone.copy(sensorWmm = Double.NaN), 3, 4))
        assertNull(dbhCm(0.6, 0.4, 3, 4, 0.7))
    }

    /** Furrowed bark, darker towards its sides, before a noisy green or bright background. */
    private fun scene(w: Int, h: Int, l: Int, r: Int, green: Boolean, seed: Int): IntArray {
        val rnd = Random(seed)
        val furrow = DoubleArray(w) { if (rnd.nextInt(6) == 0) 0.6 else 1.0 }
        fun rgb(a: Double, b: Double, c: Double) =
            (a.toInt().coerceIn(0, 255) shl 16) or (b.toInt().coerceIn(0, 255) shl 8) or c.toInt().coerceIn(0, 255)
        return IntArray(w * h) { i ->
            val x = i % w
            val n = rnd.nextDouble(-22.0, 22.0)
            if (x in l until r) {
                val across = abs(x - (l + r) / 2.0) / ((r - l) / 2.0)
                val k = furrow[x] * (1 - 0.35 * across * across)
                rgb(125 * k + n, 95 * k + n, 70 * k + n)
            } else if (green) rgb(85 + n, 140 + 2 * n, 60 + n) else rgb(190 + n, 200 + n, 205 + n)
        }
    }

    @Test fun findsDrawnTrunks() {
        val w = 640; val h = 853
        for (green in listOf(true, false)) for ((l, r) in listOf(200 to 440, 290 to 350, 80 to 520, 260 to 420)) {
            val e = findTrunk(scene(w, h, l, r, green, l + r), w, h)
            assertNotNull("$l-$r green=$green", e)
            assertTrue("$l-$r green=$green gave ${e!!.left * w}-${e.right * w}",
                abs(e.left * w - l) <= 3 && abs(e.right * w - r) <= 3)
        }
    }

    @Test fun saysSoWhenThereIsNoTrunk() {
        val w = 640; val h = 853
        for (seed in 1..8) for (green in listOf(true, false)) {
            assertNull("only background, $seed $green", findTrunk(scene(w, h, 0, 0, green, seed), w, h))
            assertNull("trunk wider than the photo, $seed", findTrunk(scene(w, h, 0, w, green, seed), w, h))
        }
    }
}
