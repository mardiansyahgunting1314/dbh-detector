package com.treemonitoring.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** One measured tree. [left] and [right] are the edges used, as fractions of the photo's width. */
data class Tree(
    val id: Long = 0,
    val dbhCm: Double,
    val name: String? = null,
    val note: String? = null,
    val photo: String? = null,
    val left: Double? = null,
    val right: Double? = null,
    val measuredAt: Long
)

/** All app data, kept only in a database on this phone. */
class TreeStore(context: Context, name: String? = "trees.db") {
    private val db = Db(context, name)
    private val writes = Mutex()

    // Null until the first load, so screens do not flash "no trees".
    private val _trees = MutableStateFlow<List<Tree>?>(null)
    val trees: StateFlow<List<Tree>?> = _trees.asStateFlow()

    suspend fun load() { write { } }

    suspend fun add(t: Tree): Long = write {
        insertOrThrow("dbh_trees", null, ContentValues().apply {
            put("dbh_cm", t.dbhCm)
            put("name", t.name)
            put("note", t.note)
            put("photo", t.photo)
            put("left_edge", t.left)
            put("right_edge", t.right)
            put("measured_at", t.measuredAt)
        })
    }

    suspend fun delete(t: Tree) {
        write { delete("dbh_trees", "id = ?", arrayOf(t.id.toString())) }
        withContext(Dispatchers.IO) { t.photo?.let { File(it).delete() } }
    }

    /**
     * Deletes all trees and their photos, but only when they still are the exported ones.
     * The tables of version 1 are not shown or exported, so they are left alone.
     */
    suspend fun reset(exported: String): Boolean {
        val gone = write {
            val now = read()
            if (resetAllowed(now, exported)) now.also { delete("dbh_trees", null, null) } else null
        } ?: return false
        withContext(Dispatchers.IO) { gone.forEach { t -> t.photo?.let { File(it).delete() } } }
        return true
    }

    private suspend fun <T> write(change: SQLiteDatabase.() -> T): T = withContext(Dispatchers.IO) {
        writes.withLock {
            val d = db.writableDatabase
            d.change().also { _trees.value = d.read() }
        }
    }

    private fun SQLiteDatabase.read(): List<Tree> =
        query("dbh_trees", COLUMNS, null, null, null, null, "measured_at DESC, id DESC").use { c ->
            buildList {
                while (c.moveToNext()) add(
                    Tree(
                        id = c.getLong(0), dbhCm = c.getDouble(1), name = c.getString(2), note = c.getString(3),
                        photo = c.getString(4),
                        left = if (c.isNull(5)) null else c.getDouble(5),
                        right = if (c.isNull(6)) null else c.getDouble(6),
                        measuredAt = c.getLong(7)
                    )
                )
            }
        }

    private class Db(context: Context, name: String?) : SQLiteOpenHelper(context, name, null, 2) {
        override fun onCreate(db: SQLiteDatabase) = db.execSQL(
            "CREATE TABLE dbh_trees (id INTEGER PRIMARY KEY AUTOINCREMENT, dbh_cm REAL NOT NULL, name TEXT, " +
                "note TEXT, photo TEXT, left_edge REAL, right_edge REAL, measured_at INTEGER NOT NULL)"
        )

        /** Version 1 had trees with several measurements, and plots. Its tables stay as they were. */
        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            onCreate(db)
            db.execSQL(
                "INSERT INTO dbh_trees (dbh_cm, name, note, photo, measured_at) " +
                    "SELECT m.dbh_cm, t.species, m.note, m.photo, m.measured_at " +
                    "FROM measurements m JOIN trees t ON t.id = m.tree_id"
            )
        }
    }

    private companion object {
        val COLUMNS =
            arrayOf("id", "dbh_cm", "name", "note", "photo", "left_edge", "right_edge", "measured_at")
    }
}
