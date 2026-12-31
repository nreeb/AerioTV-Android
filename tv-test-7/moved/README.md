# moved (issue 237): does a reminder follow a program that moved in the guide

Real Chromecast HD, Android 14, 2026-12-31, 16:53 to 17:31 US Mountain. Builds from run 52963617431 (parent main da8ce45f, and the same with only this change), scripts of
`ledger/tv-test-7`. A made-up M3U playlist with a guide. Four shows at 6:00 PM, each on its own channel, each with a reminder set with the remote. Then a refresh with a new guide.
One run of the four shows on each build. The alarm times come from the TV's own list; a reminder comes 5 minutes before its show.

| Show in the new guide | Reminder on it, parent | Reminder on it, with the change |
|---|---|---|
| 30 minutes later | no | yes |
| 30 minutes earlier | no | yes |
| 2 hours later | no | no, as meant |
| Not moved | yes | yes |

| Alarms on the TV | Parent | With the change |
|---|---|---|
| Before the new guide | 5:55 PM | 5:55 PM |
| After it | 5:55 PM | 5:25, 5:55 and 6:25 PM |

- **The change does what issue 237 asks for on a real TV.** The same as on the emulator.
- Not tried: waiting for the alert itself. The test app was removed before any was due.
- No crash while starting. The owner's app was the same before and after.
