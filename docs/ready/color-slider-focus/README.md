# A TV remote cannot leave the color picker's brightness slider (bug 26)

Logged 2026-12-28: [issue 278](https://github.com/jonzey231/AerioTV-Android/issues/278). Branch `ready/color-slider-focus`, cut from parent main 75b8ca52, one line. Check: `color` in
`.github/ledger/drive.py`, TV emulator, remote keys only.

**Found 2026-12-27 by reading**, after Audio Sync (issue 258) had the same fault: Material's slider takes Up and Down as a change of its value.

**Before and after, 2026-12-28** (run 52289524167, Android 14, 3 rounds on each build; `before.txt`, `after.txt`):

| | Parent main | With the fix |
|---|---|---|
| Up from the slider | still on it after 5 presses, 3 of 3 | in the grid after 1, 3 of 3 |
| Down from the slider | still on it after 5 presses, 3 of 3 | in the hex field after 1, 3 of 3 |
| Done | 0 of 3 | 3 of 3, after Back closed the keyboard that the hex field opens |

An earlier run (52282558406) says that the fixed build does not reach Done. That was the check: its keys went to the keyboard.

- No unit test: the fault is in how Compose hands out the keys, and the project has no Compose UI tests. The emulator check stands in for it.
- **Not part of the fix:** Down from the grid takes the color out before it lets go (16 presses from the first color), so the slider and Done are only
  reached with a gray. With the fix one can go up again and add color, then leave with Back, which keeps it. Moving on without losing the color would be a
  change of design.
- Apple TV: not needed, read. Neither SwiftUI's Slider nor its ColorPicker exists on tvOS. Roku: not checked. Phones and tablets use another sheet.
- **Chromecast HD, 2026-12-31:** the same result, 3 rounds on each build (https://github.com/nreeb/AerioTV-Android/tree/ledger-evidence/tv-test-7/color).
- Not tried: the Accent Color window, which is the same code.
