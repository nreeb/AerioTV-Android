I have now timed this on a real TV. It has the same fault there, and the fix works.

Chromecast HD, Android 14, `main` at da8ce45f and the same with only this change, with a test server with 300 channels and 400 movies. From the Back press until the guide has the focus, taken from the app's own log, middle of 8 rounds (fastest to slowest). 300 ms of each time is the deliberate wait for a second Back press.

| | `main` | With my fix |
|---|---|---|
| No other tab opened | 439 ms (427 to 745) | 439 ms (425 to 495) |
| Movies, TV Shows and Settings opened | 602 ms (588 to 889) | 432 ms (422 to 514) |

With the fix, going back is as quick as if the other tabs had never been opened. Movies still opens normally afterwards.

Not tried: a large movie library.
