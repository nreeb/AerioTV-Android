The Apple TV app has a smaller form of this, and I built and tried the same fix there.

Apple TV 4K simulator, tvOS 26.5, Xcode 26.6, on top of `main` of the Apple app at 0b82d855. A made-up playlist whose logo server refuses while the guide opens and then works again. I left the guide alone. Three rounds each, with the same result every time:

| | As now | With the change |
|---|---|---|
| Logos on screen 25 seconds after the server was good again | none | all |
| Logos on screen after 100 seconds | none | all |
| Logos asked for again in that time | 0 | all 6 on screen |

By reading the code, the Apple app asks again when a row leaves the screen and comes back, so there it only stays blank while the guide stands still. My test did not get as far as showing that.

With the change it asks again after 15 seconds, 1 minute, 5 minutes and 15 minutes, only while the row is on screen, the same as on Android.

As now, 100 seconds after the server was good again:

![Guide as now](https://raw.githubusercontent.com/nreeb/AerioTV/f75dbb0b7670cb5684534d21646711758973ae18/evidence-logo_retry/52617632170/tvOS-parent-round1-3-good-for-100s.png)

With the change (the test logo is a pink picture):

![Guide with the change](https://raw.githubusercontent.com/nreeb/AerioTV/f75dbb0b7670cb5684534d21646711758973ae18/evidence-logo_retry/52617632170/tvOS-fix-round1-3-good-for-100s.png)

Not tried: an iPhone, a real Apple TV, or a server that is slow and does not refuse.

I have the Apple change ready if you want it.
