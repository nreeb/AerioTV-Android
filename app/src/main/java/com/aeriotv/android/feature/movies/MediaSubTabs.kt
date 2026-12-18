package com.aeriotv.android.feature.movies

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aeriotv.android.core.media.MediaServerLibrary
import com.aeriotv.android.core.media.seerr.SeerrRepository
import com.aeriotv.android.ui.tv.TvPill
import com.aeriotv.android.feature.movies.tv.TvShelf
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** The views of the Movies and TV Shows tabs. */
enum class MediaSubTab(val label: String) {
    FOR_YOU("For You"),
    LIBRARY("Search and Library"),
    /** Collections, then studios or networks, as tiles (see BrowseModel). */
    BROWSE("Browse"),
}

/** The sub-tabs exist only with a media server or request server connected; without one the tab is as before. */
@HiltViewModel
class MediaSubTabViewModel @Inject constructor(library: MediaServerLibrary, seerr: SeerrRepository) : ViewModel() {
    val enabled = combine(library.serverConnected, seerr.store.setup) { server, setup -> server || setup != null }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    /** Whether there is a request server, which the studio and network rows need. */
    val requests = seerr.store.setup.map { it != null }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)
}

/**
 * The switcher on TV: a shelf, so D-pad focus and the return from a detail page work as for any
 * other row. The holiday in season ([season]) follows the views; pressing it opens that collection.
 */
fun subTabShelf(
    selected: MediaSubTab,
    onSelect: (MediaSubTab) -> Unit,
    season: SeasonalCollection? = null,
    seasonActive: Boolean = false,
    onSeason: (SeasonalCollection) -> Unit = {},
): TvShelf<ViewChoice> = TvShelf(
    title = "View",
    items = BrowseModel.viewChoices(season),
    key = { it.key },
    cardWidth = 150.dp,
) { choice, modifier ->
    when (choice) {
        is ViewChoice.Tab -> TvPill(choice.tab.label, selected == choice.tab, onClick = { onSelect(choice.tab) }, modifier = modifier)
        is ViewChoice.Season -> TvPill(
            "${choice.collection.emoji} ${choice.collection.label}", seasonActive,
            onClick = { onSeason(choice.collection) }, modifier = modifier,
        )
    }
}

/** The switcher on phones, with the holiday in season after the views. */
@Composable
fun SubTabRow(
    selected: MediaSubTab,
    onSelect: (MediaSubTab) -> Unit,
    season: SeasonalCollection? = null,
    seasonActive: Boolean = false,
    onSeason: (SeasonalCollection) -> Unit = {},
) {
    EdgeToEdgePillRow {
        items(MediaSubTab.entries.size, key = { MediaSubTab.entries[it].name }) { i ->
            val tab = MediaSubTab.entries[i]
            GenrePill(tab.label, selected == tab) { onSelect(tab) }
        }
        if (season != null) item(key = "season") {
            GenrePill("${season.emoji} ${season.label}", seasonActive) { onSeason(season) }
        }
    }
}
