# Play from Beginning for a catch-up program watched in part

Feature 10. Branch `ready/catchup-start-over` on the fork, cut from parent main 75b8ca52, one commit with a test. The fork owner asked for it on
2026-12-26. Not logged.

**Today, by reading the parent's code:** Watch on a program that is over plays it from the start the first time. Once it was watched for more than a
minute, Watch goes to the saved position without asking (GH #116, on purpose, as on Apple). The only way back to the start is to rewind.

**The change:** when there is a saved position, the menus in the guide and in the list have "Play from Beginning" after Watch. The words are the ones
movies and recordings already use. The saved position is skipped once, not deleted at the press: a mini player still showing the program would save its own
again as it closes (`CatchupStartOver`).
Played from the beginning for less than a minute and closed, the old position is gone, as after rewinding today.

**Checks:** the parent's full unit tests and the TV emulator, queued 2026-12-26 (item `startover`).

**Apple:** by reading, the same: it resumes, and has no such button for catch-up. Not built. **Roku:** not checked.
