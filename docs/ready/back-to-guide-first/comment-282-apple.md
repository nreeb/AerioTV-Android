**Apple TV: it is slower there too, but the Android fix hardly helps**

Apple TV simulator (tvOS 26.5), the current Apple code (1.8.45), a test server with 300 channels. From the Back press until the guide has the focus:

| | Middle of 32 presses |
|---|---|
| No other tab opened | 1.48 seconds |
| Movies, TV Shows and Settings opened | 2.11 seconds |

All four app starts with the tabs opened were slower than all four without.

Part of the cause is the same as on Android: Movies and Settings are built again on every Back, although nobody sees them. I tried leaving them alone until they are opened. Old and new took turns in the same app start, 48 presses each:

| | As today | Hidden tabs left alone |
|---|---|---|
| Back until the guide has the focus, middle | 2.01 seconds | 1.91 seconds |
| Time without a new frame, middle | 1.78 seconds | 1.54 seconds |

It was faster in all four starts, but only by about 0.1 seconds. That is too little to notice, so I have not made a branch for Apple. I do not know yet where the rest of the 0.6 seconds goes.

The simulator is much slower than a real Apple TV, so the times themselves say nothing about one. Not tried: a real Apple TV.
