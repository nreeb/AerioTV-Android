# Playlist failures say what happened in plain words

Bug 21. Branch `ready/plain-error-text` on the fork, cut from parent main 75b8ca52. Taken out of A235 (closed), without its changes to log lines.

**What the parent does** (read): a failed load, refresh, connection test or playlist switch shows the thrown error's own message. Credentials are
taken out first, but the server's name, the path and the technical text stay.

**Is it a bug?** Partly a choice: a comment beside `LogSanitizer.redactUrl` says the server's name is left in on purpose for messages. So the case to
make is that the line does not tell a person what to do, with the server's name in a screenshot as the second reason. Do not call it a leak of
credentials: it is not.

**The change.** One sentence for each kind of failure, with the error number where there is one. The app's own sentences, such as a rejected key or
a rate limit, stay. The full text stays in the log. No server or setting is touched.

**In the queue, 2026-12-25:** `errors` in `.github/ledger/drive.py`, phone emulator, parent's build and the branch: a server name that does not
exist, a server that answers 503, and a refresh that fails.

**Earlier:** one failed connection test on a TV emulator with the whole of A235 (`pr-235/after-error.png` on `ledger-evidence`), fix only.

**Other apps.** Apple has the same fault by reading ("Can't reach tv.example.org:9191. Is your server running?"), and the same sentences inside P170
(`983882d`). No branch of its own: Apple comes later, one at a time. Roku: not checked.
