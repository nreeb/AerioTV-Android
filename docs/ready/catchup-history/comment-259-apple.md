I built and tried this for the Apple TV app as well.

Apple TV 4K simulator, tvOS 26.5, Xcode 26.6, on top of `main` of the Apple app at 0b82d855. A made-up Dispatcharr server: 100 channels, 14 days of guide back and ahead, catch-up on half of the channels. I chose the settings with the remote and counted the programs in the app's stored guide after the next start.

| | Past programs | Programs to come |
|---|---|---|
| All, as now | 18,000 (14 days) | 31,700 (13 days) |
| Catch-up History at 3 Days | 4,800 (3 days) | 31,700 (13 days) |
| Guide Days at 3 Days as well | 4,800 (3 days) | 7,700 (3 days) |

So the past can get shorter without a shorter guide ahead, as on Android. With 3 Days already chosen, a new install does not download the older days at all.

The file on the device did not get smaller in this test: 11.6 MB with everything, 12.8 MB with Catch-up History at 3 Days, 10.9 MB with Guide Days at 3 Days as well. The programs are gone, but I have not seen the space given back.

I put the older past days into the stored guide myself for this test. The Apple app does not keep them by itself now, which is a separate bug.

![Catch-up History on Apple TV](https://raw.githubusercontent.com/nreeb/AerioTV/94b4aec72f297d2908e05eab99631a68a737b2fe/evidence-guide_history/52570077912/tvOS-fix1-3-history-3-2-list.png)

![Guide Days with sizes](https://raw.githubusercontent.com/nreeb/AerioTV/94b4aec72f297d2908e05eab99631a68a737b2fe/evidence-guide_history/52570077912/tvOS-fix1-5-guide-days-3-2-list.png)

One run. Not tried: an iPhone, a real Apple TV or a real server.

I have the Apple change ready with tests if you want it.
