<!-- Draft for the parent's bug form. The fork owner logs it. -->
**Title:** [Bug]: Every channel refresh deletes the whole saved channel list and writes it again, even when nothing changed

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android TV emulator, Android 16, with a test server and 7,800 channels

**Detailed Description**

Each time the app refreshes the channels, it deletes the channel list it has saved and writes every channel again. With a big list that is a lot of writing on a slow TV, and usually nothing has changed.

**Steps to reproduce:**

1. Add a playlist with a few thousand channels.
2. Look at the row numbers (`id`) in the `channel_snapshot` table.
3. Use Refresh Playlist, and look again.

**Expected behavior:** Only the channels that changed are written.

**Actual behavior:** Every row has a new number, so all of them were written from scratch.

**What I saw:** Channels written again at each refresh:

| | `main` | With my fix |
|---|---|---|
| First refresh, nothing changed | 7,800 | 0 |
| Again, nothing changed | 7,800 | 0 |
| One channel added in the middle | 7,801 | 1 |
| That channel gone again | 7,800 | 0 |

On my Sony TV (Android 9), with my own build, writing 7,799 channels this way took 4.7 seconds of a refresh that brought nothing new. I have not measured that TV with the fix yet.

**Cause:** `saveChannelsToCache` in `PlaylistRepository` deletes the playlist's rows and inserts the whole list.

**The fix:** The new list is compared with the saved one, and only the rows that differ are added, changed or deleted.

**Apple app:** Not checked.

I have the change ready, with tests, if you want it.
