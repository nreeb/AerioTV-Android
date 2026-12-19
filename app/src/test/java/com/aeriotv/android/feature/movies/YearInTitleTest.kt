package com.aeriotv.android.feature.movies

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class YearInTitleTest {
    @Test
    fun yearComesFromTheTitleWhenTheFieldIsEmpty() {
        assertEquals(2026, yearInTitle("'Tis the Season for Setups (2026)"))
        assertNull(yearInTitle("'Tis the Season for Setups"))
    }
}
