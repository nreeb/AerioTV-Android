<!-- For issue 259 on the parent. Not posted. The fork owner posts it. -->
I tried this on a phone emulator and a TV emulator, both with Android 14, and a made-up Dispatcharr server: 200 channels, 14 days of guide back and ahead, catch-up on half of the channels.

**Phone**

| | Past programs | Programs to come | Guide on the device |
|---|---|---|---|
| All, as now | 67,400 | 72,400 | 56 MB |
| Catch-up History at 3 Days | 14,600 | 72,400 | 34 MB |
| Guide Days at 3 Days as well | 14,600 | 19,600 | 14 MB |

**TV**

| | Past programs | Programs to come | Guide on the device |
|---|---|---|---|
| All, as now | 67,400 | 72,400 | 55 MB |
| Catch-up History at 3 Days | 14,600 | 72,400 | 34 MB |
| Guide Days at 3 Days as well | 14,800 | 23,400 | 16 MB |

So the past can get shorter without a shorter guide ahead. Catch-up History worked at once. Lower Guide Days gave the space back the next time the app was opened.

The settings, on the TV and on the phone:

![Catch-up History on a TV](https://raw.githubusercontent.com/nreeb/AerioTV-Android/fb0f40ce/docs/ready/catchup-history/tv-setting.png)

![Catch-up History in Settings](https://raw.githubusercontent.com/nreeb/AerioTV-Android/1c5df157/docs/ready/catchup-history/phone-setting.png)

![Guide Days with sizes](https://raw.githubusercontent.com/nreeb/AerioTV-Android/1c5df157/docs/ready/catchup-history/phone-guide-days.png)

One run on each. The older programs were not back within about 90 seconds after choosing 14 Days again; they come with a later guide refresh, which I have not timed. Not tried: a real TV and a real server.
