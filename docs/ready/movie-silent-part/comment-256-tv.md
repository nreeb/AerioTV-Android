I have now tried this on a real TV, with this fix alone. It has the same fault there, and the fix works.

Chromecast HD, Android 14, `main` at 75b8ca52 and the same with only this change, a made-up server on the same network. The server accepts requests for second 60 to 75 of the movie and never answers them. Three rounds of 230 s on each:

| | `main` | With my fix |
|---|---|---|
| The movie goes on past that part | 0 of 3 | 3 of 3, after 15.4 to 16.1 s |
| "Playback Problem" | 3 of 3, still trying the same spot at the end | never |

With the fix it goes on from 1:30, so 30 s of the movie are skipped although only 15 s are missing.

`main`, 170 s after the start:

![Playback Problem on main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/e2e29359dcccaeb94420357bded6833b47dc132e/tv-test-6/silentpart/before-silentpart-1-170s.png)

Not tried: a real server that does this.
