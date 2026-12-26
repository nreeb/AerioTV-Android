<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/252 -->
I tested the Apple app too. It has the same fault, and I have a fix with tests ready for it.

iPhone and Apple TV simulators, Xcode 27.3, `main` of the Apple app at 0b82d855 against the same code with the fix. The made-up server has 1,000 channels, 750 of them without a guide. I counted the programs in the app's own database.

| Made-up programs stored | `main` | Fix installed over it | Fix on a new install |
|---|---|---|---|
| iPhone, round 1 | **5,250** of 11,750 | 0 | 0 |
| iPhone, round 2 | **20,250** of 46,750 | 0 | 0 |
| Apple TV | **20,250** of 46,750 | 0 | 0 |

The rounds differ because `main` had saved a different part of the guide when I counted. The real programs were still there after the fix. A channel without a guide shows an empty row with its name:

![Apple TV with the fix](https://raw.githubusercontent.com/nreeb/AerioTV/057807d557594141f0fab2772a780e6fa39c01c5/evidence-guide_filler/51957143935/tvOS-round1-2-fix-over-it.png)

Not tried: a real iPhone or Apple TV, and a real server.
