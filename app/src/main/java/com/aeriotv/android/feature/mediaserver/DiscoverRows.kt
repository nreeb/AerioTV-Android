package com.aeriotv.android.feature.mediaserver

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aeriotv.android.core.media.seerr.SeerrTitle
import com.aeriotv.android.feature.movies.MediaItem
import com.aeriotv.android.feature.movies.MediaPosterCard
import com.aeriotv.android.feature.movies.PageRow
import com.aeriotv.android.feature.movies.tv.TV_POSTER_WIDTH
import com.aeriotv.android.feature.movies.tv.TvPosterCard
import com.aeriotv.android.feature.movies.tv.TvShelf

/**
 * The request server's rows for one tab: trending, popular and upcoming, or while searching the
 * titles that can be requested. Empty when no request server is set up.
 */
@Composable
fun rememberDiscoverRows(
    movies: Boolean,
    searching: Boolean,
    query: String,
    viewModel: DiscoverViewModel = hiltViewModel(),
): List<DiscoverRow> {
    val rows by viewModel.rows.collectAsStateWithLifecycle()
    val results by viewModel.results.collectAsStateWithLifecycle()
    LaunchedEffect(movies) { viewModel.load(movies) }
    LaunchedEffect(movies, query) { viewModel.search(movies, query) }
    if (!searching) return rows[movies].orEmpty()
    val found = results[movies].orEmpty()
    return if (found.isEmpty()) emptyList() else listOf(DiscoverRow("Available to Request", found))
}

fun discoverShelves(rows: List<DiscoverRow>, open: (String) -> Unit): List<TvShelf<*>> = rows.map { row ->
    TvShelf(
        title = row.title,
        items = row.items,
        key = { it.tmdbId },
        cardWidth = TV_POSTER_WIDTH,
    ) { title, modifier ->
        TvPosterCard(
            title = title.title,
            year = title.year,
            posterUrl = seerrPosterUrl(title.posterPath),
            rating = "",
            onClick = { open(SeerrRoutes.title(title)) },
            modifier = modifier,
        )
    }
}

fun discoverPageRows(rows: List<DiscoverRow>, open: (String) -> Unit): List<PageRow> = rows.map { row ->
    PageRow("discover:${row.title}") { PhoneRow(row, open) }
}

@Composable
private fun PhoneRow(row: DiscoverRow, open: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        com.aeriotv.android.feature.movies.PageSectionTitle(row.title)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(end = 8.dp)) {
            items(row.items, key = SeerrTitle::tmdbId) { title ->
                MediaPosterCard(
                    item = title.asMediaItem(),
                    onClick = { open(SeerrRoutes.title(title)) },
                    modifier = Modifier.width(110.dp),
                )
            }
        }
    }
}

private fun SeerrTitle.asMediaItem() = MediaItem(
    key = "seerr:$tmdbId", title = title, year = year, rating = null,
    posterUrl = seerrPosterUrl(posterPath), category = null,
)
