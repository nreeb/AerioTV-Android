# Evidence for upstream issues and pull requests

Screenshots and logs that back the rows in `docs/upstream-ledger.md` on EnhancedMain. One folder per ledger item. Fork only; never part of a branch offered to a parent.

## reminders-follow-moved (parent issue 237)
Phone emulator (Pixel 8, API 36), 2026-12-23, branch `ready/reminders-follow-moved`, test M3U and XMLTV with made-up channels.
- 01: reminder set on Moving Show at 2:30 PM. Alarm at 14:25.
- 02: the guide moved it to 3:00 PM; after a refresh the reminder is on the new slot (Cancel Reminder). Alarm at 14:55. Log: `[REMINDER] 1 reminder(s) followed their program to a new time`.
- Not pictured: a further move of 2 hours was left alone, alarm unchanged.

## reminders-lost-on-restart
Phone emulator (Pixel 8, API 36), 2026-12-23, parent main 75b8ca52 plus the unrelated reminders commit. From `dumpsys alarm`:
- Two reminders set: alarms at 14:55 and 16:25.
- After a restart, app not opened: no alarms.
- After opening the app: both alarms back.

## search-lost-on-back
Same build and emulator, made-up library of 200 movies.
- 01: Movies searched for 000150, one result.
- 02: after opening that title and pressing Back: search closed, full list shown.

## Fixes for the two items above, tried 2026-12-23 on the same emulator
- reminders-lost-on-restart, branch `ready/reminders-after-restart`: after a restart, app not opened, both alarms (14:55 and 16:25) are set. Log: `ReminderBoot: [REMINDER] 2 reminder alarm(s) set again after a restart`.
- search-lost-on-back, branch `ready/search-kept-on-back`, picture 03: after opening a title and pressing Back, the search for 000150 and its result are still there and the keyboard is down. Playing the title and backing out keeps it too. Leaving the tab clears it.
- Not tried on a TV or a physical phone.

## startup-crash (parent pull request 217)
- crash.txt: the crash as logged on the Android 14 (API 34) phone emulator, 2026-12-20, from a build of this fork.
- Parent main 75b8ca52 has the same order: `bootstrap()` runs at PlaylistViewModel.kt line 513, `playlistTasks` is set at line 791.
- Not reproduced on parent main: 9 finished cold starts on a loaded Android 16 emulator, 2026-12-23, no crash.

## guide-save (parent issue 241)
Phone emulator (Pixel 8, API 36), 2026-12-23. Made-up M3U and XMLTV: 7,894 channels, 63,152 programs. Times from the app's own `[EPG] cache save` log line.

| Save | Parent main 75b8ca52 | Branch `ready/guide-save-plan` |
|---|---|---|
| First | 9,538 ms | 3,235 ms |
| Refresh 1 | 14,460 ms | 3,238 ms |
| Refresh 2 | 15,259 ms | 3,316 ms |

## unchanged-playlist (parent issue 242)
Same emulator and date. Made-up 20,000 channel M3U (3.0 MB) with an ETag, never changed. The clock was moved forward 6 hours four times and the app's own background job was run each time, with the app closed.

| | Parent main 75b8ca52 | Branch `ready/m3u-unchanged-skip` |
|---|---|---|
| Server answers | 200, 200, 200, 200 | 200, 304, 304, 304 |
| Sent | 11.8 MB | 3.0 MB |

Opening the app right after downloaded nothing on either.

## large-library (parent issue 239): not reproduced on the emulator
Same emulator and date. Made-up Xtream library of 133,000 movies with shuffled titles, already loaded once. Seconds from process start to the full Movies list, three cold starts each.

| | Start 1 | Start 2 | Start 3 |
|---|---|---|---|
| Parent main 75b8ca52 | 5.5 | 5.6 | 5.6 |
| Branch `ready/library-last-order` | 5.2 | 5.1 | 5.1 |

The app itself takes about 4.7 s to get going on both, so the library is well under a second either way on this PC. The 77 s and 89 s in the issue were measured on a Chromecast HD with a fork build that also had media server code. See the next section for parent main on that TV.

## large-library (parent issue 239): reproduced on a Chromecast HD
2026-12-23, Android 14. Release builds installed as a separate app (only the application ID and signing key changed). Same made-up library of 133,000 movies, saved once by the parent build, then the fixed build installed over it. Seconds from process start.

| | Start 1 | Start 2 | Start 3 | Start 4 |
|---|---|---|---|---|
| Parent main 75b8ca52: full list | not there after about 190 | 169.4 | 134.5 | not run |
| `ready/library-last-order`: saved list shown | none saved yet | 5.4 | 5.1 | 5.4 |
| `ready/library-last-order`: fresh list | 38.8 | 18.7 | 32.3 | 34.3 |

The app stayed on Live TV; times are from its log, not from watching the Movies tab. The very first save of the library took about 11 minutes on the parent build; the fixed build was not timed for that.

## Open parent pull requests, 2026-12-23
TV emulator, Android 16, 1080p. Debug builds of each pull request's exact head commit; "before" is parent main 75b8ca52. Made-up M3U list, guide and video stream on loopback (the stream has no sound). Pictures are in `pr-235`, `pr-234` and `pr-218`.

- **235, head a82e18cd.** Seen: one time style in header, clock, cells and player; a focused five minute program shows a ringed tile with its title (blank before); the now line is behind the letters (`now-line-zoom.png`); a failed Test Connection reads "Failed to load: The server reported a problem. (Error 503) Try again in a moment." with no address. Not seen: the failure card focus rings, the hint strip with the mini player up, 24 hour time.
- **234, head 51d242a4.** Press Refresh (server answers after 28 s), open channel 3, change to channel 2, wait for the list. Parent main: tuned 3, 2, then 3 again by itself the second the list arrived (1 run). Branch: tuned 3, 2 and stayed (2 runs). The other two faults in that pull request were not tried.
- **218, head 9af30718.** Right on the remote moves the slider 50 ms a press and stops at +3000. Channel 2 kept +3000 after the app was stopped and opened again; channel 1 stayed at 0. Not heard, since the stream has no sound.
- **190, head c1705a07.** Its unit tests do not compile: `EpgPaintIndexTest` needs Robolectric, which the parent does not have. With that one file removed: 1453 run, 0 failed, 24 skipped.
- **Apple 170.** iPhone and Apple TV guide pictures from simulator run 51253939433 show the one time style. Nothing else in it was on screen.
- **207, head 6e96a309.** Unit tests on its own code: github 1450 run, play 1447 run, 0 failed, 24 skipped in each.
- **227, head 7d7ec8b3.** TV emulator, Android 16. Made-up 10 minute Xtream movie on loopback (`pr-227/vod.py`); the server accepts requests for 60 s to 75 s and never sends them. Clean install each run. Parent main: froze at 59.97 s, "Playback Problem" card after 102 s, retried the same spot, still frozen when stopped 135 s in (1 run). Branch: froze at the same spot, playing again after 26.8 s both times, at 120 s with "Skipped a part that wouldn't load" (2 runs). Weakness found: the jumps to 70 s and 90 s sent no request, because the silent request held the loader until its 30 s timeout, so it skipped 60 s where 30 s would have done. The new server session part was not exercised (Dispatcharr addresses only).
- **227 again, head f54172fe** (ends the silent request on each jump). Same test: playing again after 15.5 s in both runs, from 90 s, so 30 s of the movie skipped instead of 60 s. Unit tests: github 1465 run, play 1462 run, 0 failed, 24 skipped in each.
