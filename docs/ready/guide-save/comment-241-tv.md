I have now measured this on a real TV. It is much worse there than on my PC, and the fix works.

Chromecast HD, Android 14, `main` at da8ce45f and the same with only this fix, with a test M3U playlist and guide of the size above (7,894 channels, 63,152 programs). Times from the app's own `[EPG] cache save` log line:

| Saving the guide | `main` | With my fix |
|---|---|---|
| First time | 300 s | 31 s |
| Refresh 1 | 534 s | 30 s |
| Refresh 2 | 522 s | 32 s |
| Refresh 3 | 514 s | 29 s |
| Refresh 4 | 511 s | 30 s |

So every refresh takes about 9 minutes to save on `main`, and about 30 seconds with the fix. The same number of programs is saved.

Not tried: a real server's guide.
