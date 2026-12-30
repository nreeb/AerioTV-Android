I tried this on a real Chromecast HD, Android 14, with `main` at 75b8ca52 and the same with only this change. Channel Preview, down the guide three times, on channels with and without a guide:

| The banner | `main` | With the change |
|---|---|---|
| Channel without a guide | "8:30 - 8:45" and "1440 h 7 min left" or close to it, 9 of 9 | the channel's name and no times, 9 of 9 |
| Channel with a guide | the program with its times, 15 of 15 | the same, 15 of 15 |

`main`:

![main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/d351963eeb86823345ab58b6ca8e66c3484f96fc/tv-test-6/banner/before-banner-step-3.png)

With the change:

![with the change](https://raw.githubusercontent.com/nreeb/AerioTV-Android/d351963eeb86823345ab58b6ca8e66c3484f96fc/tv-test-6/banner/after-banner-step-3.png)

One run of each. I looked only at the banner on the TV, not at the info card in the player or at a recording.
