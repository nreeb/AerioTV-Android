# TV test 5: two features on a real TV, 2026-12-25

Chromecast HD, Android 14, screen at 1080p. Separate test app `com.aeriotv.android.ledger`, made-up server. Before: the parent's
main at 75b8ca52. After: the same with `docs/ready/show-page-focus/change.patch` and `docs/ready/recommended-settings/change.patch`
(run https://github.com/nreeb/AerioTV-Android/actions/runs/51808662063).

## TV show page: where the remote lands (feature 8)

Episode 6 of season 1 marked as watched, so episode 7 is next. Three rounds from each of three buttons. `show-page.txt`.

| | Parent main | With the feature |
|---|---|---|
| Down reached episode 7 | 0 of 9 | 9 of 9 |
| Up came back to Play | 6 of 9 | 9 of 9 |
| Episode 3 left unfinished: Down reached it | not run | 3 of 3 |

The same as on the emulator. "Not run": my script stopped at the Continue Watching banner on that build.

Up from the cast needs real TMDB data. Tried in the fork owner's own app (a fork build from 2026-12-22 that has the feature, remote
keys only): it went back to the episode that was left 4 of 4 times (episodes 1, 4, 6 and 9). No pictures, it is a private library.
The parent's build was not tried for this.

## Recommended Settings (feature 1)

`recommended.txt`. The TV offers 23.98, 24, 29.97, 30, 59.94 and 60 Hz at 1080p and has 1.4 GB of memory.

- As installed: one suggestion, Surround Sound Passthrough on, because the output reports surround and 8 channels. Whether a receiver
  or soundbar is really there was not checked. The code expects TV speakers to report 2 channels.
- With Match Frame Rate Off, Startup Refresh Rate 50 Hz and Buffer Size Extra Large: all three were suggested, with the right reasons
  (`rec-again-1.png`). Apply changed those three and left the unticked one alone, checked on the Player page.

**Two faults found, in the fork's own feature:**

1. The page keeps its first result. After the three settings were changed it still showed only the old suggestion (`rec-four-1.png`)
   until Check Again, though it says "Checks run when you open this page". By reading: the check runs once when the view model is made.
2. A suggestion the user unticked is ticked again after Apply, and the focus is then on "Apply 1 Change" (`rec-applied.png`), so a second
   OK turns on what was just declined.

EnhancedMain has the same code for both. One run each.
