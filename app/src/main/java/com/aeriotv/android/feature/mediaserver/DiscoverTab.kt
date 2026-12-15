package com.aeriotv.android.feature.mediaserver

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.aeriotv.android.core.media.seerr.SeerrRepository
import com.aeriotv.android.feature.livetv.rememberLiveTvFormFactor
import com.aeriotv.android.feature.movies.tv.TvShelf
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Whether the Discover tab exists: only once a request server is set up. */
@HiltViewModel
class DiscoverTabViewModel @Inject constructor(repository: SeerrRepository) : ViewModel() {
    val available = repository.store.setup.map { it != null }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)
}

/**
 * Trending, popular and upcoming, for movies and then TV shows, each its own sideways row. Opening
 * a title goes to its page, where it can be played from the library or requested.
 */
@Composable
fun DiscoverTabContent(viewModel: DiscoverViewModel = hiltViewModel()) {
    val rows by viewModel.rows.collectAsStateWithLifecycle()
    val open = LocalOpenPlexRoute.current
    LaunchedEffect(Unit) {
        viewModel.load(true)
        viewModel.load(false)
    }
    val all = rows[true].orEmpty() + rows[false].orEmpty()
    val isTv = rememberLiveTvFormFactor().isTv
    val start = if (isTv) 70.dp else 16.dp
    if (all.isEmpty()) {
        Text(
            "Nothing to show yet.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = start, top = 96.dp),
        )
        return
    }
    val shelves = discoverShelves(all, open)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = if (isTv) 96.dp else 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (isTv) {
            items(shelves.size, key = { all[it].title }) { i ->
                @Suppress("UNCHECKED_CAST")
                TvDiscoverRow(shelves[i] as TvShelf<Any?>, start)
            }
        } else {
            items(all.size, key = { all[it].title }) { i ->
                Column(Modifier.padding(start = start)) { PhoneRow(all[i], open) }
            }
        }
    }
}

@Composable
private fun <T> TvDiscoverRow(shelf: TvShelf<T>, start: androidx.compose.ui.unit.Dp) {
    Column {
        Text(
            shelf.title,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = start, bottom = 4.dp),
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(start = start, end = 70.dp, top = 6.dp, bottom = 6.dp),
        ) {
            items(shelf.items, key = { shelf.key(it) }) { item ->
                shelf.card(item, Modifier.width(shelf.cardWidth))
            }
        }
    }
}
