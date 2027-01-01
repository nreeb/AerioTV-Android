I have now tried this on a real TV. It has the same fault there, and the fix works.

Chromecast HD, Android 14, `main` at da8ce45f and the same with only this change, with a test M3U playlist. Three rounds on each, each with another group:

| Group that was away | `main` | With my fix |
|---|---|---|
| Hockey, AHL | Came back at the bottom | Behind News, as before |
| News | Came back at the bottom | Behind Films, as before |
| Hockey, NHL | Came back at the bottom | At the top, as before |

`main`, Hockey, AHL is back:

![main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/c629515fa00bb24c5ac63568e68c0a2a7fbfe554/tv-test-7/gone/before-gone-1-2-back.png)

With my fix:

![with my fix](https://raw.githubusercontent.com/nreeb/AerioTV-Android/c629515fa00bb24c5ac63568e68c0a2a7fbfe554/tv-test-7/gone/after-gone-1-2-back.png)

Here too a moved group was sometimes switched off as I put it down, which is issue 270 and not part of this fix. I switched it on again each time.
