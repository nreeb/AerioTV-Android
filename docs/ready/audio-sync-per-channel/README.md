# Audio Sync for each channel (issue 258)

Branch `ready/audio-sync-per-channel`, cut from parent main 75b8ca52; `fix.patch` is its diff.
Tried by hand on a TV emulator before (`ledger-evidence`, `pr-218`).
Check: `sync` in `.github/ledger/drive.py`, on the TV emulator first and then on a Chromecast.

**The remote cannot leave the slider, found 2026-12-27** (TV emulator, parent main, runs 52156026920 and 52175879201): with a channel that reports no audio
tracks the slider has the focus, and Down, Up and Right never got to the 100 ms buttons under it. Material's slider takes Up and Down as a change of its value.
So on the parent a remote cannot change Audio Sync there at all: its own step of 20 ms is rounded away. **Issue 258 says that the buttons work, which is
not right in that case.** This branch had the same trap, and with its wider range Down also moved the sound by 50 ms. Fixed 2026-12-27 in the branch and
in EnhancedMain (PR 139) with `dpadFocusEscape`, the parent's own helper for its Settings sliders. Before and after come here.
