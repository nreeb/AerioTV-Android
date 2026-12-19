package com.aeriotv.android.core.media.match

import com.aeriotv.android.feature.movies.yearInTitle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NewTitleRecheckTest {
    @Test
    fun picksNewestUncheckedFirst() {
        val picked = NewTitleRecheck.pick(listOf("100", "19702", "5000", "300"), checked = setOf("5000"), limit = 2)
        assertEquals(listOf("19702", "300"), picked)
    }

    @Test
    fun picksNothingOnceAllChecked() {
        assertEquals(emptyList<String>(), NewTitleRecheck.pick(listOf("1", "2"), checked = setOf("1", "2")))
    }

    @Test
    fun liveCopyWithTheSameTmdbIdIsTheSameTitle() {
        val server = MatchTitle("19702", "1772765", "tis the season for setups", 2026)
        val live = listOf(
            MatchTitle("uuid-a", "1772765", "tis the season for setups", 2026),
            MatchTitle("uuid-b", "999", "something else", 2026),
        )
        assertEquals(listOf("uuid-a"), NewTitleRecheck.sameTitle(server, live).map { it.id })
    }

    @Test
    fun liveCopyWithAnotherTmdbIdIsNotTheSameTitle() {
        val server = MatchTitle("19702", "1772765", "tis the season for setups", 2026)
        val live = listOf(MatchTitle("uuid-a", "42", "tis the season for setups", 2026))
        assertEquals(emptyList<MatchTitle>(), NewTitleRecheck.sameTitle(server, live))
    }

    @Test
    fun yearComesFromTheTitleWhenTheFieldIsEmpty() {
        assertEquals(2026, yearInTitle("'Tis the Season for Setups (2026)"))
        assertNull(yearInTitle("'Tis the Season for Setups"))
    }
}
