package com.aeriotv.android.core.data.vod

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Built holiday collections (row ids and rail letters, in order), in memory and on disk. A build
 * takes about 12 s on a TV with 130,000 movies and its result only changes with the catalog, so
 * the key carries the catalog's size and newest row: any import makes it miss and rebuild.
 */
@Singleton
class CollectionCache(private val dir: File) {

    @Inject constructor(@ApplicationContext context: Context) : this(File(context.cacheDir, "collections"))

    class Built(val ids: LongArray, val buckets: CharArray)

    private val memory = ConcurrentHashMap<String, Built>()

    suspend fun get(key: String): Built? {
        memory[key]?.let { return it }
        return withContext(Dispatchers.IO) {
            val file = fileOf(key)
            if (!file.exists()) return@withContext null
            runCatching {
                DataInputStream(file.inputStream().buffered()).use { input ->
                    if (input.readUTF() != key) return@use null
                    val n = input.readInt()
                    val ids = LongArray(n) { input.readLong() }
                    val buckets = CharArray(n) { input.readChar() }
                    Built(ids, buckets)
                }
            }.getOrNull()?.also { memory[key] = it }
        }
    }

    suspend fun put(key: String, built: Built) {
        memory[key] = built
        withContext(Dispatchers.IO) {
            runCatching {
                dir.mkdirs()
                val file = fileOf(key)
                val tmp = File(dir, file.name + ".tmp")
                DataOutputStream(tmp.outputStream().buffered()).use { out ->
                    out.writeUTF(key)
                    out.writeInt(built.ids.size)
                    built.ids.forEach(out::writeLong)
                    built.buckets.forEach { out.writeChar(it.code) }
                }
                tmp.renameTo(file)
            }
        }
    }

    // One file per collection and settings; the full key is stored inside to rule out a clash.
    private fun fileOf(key: String) = File(dir, "c" + Integer.toHexString(key.hashCode()) + ".bin")
}
