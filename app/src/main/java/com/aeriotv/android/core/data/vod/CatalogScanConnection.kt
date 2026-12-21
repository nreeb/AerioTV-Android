package com.aeriotv.android.core.data.vod

import android.database.Cursor
import android.database.DatabaseErrorHandler
import android.database.sqlite.SQLiteDatabase
import android.util.Log
import androidx.room.RoomDatabase
import androidx.sqlite.db.SimpleSQLiteQuery

/**
 * One read-only connection for scans of the whole catalog, apart from Room's
 * pool. The database is in WAL mode, so it reads beside the sweep's writes, and
 * scans queue behind each other here instead of in front of the UI's reads.
 * Falls back to the pool when the file cannot be opened again (in-memory).
 */
internal class CatalogScanConnection(private val room: RoomDatabase) {
    private var opened: SQLiteDatabase? = null

    fun query(sql: String, args: List<Any?>): Cursor {
        val own = connection()
            ?: return room.openHelper.readableDatabase.query(SimpleSQLiteQuery(sql, args.toTypedArray()))
        // rawQuery binds text only; the id columns it is compared with convert it back.
        return own.rawQuery(sql, Array(args.size) { args[it].toString() })
    }

    /** True when scans have a connection of their own. */
    internal val isSeparate: Boolean get() = connection() != null

    @Synchronized
    private fun connection(): SQLiteDatabase? {
        opened?.takeIf { it.isOpen }?.let { return it }
        // Room first: it creates and migrates the file.
        val path = room.openHelper.readableDatabase.path
        if (path.isNullOrEmpty() || path == ":memory:") return null
        // The default handler deletes a database it finds corrupt; that is Room's call, not a reader's.
        val keepFile = DatabaseErrorHandler { Log.e(VodCatalogStore.TAG, "[VOD-DB] scan connection reported corruption") }
        return runCatching { SQLiteDatabase.openDatabase(path, null, SQLiteDatabase.OPEN_READONLY, keepFile) }
            .onFailure { Log.w(VodCatalogStore.TAG, "[VOD-DB] scan connection unavailable: ${it.message}") }
            .getOrNull()
            .also { opened = it }
    }
}
