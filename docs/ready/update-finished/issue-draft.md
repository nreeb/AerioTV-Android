<!-- Draft for the parent's feature form. The fork owner logs it. -->
**Title:** [Feature]: Say how long an update takes, and open AerioTV again when it is done

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Sony TV with Android 9; emulators with Android 9 and Android 14

**Detailed Description**

**Problem / use case:** When I install an update from inside the app, AerioTV closes and I am back on the home screen. Nothing says that the update is still running or when it is done. If I open AerioTV too early it does not start. On my Sony it could not be opened for about 25 seconds.

**Proposed solution:**

- Before the install, the update screen says that AerioTV will close, that this can take a few minutes, and that it cannot be opened until it is done.
- On Android 9 and older, AerioTV opens again by itself when the update is done.
- Android 10 and newer do not let an app open itself from the background, so there a short message says "AerioTV is updated and ready to open."

**Alternatives considered:** Showing progress during the install. That is not possible, because Android stops the app while it is replaced.

**Additional context:** I have this ready if you want it. It only applies to updates from the app's own updater, not to Google Play.

**Testing:** On emulators, with the app replaced while it was on screen:

| | `main` | With my change |
|---|---|---|
| Android 9 | Stays on the home screen | AerioTV opens again after 6.5 seconds |
| Android 14 | Stays on the home screen | The message appears |

On Android 14 the message does not appear when notifications are turned off for AerioTV, because Android hides it. The text before the install is still there.

I replaced the app from a computer, not by pressing Install, and I have not tried it on a real device.

**Apple app:** Not needed, the App Store does the updates.

The message on Android 14:

![the message after an update](https://raw.githubusercontent.com/nreeb/AerioTV-Android/f5f17ceed5aaca83eeb8dc93827f846ae47c1bbe/docs/ready/update-finished/after.png)
