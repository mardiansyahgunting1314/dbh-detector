package com.treemonitoring

import com.treemonitoring.data.CSV_NAME
import com.treemonitoring.data.Tree
import com.treemonitoring.data.csvField
import com.treemonitoring.data.csvRows
import com.treemonitoring.data.fingerprint
import com.treemonitoring.data.photoName
import com.treemonitoring.data.resetAllowed
import com.treemonitoring.data.verifyExport
import com.treemonitoring.data.writeExport
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipInputStream
import kotlin.random.Random
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ExportTest {
    @get:Rule val folder = TemporaryFolder()

    private fun photo(seed: Int): File = folder.newFile("$seed.jpg").apply { writeBytes(Random(seed).nextBytes(200_000)) }

    private fun trees() = listOf(
        Tree(1, 30.14, "Jati, besar", "kata \"tua\"\nbaris dua", photo(1).path, 0.4, 0.6, 1_000),
        Tree(2, 12.0, "=1+1", "Pohon é 木", photo(2).path, 0.45, 0.55, 2_000),
        Tree(3, 8.0, null, null, "/tidak/ada.jpg", null, null, 3_000)
    )

    private fun entries(zip: ByteArray): Map<String, ByteArray> = buildMap {
        ZipInputStream(ByteArrayInputStream(zip)).use { z ->
            while (true) { val e = z.nextEntry ?: break; put(e.name, z.readBytes()) }
        }
    }

    @Test fun fieldsAreQuotedAndFormulasDisarmed() {
        assertEquals("Jati", csvField("Jati"))
        assertEquals("\"a,b\"", csvField("a,b"))
        assertEquals("\"a \"\"b\"\"\"", csvField("a \"b\""))
        assertEquals("\"a\nb\"", csvField("a\nb"))
        for (c in listOf("=", "+", "-", "@", "\uFF20", "\t")) assertEquals("'${c}x", csvField("${c}x"))
        assertEquals("\"'=A1,\"\"x\"\"\"", csvField("=A1,\"x\""))
        assertEquals(2, csvRows("a,\"b\nc\"\r\nd\r\n"))
    }

    @Test fun photoNamesAreSafeAndUnique() {
        assertEquals("foto/001_Jati-besar.jpg", photoName(1, "Jati besar"))
        assertEquals("foto/002_etc-passwd.jpg", photoName(2, "../../etc/passwd"))
        assertEquals("foto/003_pohon.jpg", photoName(3, "木"))
        assertEquals("foto/004_Kelapa-e.jpg", photoName(4, "Kelapa é"))
    }

    @Test fun zipHoldsEveryRowAndPhoto() {
        val list = trees()
        val out = ByteArrayOutputStream()
        val result = writeExport(out, list) {}
        val files = entries(out.toByteArray())
        assertEquals(setOf("foto/001_Jati-besar.jpg", "foto/002_1-1.jpg", CSV_NAME), files.keys)
        assertArrayEquals(File(list[0].photo!!).readBytes(), files["foto/001_Jati-besar.jpg"])
        assertEquals(1, result.missingPhotos)
        val csv = files[CSV_NAME]!!.toString(Charsets.UTF_8)
        assertTrue(csv.startsWith("\uFEFFno,nama,dbh_cm,"))
        assertTrue(csv.contains("1,\"Jati, besar\",30.1,1,"))
        assertTrue(csv.contains("\"kata \"\"tua\"\"\nbaris dua\",foto/001_Jati-besar.jpg,0.4000,0.6000\r\n"))
        assertTrue(csv.contains("2,'=1+1,12.0,1,"))
        assertTrue(csv.contains("Pohon é 木"))
        // No edges means not measured at 1 metre; a lost photo leaves its column empty.
        assertTrue(Regex("3,,8\\.0,,[0-9: -]{19},,,,\r\n$").containsMatchIn(csv))
        assertTrue(verifyExport(ByteArrayInputStream(out.toByteArray()), result) {})
    }

    @Test fun damagedZipIsNotAccepted() {
        val out = ByteArrayOutputStream()
        val result = writeExport(out, trees()) {}
        val good = out.toByteArray()
        assertFalse(verifyExport(ByteArrayInputStream(good.copyOf(good.size / 2)), result) {})
        assertFalse("only the end is lost", verifyExport(ByteArrayInputStream(good.copyOf(good.size - 5)), result) {})
        assertFalse(verifyExport(ByteArrayInputStream(good.clone().also { it[1000] = (it[1000] + 1).toByte() }), result) {})
        assertFalse(verifyExport(ByteArrayInputStream(ByteArray(0)), result) {})
    }

    @Test fun stoppingEndsTheExport() {
        try {
            writeExport(ByteArrayOutputStream(), trees()) { if (it == 1) throw InterruptedException() }
            fail("went on")
        } catch (e: InterruptedException) { /* as asked */ }
    }

    @Test fun resetOpensOnlyForTheExportedData() {
        val list = trees()
        val mark = fingerprint(list)
        assertFalse("never exported", resetAllowed(list, null))
        assertTrue(resetAllowed(list, mark))
        assertTrue("order does not matter", resetAllowed(list.reversed(), mark))
        assertFalse("added", resetAllowed(list + Tree(4, 5.0, measuredAt = 4), mark))
        assertFalse("removed", resetAllowed(list.drop(1), mark))
        assertFalse("changed", resetAllowed(list.map { if (it.id == 2L) it.copy(note = "x") else it }, mark))
        assertFalse("nothing to delete", resetAllowed(emptyList(), fingerprint(emptyList())))
    }
}
