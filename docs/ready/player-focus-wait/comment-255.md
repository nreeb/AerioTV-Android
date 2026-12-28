<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/255 -->
I checked the Apple TV app for the same wait, as promised. **It needs no fix there.**

The Apple code has a 0.1 s wait too, but only for the first time the player's controls are built. Each later opening is handled in another place, which has no wait.

Measured on an Apple TV simulator (Xcode 26), a debug build of `main`: the controls opened with Select 10 times, and hid by themselves each time.

| Until the remote's focus moved | Middle | Lowest to highest |
|---|---|---|
| Controls open | 62 ms | 51 to 123 ms |
| Controls hide | 68 ms | 53 to 95 ms |

I also tried it without the wait, 10 times, and it made no difference: 60 ms and 63 ms. So this issue is about the Android app only.

Not tried: a real Apple TV. A simulator's times are not a TV's, but both versions ran on the same one.
