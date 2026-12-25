package com.treemonitoring.measure

import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** The trunk's edges as fractions (0 to 1) of the photo's width. */
data class Edges(val left: Double, val right: Double)

private const val BINS = 512
private const val ROUNDS = 6
private const val SMOOTH = 0.002

/** 8 levels each of red, green and blue. */
private fun bin(c: Int) = ((c shr 21) and 7 shl 6) or ((c shr 13) and 7 shl 3) or ((c shr 5) and 7)

/**
 * Finds the trunk that stands across the middle of the photo, at half height.
 *
 * The middle columns are taken as bark and the outer ones as background. Each
 * column then scores by which of the two its colours resemble, the trunk is
 * the best-scoring stretch around the middle, and both colour sets are learnt
 * again from it. Null when no clear trunk stands out.
 */
fun findTrunk(pixels: IntArray, w: Int, h: Int): Edges? {
    if (w < 60 || h < 20 || pixels.size < w * h) return null
    val rows = (h * 0.42).toInt() until max((h * 0.58).toInt(), (h * 0.42).toInt() + 4)
    val mid = w / 2
    val seed = max(2, (w * 0.02).roundToInt())
    var left = mid - seed
    var right = mid + seed
    val rim = (w * 0.08).roundToInt()
    var background = (0 until rim) + (w - rim until w)
    var score = DoubleArray(w)

    repeat(ROUNDS) {
        val bark = histogram(pixels, w, rows, left..right)
        val rest = histogram(pixels, w, rows, background)
        score = DoubleArray(w) { x ->
            rows.sumOf { y ->
                val b = bin(pixels[y * w + x])
                ln(bark[b] / rest[b]).coerceIn(-3.0, 3.0)
            } / rows.count() + 0.05
        }
        left = best(mid downTo 0, score)
        right = best(mid until w, score)
        val gap = max(2, (w * 0.01).roundToInt())
        val outside = (0 until left - gap) + (right + gap + 1 until w)
        if (outside.size < rim) return null
        background = outside
    }

    // Bark and background that share most of their colours are one surface, not a trunk.
    val bark = histogram(pixels, w, rows, left..right)
    val rest = histogram(pixels, w, rows, background)
    val shared = (0 until BINS).sumOf { min(bark[it], rest[it]) - SMOOTH }
    if (shared > 0.4) return null

    val inside = (left..right).sumOf { score[it] } / (right - left + 1)
    val outside = background.sumOf { score[it] } / background.size
    val margin = w * 0.015
    if (left < margin || right > w - 1 - margin || right - left < w * 0.02) return null
    if (inside < 0.6 || outside > -0.6) return null
    val l = sharpest(pixels, w, rows, left)
    val r = sharpest(pixels, w, rows, right + 1)
    return if (r > l) Edges(l.toDouble() / w, r.toDouble() / w) else null
}

private fun histogram(pixels: IntArray, w: Int, rows: IntRange, columns: Iterable<Int>): DoubleArray {
    val h = DoubleArray(BINS)
    var n = 0
    for (y in rows) for (x in columns) { h[bin(pixels[y * w + x])]++; n++ }
    // The small constant keeps colours that were never seen from deciding alone.
    return DoubleArray(BINS) { (h[it] / max(1, n)) + SMOOTH }
}

/** Walks outwards from the middle and returns where the running total peaks. */
private fun best(columns: IntProgression, score: DoubleArray): Int {
    var sum = 0.0
    var top = Double.NEGATIVE_INFINITY
    var at = columns.first
    for (x in columns) {
        sum += score[x]
        if (sum > top) { top = sum; at = x }
    }
    return at
}

/** The boundary nearest to [x] where the colour changes most between the two sides. */
private fun sharpest(pixels: IntArray, w: Int, rows: IntRange, x: Int): Int {
    val reach = max(2, (w * 0.012).roundToInt())
    val side = max(2, w / 160)
    fun mean(from: Int, shift: Int): Double {
        var s = 0L
        for (y in rows) for (i in from until from + side) s += (pixels[y * w + i] shr shift) and 255
        return s.toDouble() / (rows.count() * side)
    }
    return (max(side, x - reach)..min(w - side, x + reach)).maxByOrNull { e ->
        listOf(16, 8, 0).sumOf { abs(mean(e - side, it) - mean(e, it)) }
    } ?: x
}
