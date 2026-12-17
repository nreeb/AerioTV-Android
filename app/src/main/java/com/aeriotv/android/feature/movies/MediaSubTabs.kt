package com.aeriotv.android.feature.movies

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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

/** The two views of the Movies and TV Shows tabs. */
enum class MediaSubTab(val label: String) {
    FOR_YOU("For You"),
    LIBRARY("Search and Library"),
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

/** The switcher on TV: a shelf, so D-pad focus and the return from a detail page work as for any other row. */
fun subTabShelf(selected: MediaSubTab, onSelect: (MediaSubTab) -> Unit): TvShelf<MediaSubTab> = TvShelf(
    title = "View",
    items = MediaSubTab.entries,
    key = { it.name },
    cardWidth = 150.dp,
) { tab, modifier ->
    TvPill(tab.label, selected == tab, onClick = { onSelect(tab) }, modifier = modifier)
}

/** The switcher on phones. */
@Composable
fun SubTabRow(selected: MediaSubTab, onSelect: (MediaSubTab) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MediaSubTab.entries.forEach { tab -> GenrePill(tab.label, selected == tab) { onSelect(tab) } }
    }
}
