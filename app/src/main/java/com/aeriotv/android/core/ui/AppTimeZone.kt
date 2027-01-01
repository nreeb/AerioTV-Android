package com.aeriotv.android.core.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.TimeZone

/**
 * Settings > Appearance > Time Zone, put into effect as the process's default
 * zone. Every clock, day heading and event time read from a channel name
 * already goes through that default, so none of them can disagree. What goes to
 * a server is written in UTC and does not change.
 *
 * Kept per device and out of sync: a phone travels, the TV at home does not.
 * SharedPreferences because it has to be read before the first guide is built.
 */
object AppTimeZone {
    private const val FILE = "app_time_zone"
    private const val KEY = "choice"

    private var prefs: SharedPreferences? = null

    /** The device's own zone. Kept, so a change never puts it in effect for a moment on the way. */
    private var device: TimeZone = TimeZone.getDefault()

    private val _choice = MutableStateFlow(TimeZoneRules.AUTOMATIC)
    val choice: StateFlow<String> = _choice

    /** The zone in effect. A formatter keeps the zone it was made with, so a remembered one is keyed on this. */
    private val _zoneId = MutableStateFlow(TimeZone.getDefault().id)
    val zoneId: StateFlow<String> = _zoneId

    fun init(context: Context) {
        val store = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        prefs = store
        device = TimeZone.getDefault()
        _choice.value = store.getString(KEY, null)?.takeIf(TimeZoneRules::isKnown) ?: TimeZoneRules.AUTOMATIC
        apply()
        // Android puts the device's zone back into the process when it changes.
        context.registerReceiver(
            object : BroadcastReceiver() {
                override fun onReceive(c: Context, intent: Intent) {
                    device = intent.getStringExtra("time-zone")?.let { TimeZone.getTimeZone(it) } ?: TimeZone.getDefault()
                    apply()
                }
            },
            IntentFilter(Intent.ACTION_TIMEZONE_CHANGED),
        )
    }

    fun set(value: String) {
        if (!TimeZoneRules.isKnown(value)) return
        _choice.value = value
        prefs?.edit()?.putString(KEY, value)?.apply()
        apply()
    }

    @Synchronized
    private fun apply() {
        val zone = TimeZoneRules.zoneFor(_choice.value, device, System.currentTimeMillis())
        TimeZone.setDefault(zone)
        _zoneId.value = zone.id
    }
}

/** The zone in effect, so remembered time text is made again when it changes. */
@Composable
fun rememberAppZoneId(): String = AppTimeZone.zoneId.collectAsState().value
