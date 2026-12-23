package com.aeriotv.android.feature.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.aeriotv.android.core.data.db.dao.ReminderDao
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Sets every reminder still ahead again after the device restarts.
 * AlarmManager drops all alarms on a restart, so without this a reminder is
 * silent until the app is opened. PackageReplacedReceiver does the same after
 * an app update.
 *
 * ReminderEntity does not store the channel id, so an alarm set here loses
 * the banner's tap-to-tune, not the reminder itself.
 */
@AndroidEntryPoint
class ReminderBootReceiver : BroadcastReceiver() {

    @Inject lateinit var reminderDao: ReminderDao

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val app = context.applicationContext
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val now = System.currentTimeMillis()
                // Reminders whose playlist is not on this device get no alarm (ReminderVisibility).
                val ahead = reminderDao.allVisibleScopesOnce().filter { ReminderVisibility.stillAhead(it, now) }
                ahead.forEach { ReminderAlarms.schedule(app, it, now) }
                Log.i(TAG, "[REMINDER] ${ahead.size} reminder alarm(s) set again after a restart")
            } catch (t: Throwable) {
                Log.w(TAG, "reminders not set after a restart", t)
            } finally {
                pending.finish()
            }
        }
    }

    private companion object { const val TAG = "ReminderBoot" }
}
