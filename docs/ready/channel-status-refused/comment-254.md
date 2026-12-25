<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/254 -->
I tested this on a real TV as well: a Chromecast HD with Android 14, `main` at 75b8ca52 against a build with the fix, made-up test servers.

| | `main` | With the fix |
|---|---|---|
| Status requests in 150 s of one channel, standard account | **13**, all refused | 3, all refused |

On `main` they went on about every 12 s for the whole 150 s. With the fix they stopped after the third, 28 s in.

The build with the fix also has my fixes for the other bugs I reported on 25 December.

One run per build. Not tried: a real server, or several channels in Multiview.
