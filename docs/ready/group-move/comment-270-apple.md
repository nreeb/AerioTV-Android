<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/270 -->
I tested the Apple TV app too. It has a similar fault, and I have a fix ready for it: a group that is being moved leaves the panel after a few presses, so you no longer see where it is.

Apple TV 4K simulator, tvOS 26.5, Xcode 26.6, `main` of the Apple app at 0b82d855 against the same code with the fix. A made-up playlist with 24 groups, Manage Groups in Manual order. One group was picked up with a long press and moved 12 places down, another 12 places up. Three rounds on each version.

| The moved group is out of view after | `main` | With the fix |
|---|---|---|
| 12 presses Down | **from the 5th press on, 24 of 36** | 0 of 36 |
| 12 presses Up | **from the 6th press on, 21 of 36** | 0 of 36 |

With the fix the panel scrolls along and the group stays in the middle.

`main`, after 12 presses Down, Group 01 is being moved and cannot be seen:

![main](https://raw.githubusercontent.com/nreeb/AerioTV/397909dbee1d1cd4521cd0b5b96f6ae0b9076765/evidence-group_move/52302522491/tvOS-parent-round1-Down-12.png)

With the fix:

![with the fix](https://raw.githubusercontent.com/nreeb/AerioTV/397909dbee1d1cd4521cd0b5b96f6ae0b9076765/evidence-group_move/52302522491/tvOS-fix-round1-Down-12.png)

The presses were sent by Xcode's remote and not by hand, and the panel was opened by the test. The build with the fix also has my change for issue 273, the order of All Channels. To build with Xcode 26 I split one long expression in both versions; it does not change what the app does.

Not tried: a real Apple TV, swipes on the remote.
