# groups (issue 270): a moved group is hidden

Real Chromecast HD, Android 14, 2026-12-29, 08:10 to 08:46 US Mountain. Builds from run 52180945414, scripts of `aa783c30`.
**It ran over Tailscale**, not on the TV's own network: ping 197 ms on average (75 to 410), 30 of 30 answered, the connection did not drop.
This item plays no video. The holds of OK are timed on the TV itself, so the link does not change how long a key is down.

| | Parent | With the fix |
|---|---|---|
| Hidden after it was put down with OK | 2 of 2 (Sports, Music) | 0 of 2 |
| Hidden after it was put down with Back | 0 of 2 (Kids, Films) | 0 of 2 |
| First hold of OK turned the group Off instead of picking it up | 4 of 4 | 0 of 4 |
| All Channels after the first move | at the bottom of Groups | stays on top |
| Crashes while starting | 0 | 0 |

- One run per build. No press came late or doubled that could be seen, and nothing was repeated.
- In the text, the first channel on the guide is 2 instead of 1 after a move on the fixed build. The guide is behind the panel in
  the pictures, so it is not known whether it was only scrolled by one row. Not looked into.
- The owner's own app was the same before and after, and the test app was removed.
