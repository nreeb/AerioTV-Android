<!-- Draft for the parent's bug form. Not logged. -->
**Title:** [Bug]: Channels without a guide show "1440 h left", and Record sets up a 24 hour recording

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android TV emulator, Android 14, Dispatcharr and M3U playlists from made-up servers

**Detailed Description**

**Steps to reproduce:**
1. Use a playlist where some channels have no guide data.
2. In the TV guide with the Channel Preview layout, move to such a channel and read the banner.
3. Play the channel and open the info card.
4. Press Record.

**Expected behavior:** No program times where there is no program, and a recording of normal length.

**Actual behavior:**

| Channel without a guide | `main` | With my fix |
|---|---|---|
| Banner | "11:30 - 11:45, 1440 h 6 min left", 9 of 9 | no times, 9 of 9 |
| Info card in the player | "11:23 PM - 12:00 AM, 48h 36m" | channel only |
| Record from Now | "Records 11:25 PM to 12:00 AM, 24 h 34 min" | 59 min |

Channels with a guide kept their times in 15 of 15 steps with the fix. The info card and Record were tried once on each version, and nothing was recorded.

**Cause:** A channel without guide data gets one empty slot that runs to the end of the guide. The guide hides its times, but the other screens use them.

From reading the code, Record from the channel list, the cast card and Radio Mode uses the same slot. I have not seen those yet.

**Logs / screenshots:**

![1440 h 6 min left](https://raw.githubusercontent.com/nreeb/AerioTV-Android/5cabde10/docs/ready/guide-empty-slot-time/before-banner.png)

![Record sets up 24 h 34 min](https://raw.githubusercontent.com/nreeb/AerioTV-Android/5cabde10/docs/ready/guide-empty-slot-time/before-record.png)

**Not tried yet:** a phone. I saw the banner once on a real Chromecast HD, in my own build.

**Apple app:** From reading the code, the Apple TV banner should not have this. I have not checked Record there.

I have a fix ready with tests if you want it.
