<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/253 -->
I tested this on a real TV as well: a Chromecast HD with Android 14, on `main` at 75b8ca52, with the same made-up library of 133,200 movies.

| Time until Group 03 shows | `main` | With the fix |
|---|---|---|
| Picked by itself | 3.0 s | 3.1 s |
| Picked one second after All | **14.4 s** | **2.4 s** |

Middle of 5 tries each, with both builds freshly opened. The fault is worse on the TV than on the emulator, where it took 6.2 s.

While it waits, Group 03 is marked but the movies of the group before are still on screen:

![Group 03 is marked, the movies are from Group 05](https://raw.githubusercontent.com/nreeb/AerioTV-Android/ledger-evidence/tv-test-3/parent-waiting.png)

Not tried: TV Shows, changing the sort, or a real server.
