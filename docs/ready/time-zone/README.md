# Time Zone setting (feature 15)

Branch `ready/time-zone` on the fork, cut from parent main 75b8ca52, `acf8a400`. In EnhancedMain with
[fork PR 187](https://github.com/nreeb/AerioTV-Android/pull/187).

**The fault.** Winnipeg, Edmonton and Vancouver stopped changing their clocks on 2026-11-01. A device whose time zone rules are older shows
every program there an hour early. The fork owner saw it on a Chromecast, which does not offer Winnipeg in its list of zones.

**Made to happen on the parent's code, 2027-01-01**, emulators with Android 14, whose rules are the old ones: set to Winnipeg, the device's own
clock says UTC-6. `drive.py timezone`, TV [run 53155082638](https://github.com/nreeb/AerioTV-Android/actions/runs/53155082638), phone
[run 53178780621](https://github.com/nreeb/AerioTV-Android/actions/runs/53178780621). The time at the top of the guide against the right time in Winnipeg, three readings each:

| | TV | Phone |
|---|---|---|
| Parent's build, device set to Winnipeg | an hour early, 3 of 3 | an hour early, 3 of 3 |
| With the change, Automatic, device set to Winnipeg | right, 3 of 3 | right, 3 of 3 |
| With the change, Automatic, device set to Chicago | Chicago's time, 3 of 3 | Chicago's time, 3 of 3 |
| Winnipeg picked in Settings, device set to Chicago | right at once and after 3 restarts | right at once and after 3 restarts |

"Right" is within a minute: the screen is read a moment after the clock. The lines are in `before-tv.txt`, `after-tv.txt`, `before-phone.txt` and
`after-phone.txt`. With Winnipeg picked, the phone stayed right when the device's own zone was changed (`after-phone-picked.png`).

The app crashed once while starting in each run: on the TV on the parent's build, on the phone on the build with the change. Both have the same trace,
the known crash at the start of the app (parent issue 245). Its fix is a separate branch, so neither build here has it.

**Unit tests.** The parent's full unit tests pass on the branch in both flavors, run by GitHub for fork PR 187. The rules are compared with the IANA
data, release 2026f.

**Other apps.** Apple: [fork PR 71](https://github.com/nreeb/AerioTV/pull/71), right in the simulators ([run 53246472067](https://github.com/nreeb/AerioTV/actions/runs/53246472067), and the ready branch in
[run 53254452131](https://github.com/nreeb/AerioTV/actions/runs/53254452131)), `ready/time-zone` on the Apple fork. Roku: built,
[fork PR 43](https://github.com/nreeb/AerioTV-Roku/pull/43), `ready/time-zone` on the Roku fork, cut from `dev`.

**On a real device.** The fork owner's Chromecast HD, EnhancedMain, 2027-01-01: the game at 8:00 PM that was listed at 7:00 PM is now listed at 8:00 PM. Said by
the fork owner, one look, no screenshot.

**Not tried:** the ready branch itself on a real device, or a real phone. **Known and left alone:** recordings made before March 2026 can read an hour late on a
device with the old rules.
