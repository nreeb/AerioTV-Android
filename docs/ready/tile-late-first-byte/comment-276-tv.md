I have now tried this on a real TV. It has the same fault there, and the fix works.

Chromecast HD, Android 14, `main` at 75b8ca52 and the same with only this change, a made-up server on the same network. Two tiles in Multiview, and a server that sends nothing for a while on every connection:

| | `main` | With my fix |
|---|---|---|
| 20 s of silence, 3 runs: "Playback Problem" | **6 of 6 tiles**, after 33 s | 0 of 6 |
| Connections for each tile | 2 | 1 |
| First picture | 37.6 to 37.9 s | 21.5 to 21.8 s, for 5 of 6 tiles |
| 35 s of silence, 1 run | no picture in 110 s, 14 connections | 36.6 and 36.7 s, one connection each |
| No silence, 2 runs | 2.0 s | 1.8 to 2.0 s |
| Server never sends anything, 1 run: "Playback Problem" | after 33 s | after 52 s |

For the sixth tile with the fix, the log has no line for a first picture. It had one connection, no error and data until the end, so I don't know whether it showed one.

Screenshots of this TV don't show its video, so these numbers come from the app's log and the test server.

Not tried: a phone, or a real server.
