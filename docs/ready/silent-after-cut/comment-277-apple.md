<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/277 -->
I checked the Apple TV app too. It does not have this fault, so nothing needs to change there.

Apple TV 4K simulator, tvOS 26.5, Xcode 26.6, `main` of the Apple app at 0b82d855. A made-up playlist and server. Two rounds, the same result in both.

| Seconds from the cut | Android `main` | Android with my fix | Apple `main` |
|---|---|---|---|
| Silent connection is dropped after | 50 | 28 | **30** |
| Picture is back: connection ended, the next one is silent | 60 to 62 | 33 to 34 | **32** |
| Picture is back: the server goes quiet, the next connection is silent | 84 to 92 | 55 to 65 | **54** |
| Next connection has video at once | not measured | not measured | 0.5 |

For Apple these are the times when the server sent video again.

So my fix brings Android close to what the Apple app does today. Both apps close the old connection before they open a new one.

Apple app, 10 seconds after the cut:

![Preparing](https://raw.githubusercontent.com/nreeb/AerioTV/e5f66b8adb5931fb464dce8aebd81a56ce47db91/evidence-cut_probe/52381084383/tvOS-round1-channel1-030s.png)

40 seconds after the cut:

![the channel plays](https://raw.githubusercontent.com/nreeb/AerioTV/e5f66b8adb5931fb464dce8aebd81a56ce47db91/evidence-cut_probe/52381084383/tvOS-round1-channel1-060s.png)

Not tried: a real Apple TV, a real server, a Dispatcharr address.
