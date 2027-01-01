# Time Zone setting (feature 15)

Branch `ready/time-zone` on the fork, cut from parent main 75b8ca52, `acf8a400`. In EnhancedMain with
[fork PR 187](https://github.com/nreeb/AerioTV-Android/pull/187).

**The fault.** Winnipeg, Edmonton and Vancouver stopped changing their clocks on 2026-11-01. A device whose time zone rules are older shows
every program there an hour early. The fork owner saw it on a Chromecast, which does not offer Winnipeg in its list of zones.

**Made to happen on the parent's code, 2027-01-01**, emulators with Android 14, whose rules are the old ones: set to Winnipeg, the device's own
clock says UTC-6. `drive.py timezone`, [run 53155082638](https://github.com/nreeb/AerioTV-Android/actions/runs/53155082638). The time at the
top of the guide against the right time in Winnipeg, three readings each:

| | TV | Phone |
|---|---|---|
| Parent's build, device set to Winnipeg | an hour early, 3 of 3 | not read yet |
| With the change, Automatic, device set to Winnipeg | right, 3 of 3 | not read yet |
| With the change, Automatic, device set to Chicago | Chicago's time, 3 of 3 | not read yet |
| Winnipeg picked in Settings, device set to Chicago | right at once and after 3 restarts | not read yet |

"Right" is within a minute: the screen is read a moment after the clock. The lines are in `before-tv.txt` and `after-tv.txt`. The one crash on the
parent's build on the TV is the known one at the start of the app (parent issue 245), not this.

On the phone the list shows Winnipeg an hour ahead of Chicago (`after-phone-list.png`) and the choice is kept. That run read no time from the guide,
because a phone opens on the channel list, which has no clock; the check now opens the guide and stops when it finds none.

**Unit tests.** The parent's full unit tests pass on the branch in both flavors, run by GitHub for fork PR 187. The rules are compared with the IANA
data, release 2026f.

**Other apps.** Apple: built, [fork PR 71](https://github.com/nreeb/AerioTV/pull/71), `ready/time-zone` on the Apple fork. Roku: built,
[fork PR 43](https://github.com/nreeb/AerioTV-Roku/pull/43), `ready/time-zone` on the Roku fork, cut from `dev`.

**Not tried:** the fork owner's Chromecast, or any real device. **Known and left alone:** recordings made before March 2026 can read an hour late on a
device with the old rules.
