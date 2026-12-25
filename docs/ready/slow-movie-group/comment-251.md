<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/251 -->
I tested this on a real TV as well: a Chromecast HD with Android 14, `main` at 75b8ca52 against a build with the fix, made-up test servers.

| | `main` | With the fix |
|---|---|---|
| First movies shown | **391 s** | 143 s |
| First load over | about 410 s | 161 s |
| Next launch | movies at 6 s, but the refresh **ran 369 s** more | movies at 5 s, no movie refresh |

2 of 12 movie groups never answer. The first two times count from Test Connection and include about 20 s of set-up questions.

The build with the fix also has my fixes for the other bugs I reported on 25 December.

One run per build. Not tried: a real server.
