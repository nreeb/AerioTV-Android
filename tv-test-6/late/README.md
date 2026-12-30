# late (issue 272): a channel whose server needs 20 s before it sends anything

Real Chromecast HD, Android 14, 2026-12-30, on the TV's own network. Builds from run 52180945414, scripts of `73b20eb6`.
Two runs: the parent's build 08:56 to 09:35, the build with the change 10:27 to 11:03 (US Mountain). A made-up server, silent for 20 s on every connection.

| | Parent | With the change |
|---|---|---|
| Joined channel (HD, 4 Mbit/s), 20 s of nothing, 3 openings: connections | 3, 3, 3 | 1, 1, 1 |
| the same: picture after | 71.8, 70.4, 74.6 s | 22.8, 22.9, 22.9 s |
| Simple channel, 20 s of nothing, 5 openings: connection dropped as the video came | 3 of 5 | 0 of 5 |
| the same: picture after | 23.1, 44.1, 44.8, 44.6, 25.6 s | 21.2, 21.4, 21.3, 21.1, 21.3 s |
| No wait, simple, 3 openings: picture after | 1.4, 3.8, 1.8 s | 2.7, 1.5, 1.9 s |
| No wait, joined, 2 openings: picture after | 2.9, 2.8 s | 3.0, 2.8 s |
| Cannot be decoded, 2 openings: first new player after | 15.4, 16.2 s | 17.0, 15.9 s |
| 20 s of nothing and cannot be decoded, 1 opening: first new player after | 21.9 s | 36.3 s |

- **The fault of issue 272 happens on a real TV, and is gone with the change**, 6 of 8 openings and 0 of 8. As on the emulator, the joined channel shows it every time.
- A feed that cannot be decoded still gets its new player. After a silent start that comes about 15 s later: the known price of the change.
- The two builds ran 90 minutes apart. The parent's run had two short gaps in the data (2 to 3 s): one while playing, one
  just before the 25.6 s picture, which may be why that one is later. The other run had none.
- **Two runs because of the test script**: a channel tested with the 20 s of silence broke the made-up playlist for the next build. Corrected in
  `../script-change-2026-12-30.patch`. The parent's half ran before that could matter.
- The black area in the pictures is there on this network too, on both builds. **The owner looked at the TV on 2026-12-30: the test video looks normal there, so the black area is only in the screenshots.**
- `first-try-2026-12-27` is the stopped first try over a slow link. It did not show the fault; do not count it.
- No crash while starting. The owner's app was the same before and after each run, and the test app was removed.
