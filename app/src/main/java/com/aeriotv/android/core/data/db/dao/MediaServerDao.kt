package com.aeriotv.android.core.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aeriotv.android.core.data.db.entity.MediaServerItemEntity
import com.aeriotv.android.core.data.db.entity.MediaServerLinkEntity
import com.aeriotv.android.core.data.db.entity.VodTitleEntity

/** What matching needs from a playlist row. */
data class VodMatchRow(val itemKey: String, val tmdbId: String?, val cleanTitle: String, val year: Int?)

/**
 * The media server's titles, their links to playlist titles, and the vod_title rows added for
 * titles only the server has. Those rows carry [SERVER_GENERATION], which no playlist sweep
 * reaches, so a sweep never deletes them.
 */
@Dao
interface MediaServerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(rows: List<MediaServerItemEntity>)

    @Query("SELECT * FROM media_server_item WHERE kind = :kind")
    suspend fun items(kind: String): List<MediaServerItemEntity>

    @Query("SELECT * FROM media_server_item WHERE ratingKey = :ratingKey")
    suspend fun item(ratingKey: String): MediaServerItemEntity?

    @Query("DELETE FROM media_server_item")
    suspend fun clearItems()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLinks(rows: List<MediaServerLinkEntity>)

    @Query("SELECT ratingKey FROM media_server_link WHERE playlistKey = :playlistKey AND kind = :kind AND itemKey = :itemKey")
    suspend fun linkedRatingKey(playlistKey: String, kind: String, itemKey: String): String?

    @Query("DELETE FROM media_server_link WHERE playlistKey = :playlistKey AND kind = :kind")
    suspend fun deleteLinks(playlistKey: String, kind: String)

    @Query("DELETE FROM media_server_link")
    suspend fun clearLinks()

    // The indexed lookups matching uses; never a scan of the whole playlist.
    @Query(
        "SELECT itemKey, tmdbId, cleanTitle, year FROM vod_title WHERE playlistKey = :playlistKey " +
            "AND kind = :kind AND tmdbId IN (:tmdbIds) AND generation <> $SERVER_GENERATION"
    )
    suspend fun playlistByTmdb(playlistKey: String, kind: String, tmdbIds: List<String>): List<VodMatchRow>

    @Query(
        "SELECT itemKey, tmdbId, cleanTitle, year FROM vod_title WHERE playlistKey = :playlistKey " +
            "AND kind = :kind AND cleanTitle IN (:titles) AND generation <> $SERVER_GENERATION"
    )
    suspend fun playlistByTitle(playlistKey: String, kind: String, titles: List<String>): List<VodMatchRow>

    @Query(
        "SELECT itemKey FROM vod_title WHERE playlistKey = :playlistKey AND kind = :kind " +
            "AND generation = $SERVER_GENERATION"
    )
    suspend fun serverRowKeys(playlistKey: String, kind: String): List<String>

    @Query(
        "UPDATE vod_title SET title = :title, sortKey = :sortKey, bucket = :bucket, year = :year, " +
            "posterUrl = :posterUrl, tmdbId = :tmdbId, cleanTitle = :cleanTitle, normTitle = :normTitle, " +
            "artKey = :artKey WHERE playlistKey = :playlistKey AND kind = :kind AND itemKey = :itemKey"
    )
    suspend fun updateServerRow(
        playlistKey: String, kind: String, itemKey: String, title: String, sortKey: String, bucket: String,
        year: Int?, posterUrl: String?, tmdbId: String?, cleanTitle: String, normTitle: String, artKey: String,
    ): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertServerRow(row: VodTitleEntity): Long

    @Query("DELETE FROM vod_title WHERE playlistKey = :playlistKey AND kind = :kind AND itemKey IN (:itemKeys)")
    suspend fun deleteRows(playlistKey: String, kind: String, itemKeys: List<String>)

    @Query("DELETE FROM vod_title WHERE generation = $SERVER_GENERATION")
    suspend fun clearServerRows()

    /** Client-side search over the titles only the server has. */
    @Query(
        "SELECT itemKey, title, year, posterUrl FROM vod_title WHERE playlistKey = :playlistKey " +
            "AND kind = :kind AND generation = $SERVER_GENERATION " +
            "AND title LIKE '%' || :query || '%' ESCAPE '\\' ORDER BY sortKey LIMIT :limit"
    )
    suspend fun searchServerRows(playlistKey: String, kind: String, query: String, limit: Int): List<ServerSearchRow>

    @Query("SELECT ratingKey FROM media_server_item WHERE kind = :kind AND tmdbId = :tmdbId LIMIT 1")
    suspend fun serverRatingKeyByTmdb(kind: String, tmdbId: String): String?

    /** When the server last saw a title watched, in seconds; null when the server lacks it. */
    @Query("SELECT lastViewedAt FROM media_server_item WHERE kind = :kind AND tmdbId = :tmdbId ORDER BY lastViewedAt DESC LIMIT 1")
    suspend fun serverViewedAt(kind: String, tmdbId: String): Long?

    companion object {
        /** Long.MAX_VALUE, as a literal SQL can use. */
        const val SERVER_GENERATION = 9223372036854775807L
    }
}

data class ServerSearchRow(val itemKey: String, val title: String, val year: Int?, val posterUrl: String?)
