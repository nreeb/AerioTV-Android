package com.aeriotv.android.feature.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Public
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aeriotv.android.core.ui.AppTimeZone
import com.aeriotv.android.core.ui.ClockFormat
import com.aeriotv.android.core.ui.TimeZoneRules
import com.aeriotv.android.core.ui.rememberAppZoneId
import com.aeriotv.android.core.ui.rememberClockMode
import com.aeriotv.android.ui.settings.SettingsPickerOption
import com.aeriotv.android.ui.settings.SettingsPickerRow
import com.aeriotv.android.ui.settings.SettingsSection
import kotlinx.coroutines.delay
import java.util.Date
import java.util.TimeZone

/**
 * Settings > Appearance > Time Zone. Each choice shows the time it is there
 * now, so the right one is the one that matches the clock on the wall.
 */
@Composable
internal fun TimeZoneSettingsSection(isTv: Boolean) {
    val choice by AppTimeZone.choice.collectAsStateWithLifecycle()
    val zoneId = rememberAppZoneId()
    val clockMode = rememberClockMode()
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L - System.currentTimeMillis() % 60_000L)
            now = System.currentTimeMillis()
        }
    }
    val options = remember(now, zoneId, clockMode) {
        val format = ClockFormat.short(clockMode)
        fun timeIn(zone: TimeZone) = format.apply { timeZone = zone }.format(Date(now))
        val byHand = (TimeZoneRules.CITIES + TimeZoneRules.FIXED).map { id ->
            SettingsPickerOption(id, TimeZoneRules.label(id), timeIn(TimeZoneRules.zoneFor(id, TimeZone.getDefault(), now)))
        }
        listOf(SettingsPickerOption(TimeZoneRules.AUTOMATIC, "Automatic", "Your device's time zone")) + byHand
    }
    SettingsSection(
        header = "Time Zone",
        footer = if (isTv) null else "If program times are off, pick the city or UTC offset that shows the right time now. Applies to this device only.",
    ) {
        SettingsPickerRow(
            title = "Time Zone",
            options = options,
            selected = choice,
            onSelect = AppTimeZone::set,
            leadingIcon = Icons.Filled.Public,
            tvChoiceSheet = true,
            footer = if (isTv) "Pick the one that shows the right time now." else null,
        )
    }
}
