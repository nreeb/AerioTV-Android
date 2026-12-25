# Recommended Settings (feature request)

Not logged. Branch `ready/recommended-settings`, local, cut from the parent's main at 75b8ca52; the change is `change.patch`.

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

**Emulator.** Phone and TV steps are written (`drive.py recommend`): the page as it is, on mobile data only, after Apply,
and General afterwards. Not run yet. An emulator has no receiver and one refresh rate, so the display and sound
suggestions need a real TV.

**Other apps.** Apple's page (71d1d10) covers other settings, because it has no frame rate or passthrough setting:
Buffer Size, Stream Buffer, Request Timeout, Max Retries, Background Refresh and the recordings limit. Roku has
`source/DeviceRecommendations.brs`. Each needs its own request.
