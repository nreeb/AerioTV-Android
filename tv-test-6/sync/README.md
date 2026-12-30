# sync (issue 258): Audio Sync for each channel, with a remote

Real Chromecast HD, Android 14, 2026-12-30, 14:27 to 15:01 US Mountain, on the TV's own network. Builds from run 52180945414, scripts of `73b20eb6`
with `../script-change-2026-12-30.patch`. A made-up channel without sound tracks, once on each build.

| With the remote | Parent | With the change |
|---|---|---|
| Down from the slider | stays on the slider | reaches +100 ms |
| Up from +100 ms | not reached | back on the slider |
| Right four times on the slider | 0 ms | +200 ms |
| +100 ms thirteen times | cannot be reached | +1500 ms |
| After a restart: channel 1 / channel 2 | 0 / 0 ms | +1500 / 0 ms |

- **On the parent a remote cannot change Audio Sync at all on this TV; with the change it can, and each channel keeps its own.** As on the emulator.
- On the parent the script then pressed +100 ms by touch, which no remote can do: +100 ms, and 0 after the restart. Only the first of the 13 touches
  counted there on the emulator too, which is the script's own doing.
- The made-up channel has no sound, so whether the sound really moves was not checked.
- No crash while starting. The owner's app was the same before and after, and the test app was removed.
