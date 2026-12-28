<!-- Draft for the parent's bug form. The fork owner logs it. -->
**Title:** [Bug]: A TV remote cannot leave the brightness slider in the color picker

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android TV emulator, Android 14

**Detailed Description**

**Steps to reproduce:**
1. On a TV, open Settings, Appearance, and choose the Custom color theme.
2. Open Theme Color.
3. Press Down until the brightness slider under the color grid has the focus.
4. Press Down or Up.

**Expected behavior:** Down goes on to the hex field and Done, Up goes back to the color grid.

**Actual behavior:** The focus stays on the slider, and each press makes the color a bit darker or lighter. Only Back gets out, and it closes the window.

It also costs the color. Down from the grid first takes the color out, step by step to gray, before it reaches the slider. The remote cannot go back up to get it back.

**Logs / screenshots:** The same steps with a remote, 3 times on each version:

| | `main` | With my fix |
|---|---|---|
| Down from the slider, 5 presses | stays on the slider, 3 of 3 | leaves on the first press, 3 of 3 |
| Up from the slider, 5 presses | stays on the slider, 3 of 3 | back in the grid on the first press, 3 of 3 |
| Done reached | 0 of 3 | 3 of 3 |

`main`, after pressing Down again and again:

![the focus is still on the slider](https://raw.githubusercontent.com/nreeb/AerioTV-Android/ea9cfcd3915b2e015ddf6e1b478c561a26abf3f0/docs/ready/color-slider-focus/before-done.png)

With my fix, on Done:

![the focus is on Done](https://raw.githubusercontent.com/nreeb/AerioTV-Android/ea9cfcd3915b2e015ddf6e1b478c561a26abf3f0/docs/ready/color-slider-focus/after-done.png)

**The fix:** One line. The slider gets the app's own `dpadFocusEscape`, which the sliders in Settings use already. The hex field opens the TV's keyboard on the way to Done, as other text fields do, and Back closes that.

**What it does not change:** Down from the grid still takes the color out first. With the fix you can go back up and choose the color again.

**Testing:** On the emulator as above. Not tried: a real TV.

**Apple app:** Not needed there. From the code, the Apple TV app has no such slider.

I have the change ready if you want it.
