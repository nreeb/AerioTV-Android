# Back to the guide builds every opened tab first (bug 41)

Logged 2026-12-29: https://github.com/jonzey231/AerioTV-Android/issues/282. The text was `issue-draft.md`.

Branch `ready/back-to-guide-first` on the fork, cut from parent main 75b8ca52: `KeptTabs` and its use in `MainScaffold`.
In EnhancedMain with [fork PR 155](https://github.com/nreeb/AerioTV-Android/pull/155).

**Timed on the parent's code, 2026-12-29**, TV emulator on the fork owner's computer (Android 16, 3 GB), `drive.py back`: from the Back press until
the guide has the focus, in the app's own log. 8 rounds each, 300 ms of each time is the wait for a second press:

| | Parent's code | With the fix |
|---|---|---|
| No other tab opened | 551 ms (505 to 593) | 541 ms (512 to 585) |
| Movies, TV Shows and Settings opened | 712 ms (641 to 789) | 467 ms (445 to 492) |

`before.txt` and `after.txt` are the script's own output. In both builds Movies still opens afterwards.

The parent's full unit tests pass on the branch in both flavors, with `KeptTabsTest`
([run 52449601943](https://github.com/nreeb/AerioTV-Android/actions/runs/52449601943)).

**Chromecast HD, 2026-12-31** (TV test 7, `back`; https://github.com/nreeb/AerioTV-Android/tree/ledger-evidence/tv-test-7/back), middle of 8: with the other tabs opened
602 ms on the parent and 432 ms with the fix, without them 439 ms on both.

**Not tried:** a large library on a TV. The fork owner's Sony took 1.2 to 2.0 s before the fix, and its log does not say which tabs were open.
The guide itself is still built again on every Back; this fix does not change that. **Roku:** not checked.

**Apple TV simulator, 2026-12-31**, the parent's code only ([run 52967957570](https://github.com/nreeb/AerioTV/actions/runs/52967957570)), 2 starts of 8 presses each way,
Back until the guide has the focus:

| | Middle | Fastest to slowest |
|---|---|---|
| No other tab opened | 1708 ms | 1355 to 2779 |
| Movies, TV Shows and Settings opened | 2333 ms | 1471 to 4630 |

Not settled by this run; see the next ones. The ranges overlap, and in one of the two starts the last three presses were as quick as without the tabs. Movies still said "Updating" when it was opened, so loading in the
background may be the cause. By reading, the Apple app does not build the tabs again on Back. The simulator is slow, so the times say nothing about a real Apple TV.

**Apple TV simulator, 2026-12-31, a longer run** ([run 53019440050](https://github.com/nreeb/AerioTV/actions/runs/53019440050)), 32 presses each way: 1.48 s without and 2.11 s with the tabs
opened, and all four starts with the tabs were slower than all four without. So the fault is there.

**What was tried for Apple.** In separate starts the Mac's own speed changed more than the fixes did (runs 53037593179 and 53050453125), so in
[run 53070553587](https://github.com/nreeb/AerioTV/actions/runs/53070553587), 2027-01-01, old and new took turns within the same start: 4 starts, 12 presses of each in every start, the first press left out.

| | As today | Hidden tabs not built again |
|---|---|---|
| Back until the guide has the focus, middle | 2008 ms | 1910 ms |
| The same by start | 1960, 1790, 2062, 2168 | 1925, 1542, 1868, 2104 |
| Frames missed, middle | 1784 ms | 1540 ms |
| Work of the main thread until then, middle | 1070 ms | 924 ms |
| Movies and Settings built again, per Back | 9 | 0 |

Faster in 4 of 4 starts, but by about 0.1 s of 2 s (0.02 to 0.3 by resampling the presses). Not worth a change to how the tabs are drawn, so there is no Apple branch. The rest of the
difference is not explained. The text for the issue is `comment-282-apple.md`.
