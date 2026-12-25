package com.treemonitoring.data

import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.Deflater
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

const val CSV_NAME = "data-pohon.csv"
const val PHOTO_FOLDER = "foto/"
private const val STEP = 64 * 1024
private const val BOM = "\uFEFF"
private const val HEADER = "no,nama,dbh_cm,jarak_ukur_m,tanggal_jam,catatan,foto,tepi_kiri,tepi_kanan"

/** What an export holds, or what was found in one when it was read back. */
data class ExportSummary(val rows: Int, val photos: Set<String>)

data class ExportResult(val summary: ExportSummary, val missingPhotos: Int, val digest: String)

fun exportName(now: Date): String = "DBH-Meter_" + SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(now) + ".zip"

/** Quoted as RFC 4180 asks. Text that a spreadsheet would run as a formula gets an apostrophe in front. */
fun csvField(text: String): String {
    val safe = if (text.isNotEmpty() && text[0] in "=+-@\t\r\uFF1D\uFF0B\uFF0D\uFF20") "'$text" else text
    return if (safe.any { it in ",\"\r\n" }) "\"" + safe.replace("\"", "\"\"") + "\"" else safe
}

/** A plain file name; the number keeps it unique. */
fun photoName(no: Int, name: String?): String {
    val plain = Normalizer.normalize(name.orEmpty(), Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "").replace(Regex("[^A-Za-z0-9]+"), "-").trim('-').take(40).trim('-')
    return PHOTO_FOLDER + "%03d_".format(Locale.US, no) + plain.ifEmpty { "pohon" } + ".jpg"
}

private fun row(no: Int, t: Tree, photo: String?): String = listOf(
    no.toString(), csvField(t.name.orEmpty()), "%.1f".format(Locale.US, t.dbhCm),
    // Only a photo with edges was measured from 1 metre.
    if (t.left != null) "1" else "",
    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date(t.measuredAt)),
    csvField(t.note.orEmpty()), photo.orEmpty(),
    t.left?.let { "%.4f".format(Locale.US, it) }.orEmpty(), t.right?.let { "%.4f".format(Locale.US, it) }.orEmpty()
).joinToString(",")

/** Writes the ZIP piece by piece. [step] is called often, with the trees done; it may throw to stop. */
fun writeExport(out: OutputStream, trees: List<Tree>, step: (Int) -> Unit): ExportResult {
    val sha = MessageDigest.getInstance("SHA-256")
    val counted = object : OutputStream() {
        override fun write(b: Int) = write(byteArrayOf(b.toByte()), 0, 1)
        override fun write(b: ByteArray, off: Int, len: Int) { out.write(b, off, len); sha.update(b, off, len) }
        override fun flush() = out.flush()
    }
    val photos = LinkedHashSet<String>()
    val rows = StringBuilder(BOM).append(HEADER).append("\r\n")
    var missing = 0
    // Without a buffer the ZIP goes out 512 bytes at a time, which is slow on shared storage.
    val zip = ZipOutputStream(BufferedOutputStream(counted, STEP))
    // Photos are already compressed.
    zip.setLevel(Deflater.NO_COMPRESSION)
    trees.forEachIndexed { i, t ->
        step(i)
        val input = t.photo?.let { try { File(it).inputStream() } catch (e: FileNotFoundException) { null } }
        val name = if (input == null) null else photoName(i + 1, t.name)
        if (t.photo != null && input == null) missing++
        input?.use {
            zip.putNextEntry(ZipEntry(name))
            it.copyInSteps(zip) { step(i) }
            zip.closeEntry()
            photos += name!!
        }
        rows.append(row(i + 1, t, name)).append("\r\n")
    }
    zip.putNextEntry(ZipEntry(CSV_NAME))
    zip.write(rows.toString().toByteArray())
    zip.closeEntry()
    zip.finish()
    zip.flush()
    step(trees.size)
    return ExportResult(ExportSummary(trees.size, photos), missing, sha.digest().hex())
}

/** Reads an export back in full; true only when every byte, row and photo is what was written. */
fun verifyExport(input: InputStream, expected: ExportResult, step: () -> Unit): Boolean {
    val sha = MessageDigest.getInstance("SHA-256")
    val seen = object : InputStream() {
        override fun read(): Int = ByteArray(1).let { if (read(it, 0, 1) < 0) -1 else it[0].toInt() and 255 }
        override fun read(b: ByteArray, off: Int, len: Int): Int =
            input.read(b, off, len).also { if (it > 0) sha.update(b, off, it) }
    }
    val photos = LinkedHashSet<String>()
    var rows = -1
    try {
        val buffered = BufferedInputStream(seen, STEP)
        val zip = ZipInputStream(buffered)
        while (true) {
            val entry = zip.nextEntry ?: break
            step()
            if (entry.name == CSV_NAME) rows = csvRows(zip.readBytes().toString(Charsets.UTF_8)) - 1
            else { zip.copyInSteps(null, step); photos += entry.name }
        }
        // What follows the last entry counts too.
        buffered.copyInSteps(null, step)
    } catch (e: IOException) {
        return false
    }
    return sha.digest().hex() == expected.digest && ExportSummary(rows, photos) == expected.summary
}

/** Records in a CSV; a line break within quotes does not end one. */
fun csvRows(csv: String): Int {
    var quoted = false
    return csv.count { c ->
        if (c == '"') quoted = !quoted
        c == '\n' && !quoted
    }
}

private fun InputStream.copyInSteps(out: OutputStream?, step: () -> Unit) {
    val buffer = ByteArray(STEP)
    while (true) {
        val n = read(buffer)
        if (n < 0) return
        out?.write(buffer, 0, n)
        step()
    }
}

/** Changes with any tree added, changed or removed, and only then. */
fun fingerprint(trees: List<Tree>): String {
    val sha = MessageDigest.getInstance("SHA-256")
    // The length before each text keeps neighbouring fields apart.
    trees.sortedBy { it.id }.forEach { t ->
        listOf(t.id, t.dbhCm, t.name, t.note, t.photo, t.left, t.right, t.measuredAt).forEach {
            val s = it?.toString()
            sha.update("${s?.length}:$s;".toByteArray())
        }
    }
    return sha.digest().hex()
}

/** Reset is open only while the data is exactly what was last saved and checked. */
fun resetAllowed(trees: List<Tree>, savedFingerprint: String?): Boolean =
    trees.isNotEmpty() && fingerprint(trees) == savedFingerprint

private fun ByteArray.hex() = joinToString("") { "%02x".format(Locale.US, it) }
