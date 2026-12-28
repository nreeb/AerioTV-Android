# Search Settings (feature request)

Logged: [issue 260](https://github.com/jonzey231/AerioTV-Android/issues/260). Branch `ready/settings-search`, on the fork, cut from the parent's main at 75b8ca52; the change is `change.patch`.

**What it does.** A search row at the top of the phone's Settings page, and the first entry in the tablet's and TV's
list. It finds pages and settings by name and by common words for them ("dolby" finds Surround Sound Passthrough). A
result opens the page the setting is on. A Child profile finds only the pages it can open.

**What it does not do.** It opens the page but does not scroll to the setting. The list is kept by hand, so a new
setting needs a line in it.

**Checked against the parent's own pages, 2026-12-25.** By script, reading its code: every setting in the list exists
there under the heading the list gives. Our first version, on EnhancedMain, had wrong headings (Default Live TV
View, Sync Now, the logo settings) and lacked settings such as Guide Days, Logo Size, Tile Corners and Skip Back.
Both are corrected here and still have to be carried back to EnhancedMain.

**Tests.** 9 unit tests. The parent's full set with this change: 1451 tests (Github) and 1448 (Play), 0 failed, 20 skipped (run 51751840301).

**Phone emulator** (Android 14, 2026-12-25, run 51723985478, once): five searches, all as expected. "buffer" found Buffer
Size, "dolby" found Surround Sound Passthrough and "dark mode" found Mode; each result opened its page. "frame" and "zzz"
said that nothing matches, and on a phone there is no frame rate setting. Pictures: `phone-settings.png`,
`phone-search.png`; all words: `phone.txt`. The page opens at its top, so Buffer Size is still a scroll away.

**TV emulator** (same run, once): all five searches as expected, "frame" with Match Frame Rate among them. It also showed
a fault in our change: when a result was on the Player page (3 of 3), the remote's focus fell to the Settings tab instead of
going into the page. The page being left was still fading out. Corrected 2026-12-25 and run again (51764270088, once): the
remote was on the page's first setting for all 5 results, 4 of them on the Player page (`tv-opened.png`). EnhancedMain
opens results the same way and needs the same correction. No real device tried.

**Other apps.** Apple has the same on its EnhancedMain (9654726), with the field on the page itself and results in
place; a Child profile has no search there. It shows the page name only, so it has no wrong headings
(read, 2026-12-25); settings on a playlist's own page, such as Guide Days, are missing from it. Roku has it in `source/SettingsSearch.brs`. Each needs its own request.
