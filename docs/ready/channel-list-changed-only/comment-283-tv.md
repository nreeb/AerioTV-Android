I have now tried this on a real TV. It has the same fault there, and the fix works.

Chromecast HD, Android 14, `main` at da8ce45f and the same with only this change, with a test server with 7,800 channels. I pressed Refresh Playlist four times and counted the rows of the stored channel list that were written again:

| Refresh | `main` | With my fix |
|---|---|---|
| First, nothing changed | 7,800 | 0 |
| Again, nothing changed | 7,800 | 0 |
| One channel added in the middle | 7,801 | 1 |
| That channel gone again | 7,800 | 0 |

Not measured: how much time this saves. I needed a debuggable build to read the database, and that is not a fair one to time.
