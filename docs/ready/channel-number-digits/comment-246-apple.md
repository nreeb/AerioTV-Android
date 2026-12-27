<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/246 -->
I tested the Apple TV app too. It has the same fault, and I have a fix ready for it.

Apple TV 4K simulator, Xcode 26.6, `main` of the Apple app at 0b82d855 against the same code with the fix. A made-up server has channels 2417, 3562, 12417 and 13562. I installed each version three times and typed the numbers in the guide each time.

| Typed | `main` goes to | With the fix |
|---|---|---|
| 12417 | **2417**, 3 of 3 | 12417, 3 of 3 |
| 13562 | **3562**, 3 of 3 | 13562, 3 of 3 |
| 2417 | 2417, 3 of 3 | 2417, 3 of 3 |
| 7 | 7, 3 of 3 | 7, 3 of 3 |

Android drops the last digit, the Apple app drops the first one.

`main` after typing 12417 and OK, channel 2417 is selected:

![main selects channel 2417](https://raw.githubusercontent.com/nreeb/AerioTV/77ba4acb882a02d0f9bc7218ab4be03fb970e2f4/evidence-channel_digits/52106576797/tvOS-parent-round1-12417-after-OK.png)

With the fix:

![with the fix, channel 12417 is selected](https://raw.githubusercontent.com/nreeb/AerioTV/77ba4acb882a02d0f9bc7218ab4be03fb970e2f4/evidence-channel_digits/52106576797/tvOS-fix-round1-12417-after-OK.png)

The numbers were typed by test code and not on a remote. To build with Xcode 26 I split one long expression on the main screen in both versions; it does not change what the app does.

Not tried: a real Apple TV, typing a number while a channel plays, a real server.
