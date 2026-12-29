<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/242 -->
The Apple TV app does the same, when you come back to it after its refresh interval has passed.

Apple TV 4K simulator, tvOS 26.5, Xcode 26.6, `main` of the Apple app at 0b82d855. A made-up playlist of 5,000 channels (0.8 MB) on a local server that sends an ETag. I left the app with the Home button and came back, with Background Refresh set to 1 minute. Two rounds on each version:

| | `main` | With my change |
|---|---|---|
| Playlist had not changed: downloaded again | **6 of 6 returns** | 0 of 6 |
| Sent for those six returns | 11.0 MB | 0, the server says "not modified" |
| Playlist had changed: new list on screen | 2 of 2 | 2 of 2 |

On `main` it even downloads the same list two or three times at each return, because the refresh of an old guide loads the channels as well.

As on Android, this only helps plain M3U links whose server sends an ETag or Last-Modified header. A refresh by hand and a new start still download in full.

With my change, after the list changed on the server:

![the new name of channel 1 is there](https://raw.githubusercontent.com/nreeb/AerioTV/a9f0013375560b86a9e1a8cc99acaa41a8682d13/evidence-m3u_resume/52408615590/tvOS-fix-round1-end.png)

Not tried: a real provider, a real Apple TV, an iPhone.

I have the Apple change ready with tests if you want it.
