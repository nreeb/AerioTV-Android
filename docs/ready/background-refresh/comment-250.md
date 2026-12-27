<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/250 -->
The result from a real TV: the same fault shows on a Chromecast HD (Android 14), and the refresh runs with the fix.

A made-up playlist with 40 channels, and the refresh interval set to 1 hour. I opened the app, played nothing, pressed Home and watched for about 77 minutes, once for each version.

| | `main` | With my fixes |
|---|---|---|
| When the refresh was due | put off, 2 of 2 times | ran, 1 of 1 |
| Playlist downloads after leaving the app | **0** | 1 |

`main`:

```
07:28 PlaylistRefreshWorker: Playback active; deferring background refresh -> RETRY
07:32 PlaylistRefreshWorker: Playback active; deferring background refresh -> RETRY
```

With the fixes, in the same process that had been opened and left:

```
10:18 PlaylistRefreshWorker: Background refresh OK: 40 channels -> SUCCESS
```

**What this does not show:** Android holds the refresh back while the TV is in deep sleep, with or without the fix. With the fix it was due at 09:53 and ran at 10:18, when the TV was woken with the app still closed. On `main` the two tries came just after the TV went to sleep, and Android held back the third. I did not test a whole night.

The fixed version had my other fixes in it too. The emulator test above had this fix alone.
