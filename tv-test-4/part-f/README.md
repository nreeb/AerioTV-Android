# TV test 4, part F: background refresh (issue 250)

Real Chromecast HD, Android 14, 2026-12-27, in the daytime. Made-up playlist of 40 channels, no guide.
Separate test app; the owner's own app was not touched (same file checksum and update time before and after).

It did not run on the two nights planned: the laptop slept on 12-25 and the TV was in use on 12-26.
The interval was set to 1 hour (the default is 6), and each build was watched for about 77 minutes, not a night.

| Build | App opened, then left | Refresh runs after that | Result |
|---|---|---|---|
| Parent main | before 07:27 | 07:28 and 07:32 | both "Playback active; deferring background refresh", RETRY, 0 playlist downloads in 78 minutes |
| With the fixes | 08:57 | 10:18 | "Background refresh OK: 40 channels", SUCCESS, playlist downloaded at 10:18:09 |

Nothing had been played in either build, and the TV was asleep during the parent's runs. **The bug and the fix both show on the real TV.**

## Read this before quoting the numbers

- The fixed build also refreshed at 08:53:49. That run does **not** prove the fix: it came just after the
  install, before the app had been opened. The 08:57:15 download is the app opening. The run that counts
  is 10:18, in the same process (21229) that had been opened at 08:57 and left with Home.
- The 10:18 run came when the test woke the TV with a key press; the app stayed closed. So the TV was awake
  for that run, and asleep for the parent's two.
- **Refresh on a sleeping TV waits for Android, with or without the fix.** The next hourly run was due at 09:53
  and had not started by 10:15. The job states show why: the device was dozing and the job's network condition
  was not met (`readyNotDozing: false`, unsatisfied `CONNECTIVITY`). The parent's third try was held the same way,
  so its 0 downloads in 78 minutes is two refusals and then this wait, not a refusal every few minutes.
  Whether a refresh gets through during a whole night asleep was not tested.

## Files

- `watch.txt`: worker log lines. The epoch times are the TV's; other times are the laptop's. The "fixes watched
  until" start is when watching began, 08:58. Lines from another app's workers were removed.
- `second-check.txt`: the 10:18 run and the server's list of downloads.
- `ticks.txt`: process, sleep state and download count every 4 minutes (the count restarts at the fixed build).
- `job-parent.txt`, `job-fixes.txt`: the refresh job's state when each part ended (this app's job only).
- `interval-1-hour.png`, `fixes-open.png`: the setting, and the fixed build opened at 08:57 (the TV clock is an hour behind).
