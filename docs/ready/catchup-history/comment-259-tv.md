I have now tried this on a real TV, and it works there too.

Chromecast HD, Android 14, `main` at da8ce45f with only this change, with a test Dispatcharr server: 200 channels, 14 days of guide back and ahead, catch-up on half of the channels. One run:

| | Past programs | Programs to come | Guide on the device |
|---|---|---|---|
| All, as now | 67,600 | 72,200 | 58 MB |
| Catch-up History at 3 Days | 14,800 | 72,400 | 34 MB |
| Guide Days at 3 Days as well | 14,800 | 20,000 | 15 MB |

Catch-up History worked at once, without a shorter guide ahead. Lower Guide Days gave the space back the next time the app was opened.

![Catch-up History on the Chromecast](https://raw.githubusercontent.com/nreeb/AerioTV-Android/9246d820f73074a6537391cef7f364f6b9f52cc1/tv-test-7/history/after-history-1-chosen.png)

![Guide Days with sizes on the Chromecast](https://raw.githubusercontent.com/nreeb/AerioTV-Android/9246d820f73074a6537391cef7f364f6b9f52cc1/tv-test-7/history/after-history-2-guide-days-chosen.png)

Not tried: a real server.
