# Playlist failures say what happened in plain words

Bug 21. Branch `ready/plain-error-text` on the fork, cut from parent main 75b8ca52. Taken out of A235 (closed), without its changes to log lines.

**What the parent does** (read): a failed load, refresh, connection test or playlist switch shows the thrown error's own message. Credentials are
taken out first, but the server's name, the path and the technical text stay.

**Is it a bug?** Partly a choice: a comment beside `LogSanitizer.redactUrl` says the server's name is left in on purpose for messages. So the case to
make is that the line does not tell a person what to do, with the server's name in a screenshot as the second reason. Do not call it a leak of
credentials: it is not.

**The change.** One sentence for each kind of failure, with the error number where there is one. The app's own sentences, such as a rejected key or
a rate limit, stay. The full text stays in the log. No server or setting is touched.

**Emulator, phone, Android 14, 2026-12-25, run 51839615511, each once on each build.** The parent's build shows "Unable to resolve host ...", "HTTP 503
Service Unavailable from <address>" on Test Connection, and the same after "Refresh failed:". The branch shows a plain sentence in all three, without
the server. The exact words are in `issue-draft.md`, which is ready. The check itself missed the first line on the parent's build ("no line about
it"); the picture `before-no-server.png` shows it. Not tried there: a real server.

**TV emulator, Android 14, 2026-12-27** (run 52131684128, each once on each build; `before-tv.txt`, `after-tv.txt`, `*-tv-*.png`): the same words as on the
phone in all three. The check missed the first line on the parent's build again; `before-tv-1-no-such-server.png` shows it. It waits longer now.

**Earlier:** one failed connection test on a TV emulator with the whole of A235 (`pr-235/after-error.png` on `ledger-evidence`), fix only.

**Other apps.** Apple has the same fault by reading ("Can't reach tv.example.org:9191. Is your server running?"), and the same sentences inside P170
(`983882db`), which is in the Apple EnhancedMain. Its own branch since 2026-12-28: `ready/plain-error-text` on the Apple fork, cut from Apple main
0b82d855, with logic tests. Roku: not checked.

**Apple TV simulator, 2026-12-28, run 52389803407**, 7 kinds of failure, 2 rounds on each build. Parent main names the server for 3 kinds (6 of 14 lines):
no such server, server switched off, no answer in time. The branch names it 0 of 14 times and has its own sentence for 6 kinds. For a server that is
switched off it said only "Something went wrong. Try again in a moment.", 2 of 2: the app's own HTTP client answers there, and its errors had no sentence.
A second commit (f5e781e0)
adds them. **Its check passed, 2026-12-29, run 52429858887** (`apple-tv.txt`): the server is named 6 of 14 times on parent main and 0 of 14 with the fix, and a
server that is switched off reads "AerioTV can't reach your server right now. Check that the server is online." Posted on issue 267, 2026-12-29: `comment-267-apple.md`. It says
openly that some of the parent's lines tell more than ours. The same commit is in Apple fork PR 63 for EnhancedMain.
