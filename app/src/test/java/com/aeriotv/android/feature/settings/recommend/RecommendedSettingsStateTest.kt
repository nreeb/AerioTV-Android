package com.aeriotv.android.feature.settings.recommend

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/** What the page keeps when a check runs again: after Apply, on Check Again, and on opening it. */
class RecommendedSettingsStateTest {

    private fun rec(id: String) = SettingRecommendation(
        id = id,
        title = id,
        location = "Player",
        currentLabel = "Off",
        recommendedLabel = "On",
        reason = "",
        change = RecommendedChange.AudioPassthrough(true),
    )

    private val declined = RecommendedSettingsUiState(
        loading = true,
        recommendations = listOf(rec("a"), rec("b")),
        unchecked = setOf("b"),
        lastApplied = listOf("a"),
    )

    @Test fun whatWasUntickedStaysUntickedAfterApply() {
        val after = declined.withResult(listOf(rec("b")), keepApplied = true)
        assertEquals(setOf("b"), after.unchecked)
        assertEquals(listOf("a"), after.lastApplied)
        assertFalse(after.loading)
    }

    @Test fun aSuggestionThatWentAwayIsTickedWhenItReturns() {
        val gone = declined.withResult(listOf(rec("a")), keepApplied = false)
        assertEquals(emptySet<String>(), gone.unchecked)
        assertEquals(emptySet<String>(), gone.withResult(listOf(rec("b")), keepApplied = false).unchecked)
    }

    @Test fun aNewCheckClearsTheAppliedLine() {
        assertEquals(emptyList<String>(), declined.withResult(declined.recommendations, keepApplied = false).lastApplied)
    }
}
