I have now tried this on a real TV. It has the same fault there, and the fix works.

Chromecast HD, Android 14, `main` at 75b8ca52 and the same with only this change, a made-up server on the same network. The playlist has changed channel names and takes 60 s to arrive. I open channel 3, change to channel 2, and wait for the list. Three times each:

| | `main` | With my fix |
|---|---|---|
| When the list arrives | goes back to channel 3 by itself, **3 of 3**, 0.3 to 0.4 s later | stays on channel 2, 3 of 3 |

Screenshots of this TV don't show its video, so these numbers come from the app's log and the test server.

Not tried: a real server.
