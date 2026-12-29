<!-- Draft for the parent's feature form. The fork owner logs it. -->
**Title:** [Feature]: Let Android compile AerioTV while an in-app update is installed

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Chromecast HD and Sony TV (Android 9); emulators with Android 9 and Android 14

**Detailed Description**

**Problem / use case:** After an update from the app's own updater, AerioTV runs mostly uncompiled until Android compiles it by itself, usually at night. Until then it is slower on a weak TV device. The build already makes the file Android needs to do this during the install, but the updater installs only the APK.

**Proposed solution:** The updater also downloads that small file (about 30 KB) when the release has it, and gives it to Android together with the APK. If the file is missing, or Android refuses it, the update installs as it does today.

This needs something from you with each release: two more files next to the APK. They are in `app/build/outputs/apk/github/release/baselineProfiles` after a release build:

| File | Name in the release | For |
|---|---|---|
| `0/app-github-release.dm` | `AerioTV-0.5.16.dm` | Android 12 and newer |
| `1/app-github-release.dm` | `AerioTV-0.5.16.dm-android9` | Android 9 to 11 |

**Alternatives considered:** Leaving it to Android. That works, but every update starts slow again. Google Play does this by itself, so it only concerns the GitHub version.

**Additional context:** This changes the updater, and I know you want to talk about such changes first. That is why I am asking here. I have it ready with tests if you want it.

**Testing:** I updated the app from inside itself on emulators, with your updater and with my change:

| | `main` | With my change |
|---|---|---|
| Android 14: compiled after the update | No | Yes |
| Android 14: install finished after | 7 seconds | 27 seconds |
| Android 14: compiled code on the device | 0.13 MB | 59.6 MB |
| Android 9: compiled from the file | No | Yes |

So the install takes longer and the app needs more space. Starting the app was not faster on Android 14 (1.0 seconds both times). On Android 9 it took 1.6 instead of 2.1 seconds, but the two ran on different machines.

On a Chromecast HD, with my own version of the app, moving through the guide was smoother: a frame took 28 and 36 ms with the file, 38 and 53 ms without it (two runs each).

I have not tried the update from inside the app on a real device.

**Apple app:** Does not apply.
