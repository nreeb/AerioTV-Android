# Play from Beginning for a catch-up program watched in part

Feature 10. Branch `ready/catchup-start-over` on the fork, cut from parent main 75b8ca52, one commit with a test. The fork owner asked for it on
2026-12-26. Logged: [issue 274](https://github.com/jonzey231/AerioTV-Android/issues/274).

**Today, by reading the parent's code:** Watch on a program that is over plays it from the start the first time. Once it was watched for more than a
minute, Watch goes to the saved position without asking (GH #116, on purpose, as on Apple). The only way back to the start is to rewind.

**The change:** when there is a saved position, the menus in the guide and in the list have "Play from Beginning" after Watch. The words are the ones
movies and recordings already use. The saved position is skipped once, not deleted at the press: a mini player still showing the program would save its own
again as it closes (`CatchupStartOver`).
Played from the beginning for less than a minute and closed, the old position is gone, as after rewinding today.

**Checks:** the parent's full unit tests pass, both flavors (run 52012625644). TV emulator, Android 14, made-up Dispatcharr, 2026-12-27 (run 52029396530,
item `startover`; `before.txt`, `after.txt`). A program that is over was watched for 100 s and closed, then its menu opened:

| | Parent main | With the change |
|---|---|---|
| Menu before it was ever watched | Watch | Watch |
| Menu afterwards | Watch | Watch, Play from Beginning |
| Watch goes to | 118 s (once) | 111 s (once) |
| Play from Beginning goes to | not there | 0 s (once) |

One round each. The repeats did not run: each play from the beginning was closed after 25 s, which drops the saved position (above). Not tried: a phone,
the list's menu, a real server. The build with the change crashed twice while starting, the parent's known crash (issue 245).

**Apple:** by reading, the same: it resumes, and has no such button for catch-up. `ready/catchup-start-over` on the Apple fork (2026-12-29) adds it with the same words.
Apple TV 4K simulator, tvOS 26.5, 2026-12-30 ([run 52631737713](https://github.com/nreeb/AerioTV/actions/runs/52631737713)), one round: on the parent's code the menu has Watch only, which went to 188 s; with the
change it has Play from Beginning, which went to 0 s (also in run 52586447331). Numbers: `../catchup-watch-from-start/apple-tv.txt`. Text to post:
`comment-274-apple.md`. Not tried: an iPhone, a real Apple TV, Watch with the change. **Roku:** not checked.
