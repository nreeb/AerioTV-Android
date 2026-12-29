<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/237 -->
I built and tried this for the Apple app as well.

Apple TV 4K simulator, tvOS 26.5, Xcode 26.6, `main` of the Apple app at 0b82d855. A made-up M3U playlist with a guide. I set a reminder on four programs, closed the app, changed the guide on the server, opened the app and refreshed. Three rounds on each version. Does the reminder have the program's new time after the refresh?

| Program in the new guide | `main` | With my change |
|---|---|---|
| 30 minutes later | **0 of 3**, stays at the old time | 3 of 3 |
| 30 minutes earlier | **0 of 3**, stays at the old time | 3 of 3 |
| 2 hours later | left alone, 3 of 3 | left alone, 3 of 3 |
| Not moved | right, 3 of 3 | right, 3 of 3 |

More than an hour away is left alone on purpose, as on Android: it could be another showing. The reminder moves when the guide is refreshed, so until then the old time shows in both.

After the refresh, on `main`. "Match" on channels 1 and 2 moved and lost its bell:

![main: no bell on channels 1 and 2](https://raw.githubusercontent.com/nreeb/AerioTV/12dae88410dd4ce11f2ea881b40a62441f7c27e7/evidence-moved_reminder/52445734954/tvOS-parent-round1-3-refreshed.png)

With my change the bell is at the new time. Channel 3 moved 2 hours, so its reminder stays where it was:

![my change: the bell moved with the program on channels 1 and 2](https://raw.githubusercontent.com/nreeb/AerioTV/12dae88410dd4ce11f2ea881b40a62441f7c27e7/evidence-moved_reminder/52445734954/tvOS-fix-round1-3-refreshed.png)

Not tried: a notification arriving on an iPhone or iPad, a real Apple TV, a real provider, Dispatcharr or Xtream Codes.

I have the Apple change ready with tests if you want it.
