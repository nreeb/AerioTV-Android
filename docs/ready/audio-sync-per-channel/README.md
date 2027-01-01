# Audio Sync for each channel (issue 258)

Branch `ready/audio-sync-per-channel`, cut from parent main 75b8ca52; `fix.patch` is its diff.
Tried by hand on a TV emulator before (`ledger-evidence`, `pr-218`).
Check: `sync` in `.github/ledger/drive.py`, on the TV emulator first and then on a Chromecast.

**The remote cannot leave the slider, found 2026-12-27** (TV emulator, parent main, runs 52156026920 and 52175879201): with a channel that reports no audio
tracks the slider has the focus, and Down, Up and Right never got to the 100 ms buttons under it. Material's slider takes Up and Down as a change of its value.
So on the parent a remote cannot change Audio Sync there at all: its own step of 20 ms is rounded away. **Issue 258 says that the buttons work, which is
not right in that case.** This branch had the same trap, and with its wider range Down also moved the sound by 50 ms. Fixed 2026-12-27 in the branch and
in EnhancedMain (PR 139) with `dpadFocusEscape`, the parent's own helper for its Settings sliders. 

**TV emulator, Android 14, 2026-12-27** (run 52180747568, once on each build; `before.txt`, `after.txt`; text to post: `comment-258.md`):

| With the remote | Parent main | With the change |
|---|---|---|
| Down from the slider | stays on the slider | reaches +100 ms |
| Right four times on the slider | 0 ms | +200 ms |
| +100 ms thirteen times | cannot be reached; +100 ms set by touch | +1500 ms |
| After a restart: channel 1 / channel 2 | 0 / 0 ms | +1500 / 0 ms |

The parent's full tests pass on the branch in both flavors (run 52180747581). On the parent only the first of the 13 touches counted, because the check then
found the value's own text "+100 ms"; that says nothing about the app. Not tried: several audio tracks, this version on a real TV.
**Noticed, by reading, not part of this:** the brightness slider of the custom color in Appearance has no `dpadFocusEscape` either.

**Apple TV, 2027-01-01: built for the normal player, and it works on the simulator.** `ready/audio-sync-per-channel` on the Apple fork (`9555f75f`, cut from the
Apple parent's main `0b82d855`). A channel with a flash and a beep every 10 seconds, the distance measured from a recording:
[run 53037403265](https://github.com/nreeb/AerioTV/actions/runs/53037403265) (everything, twice) and [run 53055030507](https://github.com/nreeb/AerioTV/actions/runs/53055030507) (0, -200, -3000 and rewound, four times, after the fix below).
Both runs are red on GitHub; what they marked:
- Real, fixed: a change while rewound jumped to live, 1 of 2. Now 4 of 4 at the same place.
- Not this change: the picture stands still for 2 to 3 s soon after opening, 3 of 12 plays with the sound earlier and 3 of 16 at 0.
- One beep of 15 at -3000 ms was 0.7 s off, right after such a stop. The next ones were right.
- In the first run the recording had clicks of 0 to 60 ms, at 0 and on the parent's code too, and the script took four of them for beeps.
Text for the issue: `comment-258-apple-built.md`. Not tried: a real Apple TV, an iPhone, a real channel.
