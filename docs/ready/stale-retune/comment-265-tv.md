I have now tried this on a real TV. It has the same fault there, and the fix works.

Chromecast HD, Android 14, `main` at 75b8ca52 and the same with only this change, a made-up server on the same network. The server puts the channel off for 45 s. I press Back during the countdown and hold Right to close the small player. Three times each:

| | `main` | With my fix |
|---|---|---|
| Closed channel was asked for again when the wait was over | 3 of 3 | 0 of 3 |
| Its stream was still open about 50 s later, with only the guide on screen | 3 of 3 | 0 of 3 |

Not tried: a real server, or picking another channel during the countdown. The made-up channel has no sound, so I don't know whether a real one would be heard.
