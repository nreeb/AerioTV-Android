I have now tried this on a real TV. It has the same fault there, and the fix works.

Chromecast HD, Android 14, `main` at da8ce45f and the same with only this change. The same steps with a remote, 3 times on each:

| | `main` | With my fix |
|---|---|---|
| Down from the slider, 5 presses | stays on the slider, 3 of 3 | leaves on the first press, 3 of 3 |
| Up from the slider, 5 presses | stays on the slider, 3 of 3 | back in the grid on the first press, 3 of 3 |
| Done reached | 0 of 3 | 3 of 3 |

`main`, after pressing Down again and again:

![the focus is still on the slider](https://raw.githubusercontent.com/nreeb/AerioTV-Android/95fca19cc7a8d21d21c4d4b66b4bb56033042238/tv-test-7/color/before-color-1-5-to-done.png)

With my fix, on Done:

![the focus is on Done](https://raw.githubusercontent.com/nreeb/AerioTV-Android/95fca19cc7a8d21d21c4d4b66b4bb56033042238/tv-test-7/color/after-color-1-5-to-done.png)

As on the emulator, the hex field opens the TV's keyboard on the way to Done, and Back closes it.
