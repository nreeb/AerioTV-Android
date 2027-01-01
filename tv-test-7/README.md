# TV test 7: results as they come in

Real Chromecast HD, Android 14, from 2026-12-31, on the TV's own network. Plan: `docs/ready/tv-test-7.md` on EnhancedMain. Builds from run 52963617431: the
parent's main at da8ce45f, which differs from the 75b8ca52 of TV test 6 only in its README, and the same with one change.
Separate test app; the owner's own app is not touched and is compared before and after. Made-up servers. Each finished item has its own folder.
Pictures of this TV do not show its video, see `../tv-test-6/README.md`.

| Item | Issue | Status | Result |
|---|---|---|---|
| color | 278 | done 2026-12-31 | the remote cannot leave the brightness slider 3 of 3 times on the parent, only Back gets out; with the fix it leaves on the first press, 3 of 3; see `color/README.md` |
| gone | 280 | done 2026-12-31 | a group without channels for a while comes back at the bottom 3 of 3 times on the parent, at its own place 3 of 3 with the fix; see `gone/README.md` |
| similar | 281 | done 2026-12-31 | changed build only: a new Hockey group goes behind the last Hockey group with the option on, 2 of 2, and to the bottom with it off, 2 of 2; see `similar/README.md` |
| back | 282 | done 2026-12-31 | Back until the guide takes the buttons, with the other tabs opened: 602 ms on the parent, 432 ms with the fix; without them 439 ms on both; see `back/README.md` |
| logos | 284 | done 2026-12-31 | logos stay blank after their server was down 3 of 3 times on the parent, back by themselves 3 of 3 with the fix; see `logos/README.md` |
| save | 283 | done 2026-12-31 | the parent writes all 7,800 stored channels again at 4 of 4 refreshes, the fix none, or only the one that was added; see `save/README.md` |
| watchnext | 182 | done 2026-12-31 | a finished episode takes the show out of Continue Watching 2 of 2 times on the parent; with the fix it stays and offers the next one, 2 of 2. Home screen row not checked; see `watchnext/README.md` |
| history | 259 | done 2026-12-31 | changed build only: Catch-up History at 3 Days took the past programs from 67,600 to 14,800 and the database from 58 to 34 MB, the days ahead untouched; Guide Days at 3 Days as well, 15 MB; see `history/README.md` |
| backsearch | 244 | done 2026-12-31 | Back from a movie closes the search 3 of 3 times on the parent, 0 of 3 with the fix; see `backsearch/README.md` |
| moved | 237 | done 2026-12-31 | reminders follow a show moved by 30 minutes, later or earlier, with the change, and are lost on the parent; a move of 2 hours is left alone; see `moved/README.md` |
| guidesave | 241 | done 2027-01-01 | a guide of 7,894 channels takes about 9 minutes to save at every refresh on the parent (511 to 534 s), about 30 seconds with the fix (29 to 32 s); see `guidesave/README.md` |
| relearn | 279 | done 2027-01-01 | 40 minutes after a long stall, a short one brings the old 6.4 s start wait back on the parent, and sets 3.5 s with the fix; the next start is ready after 4.6 s against 1.8 s, one round each; see `relearn/README.md` |
| unchanged | 242 | done 2027-01-01 | the same playlist is downloaded again at 4 of 4 background refreshes on the parent, 0 of 4 with the fix; a changed one is downloaded on both; see `unchanged/README.md` |
