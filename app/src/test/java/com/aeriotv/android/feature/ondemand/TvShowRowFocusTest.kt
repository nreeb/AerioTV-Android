package com.aeriotv.android.feature.ondemand

import android.app.Application
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import com.aeriotv.android.testing.ComponentActivityRule
import com.aeriotv.android.ui.tv.TvFocusRow
import com.aeriotv.android.ui.tv.tvFocusRow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Up and Down on a show's TV page go one row at a time, from any column. */
@OptIn(ExperimentalTestApi::class, ExperimentalComposeUiApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class, qualifiers = "w960dp-h540dp-land-television")
class TvShowRowFocusTest {
    @get:Rule(order = 0) val activity = ComponentActivityRule()
    @get:Rule(order = 1) val compose = createComposeRule()

    private val buttons = listOf("Play", "Trailer", "Watchlist", "TMDB", "More").associateWith { FocusRequester() }

    private fun show(seasons: Int, episodes: Int, selected: Int = 1) {
        val hero = TvFocusRow(entry = buttons.getValue("Play"))
        val season = TvFocusRow()
        val episode = TvFocusRow()
        val seasonShown = season.takeIf { seasons > 1 }
        var current by mutableIntStateOf(selected)
        compose.setContent {
            val inputMode = LocalInputModeManager.current
            SideEffect { inputMode.requestInputMode(InputMode.Keyboard) }
            LazyColumn(Modifier.fillMaxSize()) {
                item {
                    TvDetailHero(
                        artUrl = null, title = "Show", metaParts = emptyList(), rating = null, plot = null,
                        modifier = Modifier.tvFocusRow(hero, down = seasonShown ?: episode),
                    ) {
                        buttons.forEach { (label, focus) ->
                            TvHeroActionButton(label, Icons.Filled.PlayArrow, onClick = {}, modifier = Modifier.focusRequester(focus))
                        }
                    }
                }
                if (seasons > 1) item {
                    SeasonPicker(
                        seasons = (1..seasons).toList(), selected = current, onSelect = { current = it },
                        onLongPress = {},
                        edgeInset = TV_DETAIL_INSET, isTv = true, entry = season.entry,
                        modifier = Modifier.tvFocusRow(season, up = hero, down = episode),
                    )
                }
                item {
                    LazyRow(Modifier.tvFocusRow(episode, up = seasonShown ?: hero)) {
                        items((1..episodes).toList()) {
                            TvEpisodeCard("Episode $it", null, it, null, null, onClick = {}, onToggleWatched = {}, modifier = Modifier)
                        }
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    private fun startOn(label: String) {
        compose.runOnIdle { buttons.getValue(label).requestFocus() }
        focused(label)
    }

    private fun press(keys: List<Key>) = keys.forEach { key ->
        compose.onRoot().performKeyInput { pressKey(key) }
        compose.waitForIdle()
    }

    private fun focused(label: String) =
        compose.onNode(hasClickAction() and hasText(label)).assertIsFocused()

    @Test
    fun `down from every button lands on the season row`() {
        show(seasons = 2, episodes = 10)
        buttons.keys.forEach {
            startOn(it)
            press(listOf(Key.DirectionDown))
            focused("Season 1")
        }
    }

    @Test
    fun `down from the seasons reaches a lone episode, and up comes back`() {
        show(seasons = 6, episodes = 1)
        startOn("Play")
        press(listOf(Key.DirectionDown, Key.DirectionRight, Key.DirectionRight, Key.DirectionRight))
        focused("Season 4")
        press(listOf(Key.DirectionDown))
        focused("Episode 1")
        press(listOf(Key.DirectionUp))
        focused("Season 1")
        press(listOf(Key.DirectionUp))
        focused("Play")
    }

    @Test
    fun `up from a far episode lands on the season row`() {
        show(seasons = 2, episodes = 10)
        startOn("Play")
        press(listOf(Key.DirectionDown, Key.DirectionDown, Key.DirectionRight, Key.DirectionRight, Key.DirectionRight))
        focused("Episode 4")
        press(listOf(Key.DirectionUp))
        focused("Season 1")
    }

    @Test
    fun `up from any season lands on the first button`() {
        show(seasons = 8, episodes = 10, selected = 5)
        startOn("More")
        press(listOf(Key.DirectionDown))
        focused("Season 5")
        press(listOf(Key.DirectionUp))
        focused("Play")
    }

    @Test
    fun `a selected season past the end of the row still takes focus`() {
        show(seasons = 30, episodes = 10, selected = 25)
        startOn("Play")
        press(listOf(Key.DirectionDown))
        focused("Season 25")
    }

    @Test
    fun `the active season follows the watch history until one is picked`() {
        val seasons = linkedSetOf(0, 1, 2, 3)
        assertEquals(1, activeSeason(seasons, picked = null, watching = null))
        assertEquals(3, activeSeason(seasons, picked = null, watching = 3))
        assertEquals(2, activeSeason(seasons, picked = 2, watching = 3))
        assertEquals(3, activeSeason(seasons, picked = 9, watching = 3))
        assertEquals(0, activeSeason(emptySet(), picked = null, watching = null))
    }

    @Test
    fun `a show with one season goes straight to its episodes`() {
        show(seasons = 1, episodes = 10)
        startOn("More")
        press(listOf(Key.DirectionDown))
        focused("Episode 1")
        press(listOf(Key.DirectionUp))
        focused("Play")
    }
}
