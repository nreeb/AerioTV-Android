<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/273 -->
I tested the Apple TV app too. It does the same, and I have the same change ready for it.

Apple TV 4K simulator, tvOS 26.5, Xcode 26.6, `main` of the Apple app at 0b82d855 against the same code with the change. A made-up playlist with 24 groups of one channel each, group order Manual, Group 01 moved 12 places down and Group 22 12 places up. Three rounds on each version.

| All Channels starts with | `main` | With the change |
|---|---|---|
| Before the move | Channel 01, 3 of 3 | Channel 01, 3 of 3 |
| After the move | **Channel 02**, 3 of 3 | Channel 01, 3 of 3 |

`main`, Channel 01 is no longer at the top:

![main](https://raw.githubusercontent.com/nreeb/AerioTV/397909dbee1d1cd4521cd0b5b96f6ae0b9076765/evidence-group_move/52302522491/tvOS-parent-round1-guide.png)

With the change:

![with the change](https://raw.githubusercontent.com/nreeb/AerioTV/397909dbee1d1cd4521cd0b5b96f6ae0b9076765/evidence-group_move/52302522491/tvOS-fix-round1-guide.png)

The build with the change also has my fix for issue 270. As on Android, the app groups the channels there on purpose, so this is a wish and not a bug.

Not tried: A-Z order, a real Apple TV, the iPhone app.
