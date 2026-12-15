package com.aeriotv.android.feature.mediaserver

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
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
 * The request server's rows on the Movies or TV Shows tab: what has arrived and what is waiting,
 * or while searching the titles that can be requested. Trending, popular and upcoming are on the
 * Discover tab. Empty when no request server is set up.
 */
@Composable
fun rememberDiscoverRows(
    movies: Boolean,
    searching: Boolean,
    query: String,
    viewModel: DiscoverViewModel = hiltViewModel(),
): List<DiscoverRow> {
    val mine by viewModel.mine.collectAsStateWithLifecycle()
    LaunchedEffect(movies) { viewModel.checkRequests() }
    // While searching, requestable titles are cards in the results grid, not a row.
    return if (searching) emptyList() else mine[movies].orEmpty()
}

/** Titles the request server offers for [query]; empty when nothing is typed or no server is set up. */
@Composable
fun rememberRequestableResults(
    movies: Boolean,
    query: String,
    viewModel: DiscoverViewModel = hiltViewModel(),
): List<SeerrTitle> {
    val results by viewModel.results.collectAsStateWithLifecycle()
    LaunchedEffect(movies, query) { viewModel.search(movies, query) }
    return if (query.isBlank()) emptyList() else results[movies].orEmpty()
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
            overlay = row.notes[title.tmdbId]?.let { note ->
                {
                    Text(
                        note,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.75f)).padding(4.dp),
                        textAlign = TextAlign.Center,
                    )
                }
            },
        )
    }
}

fun discoverPageRows(rows: List<DiscoverRow>, open: (String) -> Unit): List<PageRow> = rows.map { row ->
    PageRow("discover:${row.title}") { PhoneRow(row, open) }
}

@Composable
internal fun PhoneRow(row: DiscoverRow, open: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        com.aeriotv.android.feature.movies.PageSectionTitle(row.title)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(end = 8.dp)) {
            items(row.items, key = SeerrTitle::tmdbId) { title ->
                Column(Modifier.width(110.dp)) {
                    MediaPosterCard(
                        item = title.asMediaItem(),
                        onClick = { open(SeerrRoutes.title(title)) },
                        modifier = Modifier.width(110.dp),
                    )
                    row.notes[title.tmdbId]?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

private fun SeerrTitle.asMediaItem() = MediaItem(
    key = "seerr:$tmdbId", title = title, year = year, rating = null,
    posterUrl = seerrPosterUrl(posterPath), category = null,
)
