# similar (issue 281): new groups next to similar ones

Real Chromecast HD, Android 14, 2026-12-31, 09:43 to 09:58 US Mountain. Build from run 52963617431 with this change and the one for 280, which it builds on; scripts of
`ledger/tv-test-7`. The changed build only: the parent has no such option. A made-up playlist in Manual order gets a new group, "Hockey | WHL".

| Option | Place of the new group |
|---|---|
| Off, as it comes | at the bottom, below All Channels |
| On, after a restart | behind "Hockey \| AHL", the last Hockey group |
| Off again, after a restart | at the bottom |
| On again, after a restart | behind "Hockey \| AHL" |

- **The option works on a real TV.** The same as on the emulator. The script pressed the option by touch.
- Not tried: sync between two devices.
- No crash while starting. The owner's app was the same before and after, and the test app was removed.
