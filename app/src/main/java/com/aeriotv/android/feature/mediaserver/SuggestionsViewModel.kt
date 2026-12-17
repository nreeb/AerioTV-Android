package com.aeriotv.android.feature.mediaserver

import androidx.lifecycle.ViewModel
import com.aeriotv.android.core.media.seerr.SeerrRepository
import com.aeriotv.android.core.media.seerr.SeerrTitle
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

/** Asks the request server for titles that belong on a row beside the library's own. */
@HiltViewModel
class SuggestionsViewModel @Inject constructor(private val repository: SeerrRepository) : ViewModel() {
    /** What the server recommends for each of [seeds], one list per title. */
    suspend fun recommendations(seeds: List<Int>, isMovie: Boolean): List<List<SeerrTitle>> = coroutineScope {
        seeds.map { id -> async { repository.recommendations(id, isMovie)?.items.orEmpty().filter { it.isMovie == isMovie } } }
            .awaitAll()
    }

    /** Movies tagged with each of the [keywords]; a keyword the server does not know adds nothing. */
    suspend fun tagged(keywords: List<String>): List<List<SeerrTitle>> = coroutineScope {
        keywords.map { word ->
            async {
                val id = repository.keywordId(word) ?: return@async emptyList()
                repository.moviesByKeyword(id)?.items.orEmpty().filter { it.isMovie }
            }
        }.awaitAll()
    }
}
