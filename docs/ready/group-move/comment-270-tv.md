I tried this on a real Chromecast HD, Android 14, with `main` at 75b8ca52 and the same with only this change. A made-up playlist with five groups, Manage Groups in Manual order, four moves on each:

| | `main` | With the change |
|---|---|---|
| The first hold of OK turned the group Off and did not pick it up | 4 of 4 | 0 of 4 |
| Group hidden after I put it down with OK | 2 of 2 | 0 of 2 |
| Group hidden after I put it down with Back | 0 of 2 | 0 of 2 |
| All Channels after the first move | at the bottom of Groups | stays on top |

`main`, after Sports was put down:

![main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/d351963eeb86823345ab58b6ca8e66c3484f96fc/tv-test-6/groups/before-groups-1-put-down.png)

With the change:

![with the change](https://raw.githubusercontent.com/nreeb/AerioTV-Android/d351963eeb86823345ab58b6ca8e66c3484f96fc/tv-test-6/groups/after-groups-1-put-down.png)

One run of each.
