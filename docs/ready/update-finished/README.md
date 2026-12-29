# Say how long an update takes, and when it is done (feature 13)

Branch `ready/update-finished` on the fork, cut from parent main 75b8ca52. Only the GitHub build's own updater is concerned.

**Tried 2026-12-29** on the parent's code and with the change, emulators with Android 9 and 14,
[run 52537402043](https://github.com/nreeb/AerioTV-Android/actions/runs/52537402043). The app is left as the updater leaves it
(its note that an update is pending is written by the script), then replaced with adb while it is on screen:

| | parent main | with the change |
|---|---|---|
| Android 9 | nothing, the home screen stays | the app opens again, on screen 6.5 s after the update landed |
| Android 14 | nothing, the home screen stays | "AerioTV is updated and ready to open." for a few seconds |
| Update from adb, not from the app's updater | nothing | nothing, on purpose |

`android-9.txt` and `android-14.txt` are the script's output, `after.png` is the message. Android 10 and newer do not let an app open itself from
the background, so there it is only a message.

The parent's full unit tests pass on the branch in both flavors
([run 52528060289](https://github.com/nreeb/AerioTV-Android/actions/runs/52528060289)). They have no test for this change itself.

**Not tried:** a real download and Install press, and a real device. In that run a second Android 14 machine was meant to show what happens
without the notification permission, but Android's permission question was still open and the app never ran; it is being run again.
**Other apps:** Apple and Roku are updated by their stores.
