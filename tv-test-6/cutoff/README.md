# cutoff (issue 277): a channel is cut off, and its next connection sends nothing

Real Chromecast HD, Android 14, 2026-12-30, 15:51 to 17:25 US Mountain, on the TV's own network. Builds from run 52180945414, scripts of `73b20eb6`
with `../script-change-2026-12-30.patch`. A made-up channel plays and is cut off; the connection after the next one has video at once.

| Seconds from the cut to the picture | Parent | With the fix |
|---|---|---|
| Server hangs up, next connection silent, 3 times | 59.8, 60.2, 60.6 | 32.9, 33.1, 33.1 |
| Server goes quiet, next connection silent, 3 times | 81.6, 82.2, 81.0 | 54.1, 53.9, 54.3 |
| A Dispatcharr address, next connection silent, 2 times | 61.0, 60.1 | 47.2, 46.7 |
| Next connection good, hung up / quiet, once each | 4.3 / 25.7 | 4.3 / 25.5 |
| Server needs 20 s after the cut, once | 24.1 | 24.9 |
| **Server needs 40 s after the cut, once** | **44.2** | **73.4** |
| The same with a Dispatcharr address, once | 44.5 | 45.1 |

- **The fault of issue 277 happens on a real TV, and the fix shortens it.** The app waits on the silent connection 50 to 51 s on the parent,
  28 to 29 s with the fix, and 42 to 43 s on a Dispatcharr address.
- **The price, known before:** a server that needs 40 s is asked to start over once, so its picture comes 29 s later than on the parent. Not on a Dispatcharr address.
- One of the parent's rounds showed "Channel Unavailable" with Retry meanwhile.
- The log files here hold only the test app's own playback lines. The script had saved the TV's whole log for this item, other apps included; that was
  not pushed, and the script no longer does it.
- No crash while starting. The owner's app was the same before and after, and the test app was removed.
