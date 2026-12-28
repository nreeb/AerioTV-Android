# Recommended Settings (feature request)

Logged: [issue 261](https://github.com/jonzey231/AerioTV-Android/issues/261). Branch `ready/recommended-settings`, on the fork, cut from the parent's main at 75b8ca52; the change is `change.patch`.

**What it does.** A page in Settings, after General, that reads what the device reports and suggests values for six
settings. It shows the current value, the suggested one and why. Nothing changes until Apply.

| Setting | Suggested when |
|---|---|
| Match Frame Rate (TV) | the screen offers several rates and matching is off, or offers one and matching is Always |
| Startup Refresh Rate (TV) | the screen does not offer the chosen rate |
| Surround Sound Passthrough | it is on without surround support, or off with a receiver of 6 or more channels |
| Buffer Size | mobile data or weak Wi-Fi (-70 dBm or below); little memory; wired with the largest buffer |
| Request Timeout, Max Retries | mobile data or weak Wi-Fi |

What a device does not report gives no suggestion. All six settings are the parent's own.

**Not measured.** The limits (-70 dBm, 2 GB, 20 seconds, 3 retries) are judgment. We have no numbers showing that the
suggested values play better, and the request must not say so.

**Tests.** 13 unit tests of the rules. The parent's full set with this change: 1455 tests (Github) and 1452 (Play), 0 failed, 20 skipped (run 51719394015).

**Phone emulator** (Android 14, 2026-12-25, run 51723985478, once). On Wi-Fi the page had nothing to suggest. With mobile data
as the only network it suggested Buffer Size (Default to Large) and Request Timeout (15 to 20 seconds). After "Apply 2
Changes" it said both were applied, and opened again it had nothing more to suggest. Picture: `phone-suggestions.png`; all
words: `phone.txt`.

The app crashed twice while starting in that check. It is the known start-up crash of the parent's code (pull request 217,
`docs/ready/startup-crash`), at the same line and not in this change.

**TV emulator** (same run, once). The page opens and has nothing to suggest; its network stays wired, so mobile data could not
be tried there. In the TV's list its name is cut to "Recommended Sett...". Picture: `tv-page.png`. An emulator has no receiver and one refresh rate, so the display and sound
suggestions need a real TV.

**Other apps.** Apple's page (71d1d10) covers other settings, because it has no frame rate or passthrough setting:
Buffer Size, Stream Buffer, Request Timeout, Max Retries, Background Refresh and the recordings limit. Roku has
`source/DeviceRecommendations.brs`. Each needs its own request.

**Real TV** (Chromecast HD, TV test 5, 2026-12-25, one run, https://github.com/nreeb/AerioTV-Android/tree/ledger-evidence/tv-test-5).
As installed it suggested Surround Sound Passthrough, because the output reports surround and 8 channels. The owner has a soundbar, so
that is right (the README there says it was not checked). With Match Frame Rate Off, Startup Refresh Rate 50 Hz and Buffer Size Extra
Large it suggested those three too, with the right reasons, and Apply changed only what was ticked.

**Two faults found there, corrected on the branch the same day:**

1. The page kept its first result until Check Again. The check ran when the view model was made, and on a TV that outlives the page. It
   now runs on every opening.
2. A suggestion that was unticked came back ticked after Apply, with the remote still on Apply. It now stays unticked while it is suggested.
   Apply is then dimmed, but the row stays focusable by design (`SettingsActionRow`), so the remote should not lose its place.

3 unit tests (`RecommendedSettingsStateTest`). `drive.py choices` tries both on the TV emulator, and where the remote goes. **Passed
on the TV emulator, 2026-12-26** (`after-choices.txt`): suggestions show when the page is opened again, an unticked one stays unticked after Apply, and
the remote is always on a button.
