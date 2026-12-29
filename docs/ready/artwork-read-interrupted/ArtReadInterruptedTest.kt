package com.aeriotv.android.core.network

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import com.aeriotv.android.core.data.db.dao.TmdbArtDao
import com.aeriotv.android.core.data.db.entity.TmdbArtEntity
import com.aeriotv.android.core.preferences.AppPreferences
import java.lang.reflect.Proxy
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertNotNull
import org.junit.Test

/** Evidence only: the project's unit tests have no Android stubs, so the check turns returnDefaultValues on. */
class ArtReadInterruptedTest {
    private val reading = CompletableDeferred<Unit>()
    private var reads = 0

    private val dao = object : TmdbArtDao {
        override suspend fun getAll() = emptyList<TmdbArtEntity>()
        override suspend fun newest(limit: Int): List<TmdbArtEntity> {
            if (++reads == 1) { reading.complete(Unit); CompletableDeferred<Unit>().await() }
            return listOf(TmdbArtEntity(key = "movie|one", tmdbId = "1", poster = "/p.jpg", backdrop = "", overview = null, at = 1L))
        }
        override suspend fun count() = 1
        override suspend fun pruneTo(cap: Int) = 0
        override suspend fun clearOverviews() = 0
        override suspend fun forKeys(keys: List<String>) = emptyList<TmdbArtEntity>()
        override suspend fun upsertAll(rows: List<TmdbArtEntity>) = Unit
        override suspend fun deleteAll() = Unit
    }

    private val prefs = Proxy.newProxyInstance(javaClass.classLoader, arrayOf(SharedPreferences::class.java)) { _, m, _ ->
        if (m.name == "getInt") 1_000 else null
    } as SharedPreferences

    private val context = object : ContextWrapper(null) {
        override fun getSharedPreferences(name: String?, mode: Int) = prefs
        override fun getApplicationContext(): Context = this
    }

    private inline fun <reified T> unused(): T {
        val f = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe").apply { isAccessible = true }
        return (f.get(null) as sun.misc.Unsafe).allocateInstance(T::class.java) as T
    }

    @Test fun theNextPassReadsTheSavedArtworkAfterAnInterruptedRead() = runBlocking {
        val cache = TmdbArtCache(dao, unused<TMDBService>(), unused<AppPreferences>(), context)
        val first = launch(Dispatchers.IO) { cache.loadIfNeeded() }
        reading.await()
        first.cancelAndJoin()   // as enrich() does with the pass before
        cache.loadIfNeeded()
        println("reads of the saved artwork: $reads")
        assertNotNull("the saved artwork is missing after an interrupted read (reads: $reads)", cache.entry("movie|one"))
    }
}
