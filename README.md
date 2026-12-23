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
