# Have Android compile the app while an update is installed (feature 14)

Branch `ready/compile-on-install` on the fork, cut from parent main 75b8ca52: the updater of the GitHub build, and a unit test.
In EnhancedMain since fork PR 54 (Android 12 and up) and [fork PR 161](https://github.com/nreeb/AerioTV-Android/pull/161) (Android 9 to 11).

**Tried 2026-12-29**, from inside the app: check, Download, Install, Android's own question. Emulators on GitHub's machines, the parent's updater and
the changed one, a made-up release with the APK and both profiles. The builds differ from real ones in the address they ask, http instead of https,
and a throwaway signing key. `compile-check.py`, [Android 14](https://github.com/nreeb/AerioTV-Android/actions/runs/52554296631),
[Android 9](https://github.com/nreeb/AerioTV-Android/actions/runs/52555387118):

| | Parent's updater | With the change |
|---|---|---|
| Android 14: Android's status after the update | `verify`, not compiled | `speed-profile`, compiled |
| Android 14: compiled code | 0.13 MB | 59.6 MB |
| Android 14: done after Android asked | 7 s | 27 s |
| Android 14: cold start, middle of ten | 1.02 s | 1.04 s |
| Android 9: compiled from a profile | no | yes |
| Android 9: processor time of the compile | 8.1 s | 27.9 s |
| Android 9: cold start, middle of ten | 2.07 s | 1.63 s |

- Android 9 says `speed-profile` in both cases, so there its log tells (`before-android-9.txt`, `after-android-9.txt`). The size was not read there: the
  script's 0.00 MB is wrong.
- The two builds of a pair ran on different machines, so the start times are only a hint. The app had no playlist.
- The two profile formats are not interchangeable: Android 9 refuses the newer one ("Profile version mismatch", run 52537402043).

Measured before on a Chromecast HD with the fork's app, two runs each: a guide frame took 38 and 53 ms without the profile, 28 and 36 ms with it (fork PR 54).

**The maintainer's part:** two more files with each release, from `app/build/outputs/apk/github/release/baselineProfiles`: `0/app-github-release.dm` as
`AerioTV-x.dm`, `1/app-github-release.dm` as `AerioTV-x.dm-android9`. Without them an update installs as today.

The parent's full unit tests pass on the branch in both flavors, with `UpdateProfileAssetTest`
([run 52547911912](https://github.com/nreeb/AerioTV-Android/actions/runs/52547911912)).

**Not tried:** a real device through the app's updater, Android refusing the profile, and a TV emulator. **Other apps:** does not apply.
