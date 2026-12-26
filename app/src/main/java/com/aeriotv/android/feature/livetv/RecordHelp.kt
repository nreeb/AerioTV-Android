package com.aeriotv.android.feature.livetv

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * How to record, in words. Only ways this playlist offers are named: a later program can be
 * scheduled with a server that records, and without one a program that is on now is recorded to
 * this device. The player here offers Record on every playlist; the parent app's does not, so its
 * version of this names the player only with a server.
 */
object RecordHelp {
    fun ways(toServer: Boolean): List<Pair<String, String>> = buildList {
        add("A show that is on now" to "Press and hold it in the guide, then choose Record from Now. You don't need to open the channel.")
        add(
            "A future show" to if (toServer) {
                "Scroll the guide to the show, press and hold it, then choose Record."
            } else {
                "This playlist can't schedule ahead. Record the show once it is on."
            },
        )
        add("From the channel list" to "Press and hold a channel, then choose Record from Now.")
        add("While watching" to "Show the player controls and tap Record.")
        add("Your recordings" to "Find, stop or delete them on the DVR tab.")
    }

    /** Under "No Recordings" on the DVR tab. */
    fun noRecordings(canRecord: Boolean, isTv: Boolean): String {
        if (!canRecord) return "Your account can't schedule recordings."
        val hold = if (isTv) "hold OK on" else "press and hold"
        val player = if (isTv) ", or use the Record button in the player" else ", or tap Record in the player"
        return "To record, $hold a channel or guide program and choose Record$player."
    }
}

/** Phone and tablet guide: a "How to record" row that opens [RecordHelp.ways]. */
@Composable
fun RecordHelpRow(toServer: Boolean, modifier: Modifier = Modifier) {
    var open by rememberSaveable { mutableStateOf(false) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { open = true }
            .heightIn(min = 36.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.FiberManualRecord,
            contentDescription = null,
            tint = Color(0xFFFF4757),
            modifier = Modifier.size(12.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "How to record",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
    if (!open) return
    AlertDialog(
        onDismissRequest = { open = false },
        title = { Text("How to record") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                RecordHelp.ways(toServer).forEach { (title, body) -> RecordHelpItem(title, body) }
            }
        },
        confirmButton = { TextButton(onClick = { open = false }) { Text("Got it") } },
    )
}

@Composable
private fun RecordHelpItem(title: String, body: String) {
    Column {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Text(body, style = MaterialTheme.typography.bodyMedium)
    }
}
