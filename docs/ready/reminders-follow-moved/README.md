# Reminders follow a program that moved (issue 237)

Android: see the row in `docs/upstream-ledger.md`. This folder holds the Apple half.

**Android, Chromecast HD, Android 14, 2026-12-31** (TV test 7, `moved`): works as asked for in the issue, for later, earlier, too far and not moved.
Evidence: https://github.com/nreeb/AerioTV-Android/tree/ledger-evidence/tv-test-7/moved. Text to post: `comment-237-tv.md`.

Apple branch `ready/reminders-follow-moved` (`5428676e`), one commit with its logic test, cut from the parent's main 0b82d855.

**Checked on the Apple TV simulator, 2026-12-29 (UTC), run 52445734954**, 3 rounds on each version (`apple-tv.txt`). After a refresh the reminder was
at the new time 0 of 3 on the parent and 3 of 3 with the change, for a program 30 minutes later and for one 30 minutes earlier. One moved by 2 hours
and one not moved were left alone, 3 of 3 on both.

The reminders were set with the app's own call, not with the remote. In 4 of the 6 pictures taken right after that (1 on the parent, 3 with the change)
the bells are not drawn yet, though the reminders were there; all bells show after the app is opened again. The change does not touch that drawing.

**Not tried:** a notification on an iPhone or iPad, a real Apple TV, a real provider, Dispatcharr, Xtream Codes.

Posted on issue 237, 2026-12-29: `comment-237-apple.md`. EnhancedMain of the Apple fork has the same change (its PR 47).
