package com.treemonitoring

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.treemonitoring.data.Tree
import com.treemonitoring.data.TreeStore
import com.treemonitoring.data.fingerprint
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TreeStoreTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val name = "test-trees.db"

    @After fun clean() { context.deleteDatabase(name) }

    @Test fun treesSurviveReopeningAndDeletingRemovesThePhoto() = runBlocking {
        val photo = File.createTempFile("tree", ".jpg", context.cacheDir)
        val store = TreeStore(context, name)
        store.add(Tree(dbhCm = 21.4, name = "Jati", photo = photo.path, left = 0.3, right = 0.6, measuredAt = 1))
        store.add(Tree(dbhCm = 30.0, measuredAt = 2))
        val again = TreeStore(context, name).apply { load() }
        assertEquals(listOf(30.0, 21.4), again.trees.value!!.map { it.dbhCm })
        assertEquals(0.6, again.trees.value!!.last().right!!, 0.0)
        again.delete(again.trees.value!!.last())
        assertEquals(1, again.trees.value!!.size)
        assertFalse(photo.exists())
    }

    @Test fun resetDeletesOnlyWhatWasExported() = runBlocking {
        val photo = File.createTempFile("tree", ".jpg", context.cacheDir)
        val store = TreeStore(context, name)
        store.add(Tree(dbhCm = 21.4, photo = photo.path, measuredAt = 1))
        val exported = fingerprint(store.trees.value!!)
        store.add(Tree(dbhCm = 30.0, measuredAt = 2))
        assertFalse(store.reset(exported))
        assertEquals(2, store.trees.value!!.size)
        assertTrue(photo.exists())
        assertTrue(store.reset(fingerprint(store.trees.value!!)))
        assertEquals(0, store.trees.value!!.size)
        assertFalse(photo.exists())
    }

    @Test fun oldDataMovesOver() = runBlocking {
        context.openOrCreateDatabase(name, 0, null).use { d ->
            d.execSQL("CREATE TABLE plots (id INTEGER PRIMARY KEY, name TEXT)")
            d.execSQL("CREATE TABLE trees (id INTEGER PRIMARY KEY, species TEXT NOT NULL)")
            d.execSQL("CREATE TABLE measurements (id INTEGER PRIMARY KEY, tree_id INTEGER, dbh_cm REAL, note TEXT, photo TEXT, measured_at INTEGER)")
            d.execSQL("INSERT INTO trees VALUES (7, 'Sengon')")
            d.execSQL("INSERT INTO measurements VALUES (1, 7, 12.5, 'catatan', NULL, 5), (2, 7, 13.5, NULL, NULL, 9)")
            d.version = 1
        }
        val store = TreeStore(context, name).apply { load() }
        assertEquals(listOf(13.5, 12.5), store.trees.value!!.map { it.dbhCm })
        assertTrue(store.trees.value!!.all { it.name == "Sengon" })
        assertEquals("catatan", store.trees.value!!.last().note)
    }
}
